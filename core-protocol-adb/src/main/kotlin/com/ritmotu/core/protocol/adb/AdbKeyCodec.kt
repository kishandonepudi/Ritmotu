package com.ritmotu.core.protocol.adb

import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Base64

/** ADB key encodings, built from the open ADB public-key format so a new key never sits on disk in the clear. */
internal object AdbKeyCodec {
    private const val MODULUS_BITS = 2048
    private const val MODULUS_BYTES = MODULUS_BITS / Byte.SIZE_BITS
    private const val MODULUS_WORDS = MODULUS_BITS / Int.SIZE_BITS
    private const val ENCODED_SIZE = Int.SIZE_BYTES * 3 + MODULUS_BYTES * 2 // word count, n0inv, n, rr, exponent
    private val WORD = BigInteger.ONE.shiftLeft(Int.SIZE_BITS)

    /** Base64 of the 2048-bit RSA public key struct ADB expects: little-endian n, R^2 mod n and -1/n[0]. */
    fun encodePublicKey(modulus: BigInteger, exponent: BigInteger): String {
        require(modulus.bitLength() == MODULUS_BITS) { "ADB keys are 2048-bit RSA" }
        val n0inv = WORD - modulus.mod(WORD).modInverse(WORD)
        val rr = BigInteger.ONE.shiftLeft(2 * MODULUS_BITS).mod(modulus)
        val buf = ByteBuffer.allocate(ENCODED_SIZE).order(ByteOrder.LITTLE_ENDIAN)
        buf.putInt(MODULUS_WORDS)
        buf.putInt(n0inv.toInt())
        buf.put(littleEndian(modulus))
        buf.put(littleEndian(rr))
        buf.putInt(exponent.toInt())
        return Base64.getEncoder().encodeToString(buf.array())
    }

    /** Decodes a PEM `PRIVATE KEY` block (the legacy on-disk form) to PKCS#8 DER. */
    fun pemToPkcs8(pem: String): ByteArray {
        val body = pem.lineSequence().filterNot { it.startsWith("-----") }.joinToString("") { it.trim() }
        return Base64.getDecoder().decode(body)
    }

    private fun littleEndian(value: BigInteger): ByteArray {
        val be = value.toByteArray()
        val out = ByteArray(MODULUS_BYTES)
        for (i in 0 until minOf(MODULUS_BYTES, be.size)) out[i] = be[be.size - 1 - i]
        return out
    }
}
