package com.ios26.animations.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore(name = "settings")

class Repository(private val context: Context) {

    private object P {
        val PROFILES = stringPreferencesKey("profiles")
        val ACTIVE = stringPreferencesKey("active")
        val THEME = intPreferencesKey("theme")
        val LANG = intPreferencesKey("lang")
        val PERF = intPreferencesKey("perf")
        val QUALITY = intPreferencesKey("quality")
    }

    val state: Flow<AppState> = context.store.data.map { read(it) }

    private fun read(p: Preferences): AppState {
        val stored = runCatching { p[P.PROFILES]?.let { parseProfiles(it) } }.getOrNull()
        val profiles = if (stored.isNullOrEmpty()) Defaults.presets() else stored
        val active = p[P.ACTIVE]?.takeIf { id -> profiles.any { it.id == id } } ?: profiles.first().id
        return AppState(
            profiles = profiles,
            activeId = active,
            theme = p[P.THEME] ?: 0,
            lang = p[P.LANG] ?: 0,
            perf = p[P.PERF] ?: 1,
            quality = p[P.QUALITY] ?: 2
        )
    }

    private fun write(p: MutablePreferences, s: AppState) {
        p[P.PROFILES] = s.profiles.toJsonString()
        p[P.ACTIVE] = s.activeId
        p[P.THEME] = s.theme
        p[P.LANG] = s.lang
        p[P.PERF] = s.perf
        p[P.QUALITY] = s.quality
    }

    /** Atomic read-modify-write. */
    suspend fun update(transform: (AppState) -> AppState) {
        context.store.edit { p -> write(p, transform(read(p))) }
    }
}
