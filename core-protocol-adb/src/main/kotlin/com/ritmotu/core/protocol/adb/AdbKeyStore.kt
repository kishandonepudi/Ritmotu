package com.ritmotu.core.protocol.adb

import dadb.AdbKeyPair
import java.io.File

/**
 * Holds the per-install RSA ADB key pair under `files/adb`, which the backup rules exclude.
 * The key is never logged.
 *
 * TODO(RIT-014b): wrap the private key with Tink + Android Keystore (D-016) instead of plain PKCS#8.
 */
class AdbKeyStore(filesDir: File) {
    private val dir = File(filesDir, DIR_NAME)
    private val privateKey = File(dir, PRIVATE_KEY_NAME)
    private val publicKey = File(dir, PUBLIC_KEY_NAME)

    /** Loads the key pair, generating it on first use. Blocking: call from an IO dispatcher. */
    @Synchronized
    internal fun loadOrCreate(): AdbKeyPair {
        if (!privateKey.exists() || !publicKey.exists()) {
            dir.mkdirs()
            AdbKeyPair.generate(privateKey, publicKey)
        }
        return AdbKeyPair.read(privateKey, publicKey)
    }

    private companion object {
        const val DIR_NAME = "adb"
        const val PRIVATE_KEY_NAME = "adbkey"
        const val PUBLIC_KEY_NAME = "adbkey.pub"
    }
}
