package com.ritmotu.core.protocol.atv

import java.math.BigInteger
import java.security.MessageDigest
import java.security.interfaces.RSAPublicKey

/**
 * The ATV v2 pairing secret (ADR-0004):
 * `SHA-256(clientN ‖ clientE ‖ serverN ‖ serverE ‖ hex(code[2..6]))`, where every RSA number is its
 * unsigned big-endian magnitude. `secret[0]` must equal `hex(code[0..2])`, which lets us reject a
 * wrong code locally. The code and secret are never logged.
 */
object PairingHash {
    const val CODE_LENGTH = 6
    private const val HEX_RADIX = 16
    private const val NIBBLE_BITS = 4

    /** Returns the secret, or `null` if [code] is malformed or fails the first-byte check. */
    fun secretFor(client: RSAPublicKey, server: RSAPublicKey, code: String): ByteArray? {
        val codeBytes = parseCode(code) ?: return null
        val digest = MessageDigest.getInstance("SHA-256")
        listOf(client.modulus, client.publicExponent, server.modulus, server.publicExponent)
            .forEach { digest.update(unsignedBytes(it)) }
        digest.update(codeBytes, 1, CODE_LENGTH / 2 - 1)
        val secret = digest.digest()
        val ok = secret[0] == codeBytes[0]
        codeBytes.fill(0)
        if (!ok) secret.fill(0)
        return if (ok) secret else null
    }

    /** Big-endian magnitude without the leading 0x00 sign byte that [BigInteger.toByteArray] adds. */
    fun unsignedBytes(value: BigInteger): ByteArray {
        val raw = value.toByteArray()
        return if (raw.size > 1 && raw[0] == 0.toByte()) raw.copyOfRange(1, raw.size) else raw
    }

    private fun parseCode(code: String): ByteArray? {
        val valid = code.length == CODE_LENGTH && code.all { Character.digit(it, HEX_RADIX) >= 0 }
        return if (valid) {
            ByteArray(CODE_LENGTH / 2) { i ->
                val hi = Character.digit(code[2 * i], HEX_RADIX)
                val lo = Character.digit(code[2 * i + 1], HEX_RADIX)
                ((hi shl NIBBLE_BITS) or lo).toByte()
            }
        } else {
            null
        }
    }
}
