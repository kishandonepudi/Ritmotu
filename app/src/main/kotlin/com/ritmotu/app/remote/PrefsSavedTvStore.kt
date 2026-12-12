package com.ritmotu.app.remote

import android.content.Context
import androidx.core.content.edit
import com.ritmotu.core.data.connection.TvPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** [SavedTvStore] in private prefs (excluded from backup by `data_extraction_rules.xml`). */
@Singleton
class PrefsSavedTvStore @Inject constructor(@ApplicationContext context: Context) : SavedTvStore {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    init {
        // The single-TV store before F8 used this file; drop it so a forgotten TV leaves nothing behind.
        context.deleteSharedPreferences(LEGACY_PREFS)
    }

    @Synchronized
    override fun all(): List<SavedTv> =
        prefs.getStringSet(KEY_IDS, emptySet()).orEmpty().mapNotNull(::read).sortedBy { it.name.lowercase() }

    @Synchronized
    override fun last(): SavedTv? = prefs.getString(KEY_LAST, null)?.let(::read)

    @Synchronized
    override fun idFor(host: String, platform: TvPlatform): String =
        all().firstOrNull { it.host == host && it.platform == platform }?.id ?: UUID.randomUUID().toString()

    @Synchronized
    override fun save(tv: SavedTv) {
        val ids = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty() + tv.id
        prefs.edit {
            putStringSet(KEY_IDS, ids)
            putString(key(tv.id, NAME), tv.name)
            putString(key(tv.id, HOST), tv.host)
            putString(key(tv.id, PLATFORM), tv.platform.name)
            putString(KEY_LAST, tv.id)
        }
    }

    @Synchronized
    override fun remove(id: String) {
        val ids = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty() - id
        prefs.edit {
            putStringSet(KEY_IDS, ids)
            remove(key(id, NAME))
            remove(key(id, HOST))
            remove(key(id, PLATFORM))
            if (prefs.getString(KEY_LAST, null) == id) remove(KEY_LAST)
        }
    }

    private fun read(id: String): SavedTv? {
        val host = prefs.getString(key(id, HOST), null)
        val platform = TvPlatform.entries.firstOrNull { it.name == prefs.getString(key(id, PLATFORM), null) }
        return if (host == null || platform == null) {
            null
        } else {
            SavedTv(id, prefs.getString(key(id, NAME), null) ?: host, host, platform)
        }
    }

    private fun key(id: String, field: String) = "$id/$field"

    private companion object {
        const val PREFS = "ritmotu_saved_tvs"
        const val LEGACY_PREFS = "ritmotu_saved_tv"
        const val KEY_IDS = "ids"
        const val KEY_LAST = "last"
        const val NAME = "name"
        const val HOST = "host"
        const val PLATFORM = "platform"
    }
}
