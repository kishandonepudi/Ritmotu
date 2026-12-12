package com.ritmotu.core.protocol.adb

import com.google.crypto.tink.Aead
import java.security.GeneralSecurityException

/** JVM stand-in for Tink AEAD: XOR-masks the payload and binds the associated data. Not secure. */
internal class FakeAead : Aead {
    var failDecrypt = false
    var failEncrypt = false

    override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray {
        if (failEncrypt) throw GeneralSecurityException("keystore")
        return MAGIC + associatedData.size.toByte() + associatedData + mask(plaintext)
    }

    override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray {
        val head = MAGIC.size + 1
        if (failDecrypt || !ciphertext.copyOf(MAGIC.size).contentEquals(MAGIC)) throw GeneralSecurityException("bad")
        val aad = ciphertext.copyOfRange(head, head + ciphertext[MAGIC.size])
        if (!aad.contentEquals(associatedData)) throw GeneralSecurityException("aad")
        return mask(ciphertext.copyOfRange(head + aad.size, ciphertext.size))
    }

    private fun mask(bytes: ByteArray) = ByteArray(bytes.size) { (bytes[it].toInt() xor MASK).toByte() }

    private companion object {
        val MAGIC = byteArrayOf(0x46, 0x41)
        const val MASK = 0x5A
    }
}
