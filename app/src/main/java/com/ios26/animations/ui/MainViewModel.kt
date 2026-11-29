package com.ios26.animations.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ios26.animations.App
import com.ios26.animations.data.AppState
import com.ios26.animations.data.Defaults
import com.ios26.animations.data.K
import com.ios26.animations.data.Profile
import com.ios26.animations.data.exportJson
import com.ios26.animations.data.f
import com.ios26.animations.data.importTransform
import com.ios26.animations.data.withActive
import com.ios26.animations.engine.PermissionManager
import com.ios26.animations.engine.SysStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as App).repo

    val state: StateFlow<AppState?> = repo.state.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _status = MutableStateFlow(PermissionManager.status(app))
    val status: StateFlow<SysStatus> = _status.asStateFlow()

    fun refresh() {
        _status.value = PermissionManager.status(getApplication())
    }

    private fun upd(t: (AppState) -> AppState) {
        viewModelScope.launch { repo.update(t) }
    }

    // ----- values of the active profile -----
    fun set(key: String, v: Float) = upd { s -> s.withActive { it.copy(values = it.values + (key to v)) } }
    fun setMany(m: Map<String, Float>) = upd { s -> s.withActive { it.copy(values = it.values + m) } }
    fun resetKeys(keys: Collection<String>) = setMany(keys.associateWith { Defaults.base[it] ?: 0f })
    fun speedPreset(x: Float) = setMany(K.SPEED_KEYS.associateWith { x })

    // ----- global settings -----
    fun setTheme(i: Int) = upd { it.copy(theme = i) }
    fun setLang(i: Int) = upd { it.copy(lang = i) }
    fun setPerf(i: Int) = upd { it.copy(perf = i) }
    fun setQuality(i: Int) = upd { it.copy(quality = i) }
    fun resetSettings() = upd { it.copy(theme = 0, lang = 0, perf = 1, quality = 2) }

    // ----- profiles -----
    fun activate(id: String) = upd { it.copy(activeId = id) }

    fun createProfile(name: String) = upd { s ->
        val p = Profile(UUID.randomUUID().toString(), name.trim().ifBlank { "Profile" }, Defaults.base)
        s.copy(profiles = s.profiles + p, activeId = p.id)
    }

    fun rename(id: String, name: String) = upd { s ->
        s.copy(profiles = s.profiles.map { if (it.id == id) it.copy(name = name.trim().ifBlank { it.name }) else it })
    }

    fun duplicate(id: String) = upd { s ->
        val src = s.profiles.firstOrNull { it.id == id } ?: return@upd s
        val copy = src.copy(id = UUID.randomUUID().toString(), name = src.name + " copy")
        s.copy(profiles = s.profiles + copy, activeId = copy.id)
    }

    fun delete(id: String) = upd { s ->
        if (s.profiles.size <= 1) return@upd s
        val rest = s.profiles.filter { it.id != id }
        s.copy(profiles = rest, activeId = if (s.activeId == id) rest.first().id else s.activeId)
    }

    fun resetProfile(id: String) = upd { s ->
        val original = Defaults.presets().firstOrNull { it.id == id }?.values ?: Defaults.base
        s.copy(profiles = s.profiles.map { if (it.id == id) it.copy(values = original) else it })
    }

    // ----- import / export -----
    fun exportProfile(id: String): String? = state.value?.profiles?.firstOrNull { it.id == id }?.exportJson()
    fun exportAll(): String? = state.value?.exportJson()

    fun importJson(text: String): Boolean {
        val transform = runCatching { importTransform(text) }.getOrNull() ?: return false
        upd(transform)
        return true
    }

    // ----- system animation scale (needs WRITE_SECURE_SETTINGS granted by the user through ADB) -----
    fun applySystemScale(): Boolean {
        val s = state.value ?: return false
        val ok = PermissionManager.writeScale(getApplication(), PermissionManager.scaleFor(s.active.f(K.S_TRANS)))
        refresh()
        return ok
    }

    fun restoreSystemScale(): Boolean {
        val ok = PermissionManager.writeScale(getApplication(), 1f)
        refresh()
        return ok
    }
}
