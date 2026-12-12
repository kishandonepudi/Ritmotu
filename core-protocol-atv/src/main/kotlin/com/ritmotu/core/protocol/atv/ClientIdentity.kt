package com.ritmotu.core.protocol.atv

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.math.BigInteger
import java.net.Socket
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Principal
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLEngine
import javax.net.ssl.X509ExtendedKeyManager
import javax.security.auth.x500.X500Principal

/**
 * The per-install ATV client identity (ADR-0004, D-016): a non-exportable RSA-2048 key in AndroidKeyStore
 * with a self-signed cert (CN=ritmotu, random serial, 10-year validity). Created once and reused, so the
 * pairing survives app restarts. Regenerating it invalidates every pairing.
 */
class ClientIdentity internal constructor(private val alias: String) {
    /** The alias stays private here: the key allows raw RSA decrypt, so no other code may name it. */
    constructor() : this(DEFAULT_ALIAS)

    private val keyStore: KeyStore by lazy { KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) } }

    /** Returns the client certificate, generating the key pair on first use. */
    @Synchronized
    fun certificate(): X509Certificate {
        if (!keyStore.containsAlias(alias)) generate()
        return keyStore.getCertificate(alias) as X509Certificate
    }

    val publicKey: RSAPublicKey get() = certificate().publicKey as RSAPublicKey

    /** A key manager that always presents this identity for TLS client auth. */
    fun keyManager(): X509ExtendedKeyManager = object : X509ExtendedKeyManager() {
        override fun chooseClientAlias(t: Array<out String>?, i: Array<out Principal>?, s: Socket?) = alias
        override fun chooseEngineClientAlias(t: Array<out String>?, i: Array<out Principal>?, e: SSLEngine?) = alias
        override fun getClientAliases(t: String?, i: Array<out Principal>?) = arrayOf(alias)
        override fun getCertificateChain(a: String?) = arrayOf(certificate())

        // TLS may ask for the key before the chain, so make sure it exists here too (first pairing).
        override fun getPrivateKey(a: String?): PrivateKey {
            certificate()
            return keyStore.getKey(alias, null) as PrivateKey
        }

        override fun getServerAliases(t: String?, i: Array<out Principal>?): Array<String>? = null
        override fun chooseServerAlias(t: String?, i: Array<out Principal>?, s: Socket?): String? = null
    }

    private fun generate() {
        // The v1 key could never be used (it was sign-only); remove it so no orphaned key stays behind.
        if (alias == DEFAULT_ALIAS && keyStore.containsAlias(LEGACY_ALIAS)) keyStore.deleteEntry(LEGACY_ALIAS)
        val now = System.currentTimeMillis()
        // PURPOSE_DECRYPT + no padding: Conscrypt signs RSA-PSS (TLS 1.3, and 1.2 when the TV prefers it) as a
        // raw RSA private operation. The key stays non-exportable; raw RSA adds no signing power over NONE+PKCS#1.
        // Single purpose: this key is only our TLS client identity. Never use it to encrypt or decrypt app data.
        val spec = KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(RSA_BITS)
            .setDigests(KeyProperties.DIGEST_NONE, KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA512)
            .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1, KeyProperties.SIGNATURE_PADDING_RSA_PSS)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setCertificateSubject(X500Principal("CN=ritmotu"))
            .setCertificateSerialNumber(BigInteger(SERIAL_BITS, SecureRandom()))
            .setCertificateNotBefore(Date(now))
            .setCertificateNotAfter(Date(now + TimeUnit.DAYS.toMillis(VALIDITY_DAYS)))
            .build()
        KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA, ANDROID_KEYSTORE).run {
            initialize(spec)
            generateKeyPair()
        }
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"

        // v2: the v1 key was sign-only and could never complete a TLS handshake, so no pairing used it.
        const val DEFAULT_ALIAS = "ritmotu_atv_client_v2"
        const val LEGACY_ALIAS = "ritmotu_atv_client"
        const val RSA_BITS = 2048
        const val SERIAL_BITS = 64
        const val VALIDITY_DAYS = 3650L
    }
}
