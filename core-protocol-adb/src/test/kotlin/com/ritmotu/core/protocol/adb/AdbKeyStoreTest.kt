package com.ritmotu.core.protocol.adb

import dadb.AdbKeyPair
import java.io.File
import java.io.IOException
import java.security.KeyFactory
import java.security.interfaces.RSAPrivateCrtKey
import java.security.spec.PKCS8EncodedKeySpec
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** RIT-014b: the ADB private key is on disk only sealed, and keys from earlier builds keep their TV approval. */
class AdbKeyStoreTest {
    @get:Rule val tmp = TemporaryFolder()

    private val aead = FakeAead()
    private val dir get() = File(tmp.root, "adb")

    private fun store() = AdbKeyStore(tmp.root) { aead }

    private fun pubBytes(pair: AdbKeyPair): ByteArray =
        AdbKeyPair::class.java.getDeclaredMethod("getPublicKeyBytes\$dadb").invoke(pair) as ByteArray

    private fun sealedPkcs8() = aead.decrypt(File(dir, "adbkey.sealed").readBytes(), "ritmotu-adbkey-v1".toByteArray())

    @Test fun firstUseStoresOnlyTheSealedKey() {
        val first = store().loadOrCreate()

        assertFalse(File(dir, "adbkey").exists())
        val sealed = File(dir, "adbkey.sealed").readBytes()
        val plain = sealedPkcs8()
        assertFalse(sealed.toList().windowed(plain.size).any { it == plain.toList() })
        assertArrayEquals(pubBytes(first), pubBytes(store().loadOrCreate()))
    }

    @Test fun legacyPlainKeyIsSealedOnceAndDeletedKeepingTheSameIdentity() {
        dir.mkdirs()
        val legacy = File(dir, "adbkey")
        AdbKeyPair.generate(legacy, File(dir, "adbkey.pub"))
        val legacyPkcs8 = AdbKeyCodec.pemToPkcs8(legacy.readText())
        val before = pubBytes(AdbKeyPair.read(legacy, File(dir, "adbkey.pub")))

        val after = store().loadOrCreate()

        assertFalse(legacy.exists())
        assertArrayEquals(legacyPkcs8, sealedPkcs8())
        assertArrayEquals(before, pubBytes(after))
    }

    @Test fun unreadableSealedKeyIsReplacedNotFatal() {
        val first = pubBytes(store().loadOrCreate())
        aead.failDecrypt = true
        val second = pubBytes(store().loadOrCreate())
        aead.failDecrypt = false

        assertFalse(second.contentEquals(first))
        assertArrayEquals(second, pubBytes(store().loadOrCreate()))
    }

    @Test fun keystoreFailureBecomesAPlainIoErrorWithoutDetails() {
        aead.failEncrypt = true

        val error = runCatching { store().loadOrCreate() }.exceptionOrNull()

        assertTrue(error is IOException)
        assertEquals("ADB key unavailable", error?.message)
        assertNull(error?.cause)
    }

    @Test fun legacyKeyIsKeptWhenSealingFailsSoNoApprovalIsLost() {
        dir.mkdirs()
        val legacy = File(dir, "adbkey")
        AdbKeyPair.generate(legacy, File(dir, "adbkey.pub"))
        aead.failEncrypt = true

        runCatching { store().loadOrCreate() }

        assertTrue(legacy.exists())
    }

    @Test fun blankedLegacyFileIsDroppedWithoutReplacingTheSealedKey() {
        val first = pubBytes(store().loadOrCreate())
        File(dir, "adbkey").writeBytes(ByteArray(KEY_FILE_SIZE))

        val second = pubBytes(store().loadOrCreate())

        assertFalse(File(dir, "adbkey").exists())
        assertArrayEquals(first, second)
    }

    @Test fun publicKeyEncodingMatchesTheAdbFormat() {
        dir.mkdirs()
        val priv = File(dir, "k")
        val pub = File(dir, "k.pub")
        AdbKeyPair.generate(priv, pub)
        val key = KeyFactory.getInstance("RSA")
            .generatePrivate(PKCS8EncodedKeySpec(AdbKeyCodec.pemToPkcs8(priv.readText()))) as RSAPrivateCrtKey

        val encoded = AdbKeyCodec.encodePublicKey(key.modulus, key.publicExponent)

        assertEquals(pub.readText().substringBefore(' ').trim(), encoded)
    }

    private companion object {
        const val KEY_FILE_SIZE = 1704
    }
}
