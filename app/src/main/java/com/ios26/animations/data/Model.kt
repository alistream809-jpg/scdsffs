package com.ios26.animations.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Keys of every persisted per-profile value. All values are stored as Float. */
object K {
    const val O_STYLE = "o_style"
    const val C_STYLE = "c_style"
    const val B_INT = "b_int"
    const val B_BG = "b_bg"
    const val B_WIN = "b_win"
    const val B_TRANS = "b_trans"
    const val B_FADE = "b_fade"
    const val B_START = "b_start"
    const val B_END = "b_end"
    const val B_SPEED = "b_speed"
    const val S_OPEN = "s_open"
    const val S_CLOSE = "s_close"
    const val S_TRANS = "s_trans"
    const val S_GEST = "s_gest"
    const val S_BLUR = "s_blur"
    const val G_VEL = "g_vel"
    const val G_SENS = "g_sens"
    const val G_STIFF = "g_stiff"
    const val G_DAMP = "g_damp"

    val OPEN_FIELDS = listOf("dur", "speed", "s0", "s1", "alpha", "blur", "stiff", "damp", "spring", "ease", "delay")
    val CLOSE_FIELDS = listOf("dur", "speed", "scale", "blur", "alpha", "ease", "stiff", "damp", "spring")
    val BLUR_KEYS = listOf(B_INT, B_BG, B_WIN, B_TRANS, B_FADE, B_START, B_END, B_SPEED)
    val SPEED_KEYS = listOf(S_OPEN, S_CLOSE, S_TRANS, S_GEST, S_BLUR)
    val GESTURE_KEYS = listOf(G_VEL, G_SENS, G_STIFF, G_DAMP)

    fun o(style: Int, field: String) = "o${style}_$field"
    fun c(style: Int, field: String) = "c${style}_$field"
}

data class Profile(val id: String, val name: String, val values: Map<String, Float>)

data class AppState(
    val profiles: List<Profile>,
    val activeId: String,
    val theme: Int = 0,      // 0 system, 1 light, 2 dark
    val lang: Int = 0,       // 0 en, 1 tr, 2 az
    val perf: Int = 1,       // 0 max smoothness, 1 balanced, 2 battery saver
    val quality: Int = 2     // 0 low, 1 medium, 2 high
) {
    val active: Profile get() = profiles.firstOrNull { it.id == activeId } ?: profiles.first()
}

fun Profile.f(key: String): Float = values[key] ?: Defaults.base[key] ?: 0f

fun AppState.withActive(change: (Profile) -> Profile): AppState {
    val id = active.id
    return copy(profiles = profiles.map { if (it.id == id) change(it) else it })
}

object Defaults {
    val OPEN_STYLES = listOf(
        "iOS Zoom", "Smooth Zoom", "Spring Zoom", "Fade In", "Scale In",
        "Blur Zoom", "Liquid Glass Transition", "Elastic Transition", "Soft Pop", "Custom Animation"
    )
    val CLOSE_STYLES = listOf(
        "iOS Close", "Zoom Out", "Smooth Shrink", "Spring Close", "Fade Out", "Blur Shrink", "Liquid Glass Close"
    )
    val PERF_NAMES = listOf("Maximum Smoothness", "Balanced", "Battery Saver")
    val SPEED_PRESETS = listOf(
        "Ultra Fast" to 2.5f, "Fast" to 1.6f, "Normal" to 1f,
        "Smooth" to 0.8f, "Ultra Smooth" to 0.65f, "Cinematic" to 0.45f
    )
    val BLUR_PRESETS: List<Pair<String, Map<String, Float>>> = listOf(
        "iOS 18" to mapOf(K.B_INT to 35f, K.B_FADE to 250f, K.B_START to 100f, K.B_END to 0f, K.B_SPEED to 1f),
        "iOS 26" to mapOf(K.B_INT to 55f, K.B_FADE to 350f, K.B_START to 100f, K.B_END to 0f, K.B_SPEED to 1f),
        "Liquid Glass" to mapOf(K.B_INT to 75f, K.B_FADE to 450f, K.B_START to 100f, K.B_END to 10f, K.B_SPEED to 1f),
        "Soft Glass" to mapOf(K.B_INT to 25f, K.B_FADE to 400f, K.B_START to 80f, K.B_END to 0f, K.B_SPEED to 1f),
        "Ultra Smooth" to mapOf(K.B_INT to 45f, K.B_FADE to 650f, K.B_START to 100f, K.B_END to 0f, K.B_SPEED to 0.8f)
    )

    // dur, speed, s0, s1, alpha, blur, stiff, damp, spring, ease, delay
    private val OPEN = listOf(
        listOf(450f, 1f, 0.85f, 1f, 0f, 0f, 400f, 0.82f, 1f, 0f, 0f),
        listOf(380f, 1f, 0.9f, 1f, 0.2f, 0f, 300f, 0.9f, 0f, 2f, 0f),
        listOf(500f, 1f, 0.7f, 1f, 0.3f, 0f, 300f, 0.6f, 1f, 0f, 0f),
        listOf(300f, 1f, 1f, 1f, 0f, 0f, 300f, 0.9f, 0f, 1f, 0f),
        listOf(350f, 1f, 0.6f, 1f, 0f, 0f, 300f, 0.9f, 0f, 3f, 0f),
        listOf(450f, 1f, 0.88f, 1f, 0f, 40f, 400f, 0.85f, 1f, 0f, 0f),
        listOf(600f, 1f, 0.92f, 1f, 0f, 60f, 250f, 0.75f, 1f, 0f, 0f),
        listOf(600f, 1f, 0.5f, 1f, 0.2f, 0f, 180f, 0.45f, 1f, 0f, 0f),
        listOf(350f, 1f, 0.8f, 1f, 0f, 0f, 700f, 0.5f, 1f, 0f, 0f),
        listOf(400f, 1f, 0.85f, 1f, 0f, 0f, 400f, 0.8f, 1f, 0f, 0f)
    )

    // dur, speed, scale, blur, alpha, ease, stiff, damp, spring
    private val CLOSE = listOf(
        listOf(350f, 1f, 0.92f, 0f, 0f, 0f, 500f, 0.9f, 1f),
        listOf(300f, 1f, 0.7f, 0f, 0f, 1f, 300f, 0.9f, 0f),
        listOf(350f, 1f, 0.85f, 0f, 0.2f, 2f, 300f, 0.9f, 0f),
        listOf(400f, 1f, 0.8f, 0f, 0f, 0f, 350f, 0.65f, 1f),
        listOf(250f, 1f, 1f, 0f, 0f, 1f, 300f, 0.9f, 0f),
        listOf(350f, 1f, 0.88f, 40f, 0f, 0f, 300f, 0.9f, 0f),
        listOf(450f, 1f, 0.9f, 55f, 0f, 0f, 300f, 0.8f, 1f)
    )

    val base: Map<String, Float> = buildMap {
        put(K.O_STYLE, 0f); put(K.C_STYLE, 0f)
        put(K.B_INT, 55f); put(K.B_BG, 1f); put(K.B_WIN, 1f); put(K.B_TRANS, 1f)
        put(K.B_FADE, 350f); put(K.B_START, 100f); put(K.B_END, 0f); put(K.B_SPEED, 1f)
        K.SPEED_KEYS.forEach { put(it, 1f) }
        put(K.G_VEL, 1f); put(K.G_SENS, 1f); put(K.G_STIFF, 400f); put(K.G_DAMP, 0.8f)
        OPEN.forEachIndexed { i, row -> K.OPEN_FIELDS.forEachIndexed { j, f -> put(K.o(i, f), row[j]) } }
        CLOSE.forEachIndexed { i, row -> K.CLOSE_FIELDS.forEachIndexed { j, f -> put(K.c(i, f), row[j]) } }
    }

    fun presets(): List<Profile> = listOf(
        Profile("ios26_default", "iOS 26 Default", base),
        Profile(
            "ios26_smooth", "iOS 26 Smooth",
            base + K.SPEED_KEYS.associateWith { 0.8f } + mapOf(K.o(0, "dur") to 520f, K.o(0, "damp") to 0.9f)
        ),
        Profile("liquid_glass", "Liquid Glass", base + mapOf(K.O_STYLE to 6f, K.C_STYLE to 6f, K.B_INT to 75f)),
        Profile(
            "ultra_performance", "Ultra Performance",
            base + K.SPEED_KEYS.associateWith { 2f } +
                mapOf(K.O_STYLE to 3f, K.C_STYLE to 4f, K.B_INT to 0f, K.B_BG to 0f, K.B_TRANS to 0f, K.B_WIN to 0f)
        ),
        Profile("custom", "Custom", base + mapOf(K.O_STYLE to 9f, K.C_STYLE to 1f))
    )
}

// ---------- JSON (export / import / persistence) ----------

private const val APP_TAG = "ios26animations"

fun Profile.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("name", name)
    .put("values", JSONObject().also { o -> values.forEach { (k, v) -> o.put(k, v.toDouble()) } })

fun profileFromJson(o: JSONObject, newId: Boolean = false): Profile {
    val v = o.getJSONObject("values")
    val m = HashMap<String, Float>()
    v.keys().forEach { k -> m[k] = v.getDouble(k).toFloat() }
    val id = if (newId) UUID.randomUUID().toString() else o.optString("id").ifEmpty { UUID.randomUUID().toString() }
    return Profile(id, o.getString("name"), Defaults.base + m)
}

fun parseProfiles(text: String): List<Profile> {
    val a = JSONArray(text)
    return List(a.length()) { profileFromJson(a.getJSONObject(it)) }
}

fun List<Profile>.toJsonString(): String = JSONArray().also { a -> forEach { a.put(it.toJson()) } }.toString()

fun Profile.exportJson(): String = JSONObject().put("app", APP_TAG).put("profile", toJson()).toString(2)

fun AppState.exportJson(): String = JSONObject()
    .put("app", APP_TAG)
    .put(
        "settings",
        JSONObject().put("theme", theme).put("lang", lang).put("perf", perf).put("quality", quality).put("active", activeId)
    )
    .put("profiles", JSONArray().also { a -> profiles.forEach { a.put(it.toJson()) } })
    .toString(2)

/** Parses an exported file. Throws on invalid content, otherwise returns the state transformation to apply. */
fun importTransform(text: String): (AppState) -> AppState {
    val o = JSONObject(text)
    require(o.optString("app") == APP_TAG) { "Not an iOS 26 Animations file" }
    if (o.has("profile")) {
        val p = profileFromJson(o.getJSONObject("profile"), newId = true)
        return { s -> s.copy(profiles = s.profiles + p, activeId = p.id) }
    }
    val arr = o.getJSONArray("profiles")
    val list = List(arr.length()) { profileFromJson(arr.getJSONObject(it)) }
    require(list.isNotEmpty())
    val st = o.optJSONObject("settings")
    return { s ->
        val wanted = st?.optString("active").orEmpty()
        s.copy(
            profiles = list,
            activeId = if (list.any { it.id == wanted }) wanted else list.first().id,
            theme = st?.optInt("theme", s.theme) ?: s.theme,
            lang = st?.optInt("lang", s.lang) ?: s.lang,
            perf = st?.optInt("perf", s.perf) ?: s.perf,
            quality = st?.optInt("quality", s.quality) ?: s.quality
        )
    }
}
