package com.ritmotu.core.protocol.adb

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dadb.AdbKeyPair
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.ProviderException
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec

/**
 * Holds the per-install RSA ADB key pair under `files/adb`, which the backup rules exclude.
 * The private key is sealed with Tink AES-256-GCM under an AndroidKeyStore master key (D-016) and never
 * touches disk in the clear. A plain PEM key left by an earlier build is sealed once and deleted, so users keep
 * their Fire TV authorization. The key is never logged.
 */
class AdbKeyStore internal constructor(filesDir: File, aeadProvider: () -> Aead) {
    private val aead by lazy(aeadProvider)
    private val dir = File(filesDir, DIR_NAME)
    private val legacyKey = File(dir, LEGACY_KEY_NAME)
    private val sealedKey = File(dir, SEALED_KEY_NAME)
    private val publicKey = File(dir, PUBLIC_KEY_NAME)

    /** Loads the key pair, generating it on first use. Blocking: call from an IO dispatcher. */
    @Synchronized
    @Throws(IOException::class)
    @Suppress("SwallowedException") // Crypto errors can carry key details; callers only need "no key".
    internal fun loadOrCreate(): AdbKeyPair = try {
        migrateLegacy()
        val pkcs8 = loadSealed() ?: create()
        val key: PrivateKey = KeyFactory.getInstance(RSA).generatePrivate(PKCS8EncodedKeySpec(pkcs8))
        AdbKeyPair(key, publicKey.readBytes() + 0)
    } catch (e: GeneralSecurityException) {
        throw IOException(KEY_UNAVAILABLE)
    } catch (e: ProviderException) {
        throw IOException(KEY_UNAVAILABLE)
    }

    private fun migrateLegacy() {
        if (!legacyKey.exists()) return
        val pkcs8 = runCatching { AdbKeyCodec.pemToPkcs8(legacyKey.readText()) }.getOrNull()
        if (pkcs8 != null && publicKey.exists()) writeSealed(pkcs8)
        if (!legacyKey.delete()) {
            // If the file can't go, at least the plain key must. A blanked file fails to parse next
            // time, so it is never migrated again.
            legacyKey.writeBytes(ByteArray(legacyKey.length().toInt()))
            legacyKey.delete()
        }
    }

    private fun loadSealed(): ByteArray? {
        if (!sealedKey.exists() || !publicKey.exists()) return null
        return try {
            aead.decrypt(sealedKey.readBytes(), AAD)
        } catch (_: GeneralSecurityException) {
            null // Master key lost or file damaged: a fresh key means one new "Allow" on the TV.
        }
    }

    private fun create(): ByteArray {
        dir.mkdirs()
        val pair = KeyPairGenerator.getInstance(RSA).apply { initialize(KEY_BITS) }.generateKeyPair()
        val pub = pair.public as RSAPublicKey
        publicKey.writeText(AdbKeyCodec.encodePublicKey(pub.modulus, pub.publicExponent) + KEY_COMMENT)
        val pkcs8 = pair.private.encoded
        writeSealed(pkcs8)
        return pkcs8
    }

    private fun writeSealed(pkcs8: ByteArray) {
        dir.mkdirs()
        val tmp = File(dir, "$SEALED_KEY_NAME.tmp")
        tmp.writeBytes(aead.encrypt(pkcs8, AAD))
        // Replace in one step so a crash mid-write never leaves us without a usable key.
        Files.move(tmp.toPath(), sealedKey.toPath(), REPLACE_EXISTING, ATOMIC_MOVE)
    }

    companion object {
        private const val DIR_NAME = "adb"
        private const val LEGACY_KEY_NAME = "adbkey"
        private const val SEALED_KEY_NAME = "adbkey.sealed"
        private const val PUBLIC_KEY_NAME = "adbkey.pub"
        private const val RSA = "RSA"
        private const val KEY_UNAVAILABLE = "ADB key unavailable"
        private const val KEY_BITS = 2048
        private const val KEY_COMMENT = " ritmotu@android"
        private const val KEYSET_PREFS = "ritmotu_adb_keyset"
        private const val KEYSET_NAME = "adbkey_aead"
        private const val MASTER_KEY_URI = "android-keystore://ritmotu_adb_master"
        private val AAD = "ritmotu-adbkey-v1".toByteArray()

        /** The production store: Tink AEAD whose keyset is wrapped by an AndroidKeyStore master key. */
        fun create(context: Context, filesDir: File = context.filesDir): AdbKeyStore {
            val app = context.applicationContext
            return AdbKeyStore(filesDir) {
                AeadConfig.register()
                AndroidKeysetManager.Builder()
                    .withSharedPref(app, KEYSET_NAME, KEYSET_PREFS)
                    .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
                    .withMasterKeyUri(MASTER_KEY_URI)
                    .build()
                    .keysetHandle
                    .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
            }
        }
    }
}
