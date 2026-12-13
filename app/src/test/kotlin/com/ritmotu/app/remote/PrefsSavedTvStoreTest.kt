package com.ritmotu.app.remote

import android.content.SharedPreferences
import com.ritmotu.core.data.connection.TvPlatform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class PrefsSavedTvStoreTest {
    private val prefs = MemoryPrefs()
    private val store = PrefsSavedTvStore(prefs)
    private val tv = SavedTv("a1", "Living room", "192.168.1.20", TvPlatform.ANDROID_TV)

    @Test fun `entries saved before nicknames existed still read`() {
        prefs.values += mapOf(
            "ids" to setOf("old"),
            "old/name" to "Den",
            "old/host" to "10.0.0.8",
            "old/platform" to "FIRE_TV"
        )
        assertEquals(listOf(SavedTv("old", "Den", "10.0.0.8", TvPlatform.FIRE_TV)), store.all())
        assertEquals("Den", store.all().single().label)
    }

    @Test fun `a nickname is stored, survives a later save and can be cleared`() {
        store.save(tv)
        store.rename("a1", "Bedroom")
        assertEquals("Bedroom", store.all().single().label)
        store.save(tv.copy(name = "Living room TV"))
        assertEquals("Bedroom", store.last()?.nickname)
        assertEquals("Living room TV", store.last()?.name)
        store.rename("a1", null)
        assertNull(store.last()?.nickname)
        assertEquals("Living room TV", store.last()?.label)
    }

    @Test fun `renaming an unknown TV saves nothing and forgetting removes the nickname`() {
        store.rename("ghost", "Kitchen")
        assertFalse(prefs.values.keys.any { it.startsWith("ghost/") })
        store.save(tv)
        store.rename("a1", "Bedroom")
        store.remove("a1")
        assertFalse(prefs.values.keys.any { it.startsWith("a1/") })
    }

    @Test fun `saved TVs sort by the name the user sees`() {
        store.save(tv)
        store.save(SavedTv("b2", "Bedroom", "192.168.1.21", TvPlatform.ANDROID_TV))
        store.rename("a1", "Attic")
        assertEquals(listOf("Attic", "Bedroom"), store.all().map { it.label })
    }

    /** Just enough of [SharedPreferences] for the store, kept in a map. */
    private class MemoryPrefs : SharedPreferences {
        val values = mutableMapOf<String, Any?>()

        override fun getAll(): Map<String, *> = values.toMap()

        override fun getString(key: String, defValue: String?) = values[key] as String? ?: defValue

        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String, defValues: Set<String>?) = values[key] as Set<String>? ?: defValues

        override fun getInt(key: String, defValue: Int) = values[key] as Int? ?: defValue

        override fun getLong(key: String, defValue: Long) = values[key] as Long? ?: defValue

        override fun getFloat(key: String, defValue: Float) = values[key] as Float? ?: defValue

        override fun getBoolean(key: String, defValue: Boolean) = values[key] as Boolean? ?: defValue

        override fun contains(key: String) = key in values

        override fun edit(): SharedPreferences.Editor = Editor()

        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) =
            Unit

        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) =
            Unit

        private inner class Editor : SharedPreferences.Editor {
            private val changes = mutableMapOf<String, Any?>()
            private val removed = mutableSetOf<String>()

            private fun put(key: String, value: Any?) = also { changes[key] = value }

            override fun putString(key: String, value: String?) = put(key, value)

            override fun putStringSet(key: String, values: Set<String>?) = put(key, values?.toSet())

            override fun putInt(key: String, value: Int) = put(key, value)

            override fun putLong(key: String, value: Long) = put(key, value)

            override fun putFloat(key: String, value: Float) = put(key, value)

            override fun putBoolean(key: String, value: Boolean) = put(key, value)

            override fun remove(key: String) = also { removed += key }

            override fun clear() = also { removed += values.keys }

            override fun commit(): Boolean {
                values -= removed
                values += changes
                return true
            }

            override fun apply() {
                commit()
            }
        }
    }
}
