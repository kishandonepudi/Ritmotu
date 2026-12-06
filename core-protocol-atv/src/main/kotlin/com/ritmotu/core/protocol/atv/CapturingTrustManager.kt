package com.ritmotu.core.protocol.atv

import android.annotation.SuppressLint
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

/**
 * Trust-on-first-use for the :6467 pairing handshake only (ADR-0004). It accepts the TV's self-signed RSA
 * cert and captures it; a MITM cert would change the pairing hash, so pairing then fails. Never use this
 * for the :6466 control channel, which must check the pin.
 */
@SuppressLint("CustomX509TrustManager")
class CapturingTrustManager : X509TrustManager {
    @Volatile
    var serverCert: X509Certificate? = null
        private set

    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        val leaf = chain?.firstOrNull() ?: throw CertificateException("empty chain")
        if (leaf.publicKey !is RSAPublicKey) throw CertificateException("unsupported key")
        serverCert = leaf
    }

    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) =
        throw CertificateException("client role only")

    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
}

/** Builds the TLS context for pairing with our Keystore identity. */
fun pairingSslContext(identity: ClientIdentity, trust: CapturingTrustManager): SSLContext =
    SSLContext.getInstance("TLS").apply { init(arrayOf(identity.keyManager()), arrayOf(trust), null) }

/** SHA-256 of the cert's SubjectPublicKeyInfo: the per-device pin (ADR-0004). */
fun spkiSha256(cert: X509Certificate): ByteArray = MessageDigest.getInstance("SHA-256").digest(cert.publicKey.encoded)
