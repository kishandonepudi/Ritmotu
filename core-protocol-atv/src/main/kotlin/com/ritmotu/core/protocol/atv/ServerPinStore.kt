package com.ritmotu.core.protocol.atv

import android.content.Context
import android.util.Base64
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager

/** Per-device SPKI pins (ADR-0004). Keys are our own random device IDs, never IPs. */
interface ServerPinStore {
    fun pin(deviceId: String): ByteArray?

    fun save(deviceId: String, spkiSha256: ByteArray)

    /** Forgets the pin of one device (F11). */
    fun remove(deviceId: String)
}

/**
 * Pins encrypted with Tink AES-256-GCM under an AndroidKeyStore master key (D-016), kept in app-private
 * preferences. The device ID is bound as associated data, so a pin cannot be moved to another device.
 */
class TinkServerPinStore(context: Context) : ServerPinStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context.applicationContext, KEYSET_NAME, KEYSET_PREFS)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    override fun pin(deviceId: String): ByteArray? {
        val stored = prefs.getString(deviceId, null) ?: return null
        return aead.decrypt(Base64.decode(stored, Base64.NO_WRAP), deviceId.toByteArray())
    }

    override fun save(deviceId: String, spkiSha256: ByteArray) {
        val sealed = aead.encrypt(spkiSha256, deviceId.toByteArray())
        prefs.edit().putString(deviceId, Base64.encodeToString(sealed, Base64.NO_WRAP)).apply()
    }

    override fun remove(deviceId: String) {
        prefs.edit().remove(deviceId).apply()
    }

    private companion object {
        const val PREFS = "ritmotu_atv_pins"
        const val KEYSET_PREFS = "ritmotu_atv_keyset"
        const val KEYSET_NAME = "pin_aead"
        const val MASTER_KEY_URI = "android-keystore://ritmotu_atv_master"
    }
}
