package com.scrabblepro.app.data

import android.content.Context
import com.scrabblepro.app.model.MatchSnapshot
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface MatchStorage {
    fun load(): MatchSnapshot?
    fun save(snapshot: MatchSnapshot)
    fun clear()
}

class SharedPrefsMatchStorage(context: Context) : MatchStorage {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override fun load(): MatchSnapshot? {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return null
        return runCatching { json.decodeFromString<MatchSnapshot>(raw) }.getOrNull()
    }

    override fun save(snapshot: MatchSnapshot) {
        runCatching {
            val encoded = json.encodeToString(snapshot)
            prefs.edit().putString(KEY_SNAPSHOT, encoded).apply()
        }
    }

    override fun clear() {
        prefs.edit().remove(KEY_SNAPSHOT).apply()
    }

    companion object {
        private const val PREFS_NAME = "scrabble_pro_match_prefs"
        private const val KEY_SNAPSHOT = "match_snapshot_v1"
    }
}

class InMemoryMatchStorage : MatchStorage {
    private var snapshot: MatchSnapshot? = null

    override fun load(): MatchSnapshot? = snapshot

    override fun save(snapshot: MatchSnapshot) {
        this.snapshot = snapshot
    }

    override fun clear() {
        snapshot = null
    }
}
