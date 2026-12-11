package com.musictime.app.data

import android.content.Context
import com.musictime.app.ui.ThemeMode

data class Playlist(val name: String, val songIds: List<Long>)

data class PlayEvent(val timestampMs: Long, val songId: Long)

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("musictime_prefs", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = runCatching {
            ThemeMode.valueOf(sp.getString(KEY_THEME, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
        set(value) {
            sp.edit().putString(KEY_THEME, value.name).apply()
        }

    fun favorites(): Set<Long> =
        (sp.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet())
            .mapNotNull { it.toLongOrNull() }
            .toSet()

    fun saveFavorites(ids: Set<Long>) {
        sp.edit().putStringSet(KEY_FAVORITES, ids.map { it.toString() }.toSet()).apply()
    }

    // Playlists are stored as lines: name<US>id1,id2,...  (US = unit separator)
    fun playlists(): List<Playlist> {
        val raw = sp.getString(KEY_PLAYLISTS, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split(SEP)
            if (parts.size < 2 || parts[0].isBlank()) return@mapNotNull null
            Playlist(
                name = parts[0],
                songIds = parts[1].split(",").mapNotNull { it.toLongOrNull() }
            )
        }
    }

    fun savePlaylists(playlists: List<Playlist>) {
        val raw = playlists.joinToString("\n") { playlist ->
            playlist.name.replace("\n", " ").replace(SEP, " ") + SEP +
                playlist.songIds.joinToString(",")
        }
        sp.edit().putString(KEY_PLAYLISTS, raw).apply()
    }

    fun playEvents(): List<PlayEvent> {
        val raw = sp.getString(KEY_EVENTS, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size != 2) return@mapNotNull null
            val ts = parts[0].toLongOrNull() ?: return@mapNotNull null
            val id = parts[1].toLongOrNull() ?: return@mapNotNull null
            PlayEvent(ts, id)
        }
    }

    fun recordPlay(songId: Long) {
        val events = (playEvents() + PlayEvent(System.currentTimeMillis(), songId))
            .takeLast(MAX_EVENTS)
        sp.edit()
            .putString(KEY_EVENTS, events.joinToString(";") { "${it.timestampMs}:${it.songId}" })
            .apply()
    }

    var equalizerEnabled: Boolean
        get() = sp.getBoolean(KEY_EQ_ENABLED, false)
        set(value) {
            sp.edit().putBoolean(KEY_EQ_ENABLED, value).apply()
        }

    var equalizerPreset: String
        get() = sp.getString(KEY_EQ_PRESET, "FLAT") ?: "FLAT"
        set(value) {
            sp.edit().putString(KEY_EQ_PRESET, value).apply()
        }

    /** Band levels in millibels, one per band (usually 5). */
    fun equalizerLevels(): List<Int> {
        val raw = sp.getString(KEY_EQ_LEVELS, "") ?: ""
        val parsed = raw.split(",").mapNotNull { it.toIntOrNull() }
        return if (parsed.isEmpty()) List(5) { 0 } else parsed
    }

    fun saveEqualizerLevels(levels: List<Int>) {
        sp.edit().putString(KEY_EQ_LEVELS, levels.joinToString(",")).apply()
    }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_FAVORITES = "favorite_ids"
        const val KEY_PLAYLISTS = "playlists"
        const val KEY_EVENTS = "play_events"
        const val KEY_EQ_ENABLED = "eq_enabled"
        const val KEY_EQ_PRESET = "eq_preset"
        const val KEY_EQ_LEVELS = "eq_levels"
        const val SEP = "\u001F"
        const val MAX_EVENTS = 2000
    }
}
