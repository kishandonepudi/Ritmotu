package com.ritmotu.core.protocol.adb

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dadb.AdbKeyPair
import java.io.File
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** RIT-014b on a real device: the key round-trips through the AndroidKeyStore-backed Tink AEAD. */
@RunWith(AndroidJUnit4::class)
class AdbKeyStoreDeviceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val root = File(context.cacheDir, "adbkey-test").apply { mkdirs() }
    private val dir = File(root, "adb")

    @After fun tearDown() {
        root.deleteRecursively()
    }

    private fun pubBytes(pair: AdbKeyPair): ByteArray =
        AdbKeyPair::class.java.getDeclaredMethod("getPublicKeyBytes\$dadb").invoke(pair) as ByteArray

    @Test fun sealedKeyRoundTripsAcrossInstances() {
        val first = AdbKeyStore.create(context, root).loadOrCreate()
        val second = AdbKeyStore.create(context, root).loadOrCreate()

        assertTrue(File(dir, "adbkey.sealed").exists())
        assertFalse(File(dir, "adbkey").exists())
        assertArrayEquals(pubBytes(first), pubBytes(second))
    }

    @Test fun legacyPlainKeyMigratesWithTheSameIdentity() {
        dir.mkdirs()
        val legacy = File(dir, "adbkey")
        AdbKeyPair.generate(legacy, File(dir, "adbkey.pub"))
        val before = pubBytes(AdbKeyPair.read(legacy, File(dir, "adbkey.pub")))

        val after = AdbKeyStore.create(context, root).loadOrCreate()

        assertFalse(legacy.exists())
        assertArrayEquals(before, pubBytes(after))
        assertArrayEquals(before, pubBytes(AdbKeyStore.create(context, root).loadOrCreate()))
    }
}
