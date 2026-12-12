package com.ritmotu.core.protocol.atv

import android.annotation.SuppressLint
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

/**
 * Trust for the :6466 control channel (ADR-0004): only the TV cert whose SPKI SHA-256 equals the pin saved
 * at pairing is accepted. There is no fallback and no silent re-pin; a mismatch sets [mismatch] so the
 * caller can ask the user to pair again.
 */
@SuppressLint("CustomX509TrustManager")
class PinnedTrustManager(private val pin: ByteArray) : X509TrustManager {
    @Volatile
    var mismatch: Boolean = false
        private set

    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        val leaf = chain?.firstOrNull() ?: throw CertificateException("empty chain")
        if (!MessageDigest.isEqual(spkiSha256(leaf), pin)) {
            mismatch = true
            throw CertificateException("pin mismatch")
        }
        verified = true
    }

    /** True once the TV cert matched the pin; a handshake failure after that means the TV rejected us. */
    @Volatile
    var verified: Boolean = false
        private set

    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) =
        throw CertificateException("client role only")

    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
}

/** Builds the TLS context for the control channel with our Keystore identity. */
fun controlSslContext(identity: ClientIdentity, trust: PinnedTrustManager): SSLContext =
    SSLContext.getInstance("TLS").apply { init(arrayOf(identity.keyManager()), arrayOf(trust), null) }
