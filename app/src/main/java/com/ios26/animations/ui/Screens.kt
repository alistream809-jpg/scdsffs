package com.ios26.animations.ui

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.ios26.animations.data.AppState
import com.ios26.animations.data.Defaults
import com.ios26.animations.data.K
import com.ios26.animations.data.Profile
import com.ios26.animations.data.f
import com.ios26.animations.engine.BlurSupport
import com.ios26.animations.engine.Engine
import com.ios26.animations.engine.PermissionManager
import com.ios26.animations.engine.Perf
import com.ios26.animations.engine.SysStatus
import com.ios26.animations.engine.closeCfg
import com.ios26.animations.engine.closeStyle
import com.ios26.animations.engine.openCfg
import com.ios26.animations.engine.openStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class Screen { Home, Animate, Blur, Speed, Gesture, Profiles, Settings }

@Composable
fun ScreenColumn(title: String, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val g = LocalGlass.current
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = g.text)
                }
            }
            Text(title, style = MaterialTheme.typography.headlineLarge, color = g.text)
        }
        content()
        Spacer(Modifier.height(130.dp))
    }
}

@Composable
private fun TileRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

@Composable
private fun Note(text: String) {
    val g = LocalGlass.current
    GlassCard { Text(text, color = g.sub, fontSize = 13.sp, lineHeight = 18.sp) }
}

private fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

// ======================= HOME =======================

@Composable
fun HomeScreen(vm: MainViewModel, s: AppState, st: SysStatus, nav: (Screen) -> Unit) {
    val g = LocalGlass.current
    val ctx = LocalContext.current
    val p = s.active
    val scope = rememberCoroutineScope()
    val player = remember { Player(scope) }
    val cap = Perf.blurCap(s)
    val speed = p.f(K.S_TRANS)

    val blurText = when (st.blur) {
        BlurSupport.ENABLED -> t("Supported · On", "Destekleniyor · Açık", "Dəstəklənir · Aktiv")
        BlurSupport.DISABLED -> t("Turned off by system", "Sistem tarafından kapalı", "Sistem tərəfindən söndürülüb")
        BlurSupport.UNSUPPORTED -> t("Needs Android 12+", "Android 12+ gerekir", "Android 12+ tələb olunur")
    }
    val blurState = when (st.blur) {
        BlurSupport.ENABLED -> 0
        BlurSupport.DISABLED -> 1
        BlurSupport.UNSUPPORTED -> 2
    }

    ScreenColumn("iOS 26 Animations") {
        GlassCard {
            SectionLabel(t("Current profile", "Geçerli profil", "Cari profil"))
            Spacer(Modifier.height(4.dp))
            Text(p.name, style = MaterialTheme.typography.titleLarge, color = g.text)
            Text(
                "${Defaults.OPEN_STYLES[p.openStyle]}  ·  ${Defaults.CLOSE_STYLES[p.closeStyle]}",
                color = g.sub, fontSize = 13.sp
            )
        }

        GlassCard {
            player.Render(p.openCfg(), p.closeCfg(), 0f, cap)
            Spacer(Modifier.height(10.dp))
            Text(
                t("In-app preview of the active profile", "Aktif profilin uygulama içi önizlemesi", "Aktiv profilin tətbiqdaxili önbaxışı"),
                color = g.sub, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(t("Preview animation", "Animasyonu önizle", "Animasiyanı önbaxış"), Modifier.weight(1f), primary = true) {
                    player.both(p.openCfg(), p.closeCfg())
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(t("Profiles", "Profiller", "Profillər"), Modifier.weight(1f)) { nav(Screen.Profiles) }
                GlassButton(t("Settings", "Ayarlar", "Ayarlar"), Modifier.weight(1f)) { nav(Screen.Settings) }
            }
        }

        TileRow {
            StatusTile(
                t("Animation engine", "Animasyon motoru", "Animasiya mühərriki"),
                if (st.secure) t("In-app + system scale", "Uygulama içi + sistem ölçeği", "Tətbiqdaxili + sistem miqyası")
                else t("In-app only", "Yalnızca uygulama içi", "Yalnız tətbiqdaxili"),
                if (st.secure) 0 else 1, Modifier.weight(1f)
            )
            StatusTile(t("Blur", "Bulanıklık", "Bulanıqlıq"), blurText, blurState, Modifier.weight(1f))
        }
        TileRow {
            StatusTile(
                t("Accessibility", "Erişilebilirlik", "Əlçatanlıq"),
                if (st.accessibility) t("Enabled", "Etkin", "Aktiv") else t("Disabled · tap to enable", "Kapalı · açmak için dokun", "Deaktiv · aktiv etmək üçün toxun"),
                if (st.accessibility) 0 else 1, Modifier.weight(1f)
            ) { PermissionManager.openAccessibilitySettings(ctx) }
            StatusTile(
                t("Overlay permission", "Yer paylaşımı izni", "Üstdə göstərmə icazəsi"),
                t("Not required", "Gerekmiyor", "Tələb olunmur"), 0, Modifier.weight(1f)
            )
        }
        TileRow {
            StatusTile(t("Animation speed", "Animasyon hızı", "Animasiya sürəti"), fmt(speed, 2) + "x", 0, Modifier.weight(1f))
            StatusTile(
                t("System animation scale", "Sistem animasyon ölçeği", "Sistem animasiya miqyası"),
                if (st.secure) fmt(st.systemScale, 2) + "x" else t("Permission not granted", "İzin verilmedi", "İcazə verilməyib"),
                if (st.secure) 0 else 1, Modifier.weight(1f)
            ) { nav(Screen.Speed) }
        }

        GlassCard {
            SectionLabel(t("Quick settings", "Hızlı ayarlar", "Sürətli ayarlar"))
            Spacer(Modifier.height(10.dp))
            PillRow(
                Defaults.SPEED_PRESETS.map { it.first },
                Defaults.SPEED_PRESETS.indexOfFirst { abs(it.second - speed) < 0.01f }
            ) { vm.speedPreset(Defaults.SPEED_PRESETS[it].second) }
            Spacer(Modifier.height(10.dp))
            PillRow(Defaults.PERF_NAMES, s.perf) { vm.setPerf(it) }
            Spacer(Modifier.height(6.dp))
            SwitchRow(t("Transition blur", "Geçiş bulanıklığı", "Keçid bulanıqlığı"), p.f(K.B_TRANS) > 0.5f) {
                vm.set(K.B_TRANS, if (it) 1f else 0f)
            }
        }
    }
}

// ======================= ANIMATE =======================

@Composable
fun AnimateScreen(vm: MainViewModel, s: AppState) {
    val g = LocalGlass.current
    val p = s.active
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val player = remember { Player(scope) }
    val cap = Perf.blurCap(s)
    val os = p.openStyle
    val cs = p.closeStyle

    ScreenColumn(t("Animations", "Animasyonlar", "Animasiyalar")) {
        PillRow(listOf(t("Opening", "Açılış", "Açılış"), t("Closing", "Kapanış", "Bağlanma")), tab) { tab = it }

        GlassCard {
            player.Render(p.openCfg(), p.closeCfg(), 0f, cap)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(t("Play", "Oynat", "Oynat"), Modifier.weight(1f), primary = true) {
                    if (tab == 0) player.open(p.openCfg()) else player.close(p.closeCfg())
                }
                GlassButton(t("Open + close", "Aç + kapat", "Aç + bağla"), Modifier.weight(1f)) {
                    player.both(p.openCfg(), p.closeCfg())
                }
            }
        }

        GlassCard {
            if (tab == 0) {
                SectionLabel(t("Opening style", "Açılış stili", "Açılış üslubu"))
                Spacer(Modifier.height(8.dp))
                PillRow(Defaults.OPEN_STYLES, os) { vm.set(K.O_STYLE, it.toFloat()) }
                Spacer(Modifier.height(12.dp))
                val k = { f: String -> K.o(os, f) }
                GlassSlider(t("Speed", "Hız", "Sürət"), p.f(k("speed")), 0.5f..2f, "x", 2) { vm.set(k("speed"), it) }
                GlassSlider(t("Start scale", "Başlangıç ölçeği", "Başlanğıc miqyası"), p.f(k("s0")), 0.5f..1f, "", 2) { vm.set(k("s0"), it) }
                GlassSlider(t("End scale", "Bitiş ölçeği", "Son miqyas"), p.f(k("s1")), 0.9f..1.2f, "", 2) { vm.set(k("s1"), it) }
                GlassSlider(t("Opacity", "Opaklık", "Qeyri-şəffaflıq"), p.f(k("alpha")), 0f..1f, "%", 0, 100f) { vm.set(k("alpha"), it) }
                GlassSlider(t("Blur intensity", "Bulanıklık", "Bulanıqlıq"), p.f(k("blur")), 0f..100f, "%") { vm.set(k("blur"), it) }
                GlassSlider(t("Delay", "Gecikme", "Gecikmə"), p.f(k("delay")), 0f..500f, " ms") { vm.set(k("delay"), it) }
                SwitchRow(t("Spring physics", "Yay fiziği", "Yay fizikası"), p.f(k("spring")) > 0.5f) { vm.set(k("spring"), if (it) 1f else 0f) }
                if (p.f(k("spring")) > 0.5f) {
                    GlassSlider(t("Spring stiffness", "Yay sertliği", "Yay sərtliyi"), p.f(k("stiff")), 50f..2000f) { vm.set(k("stiff"), it) }
                    GlassSlider(t("Damping ratio", "Sönümleme oranı", "Sönmə əmsalı"), p.f(k("damp")), 0.2f..1.2f, "", 2) { vm.set(k("damp"), it) }
                } else {
                    GlassSlider(t("Duration", "Süre", "Müddət"), p.f(k("dur")), 100f..1500f, " ms") { vm.set(k("dur"), it) }
                    Text(t("Easing curve", "Yumuşatma eğrisi", "Yumşaltma əyrisi"), color = g.text, fontSize = 15.sp)
                    Spacer(Modifier.height(6.dp))
                    PillRow(Engine.EASINGS, p.f(k("ease")).toInt()) { vm.set(k("ease"), it.toFloat()) }
                }
            } else {
                SectionLabel(t("Closing style", "Kapanış stili", "Bağlanma üslubu"))
                Spacer(Modifier.height(8.dp))
                PillRow(Defaults.CLOSE_STYLES, cs) { vm.set(K.C_STYLE, it.toFloat()) }
                Spacer(Modifier.height(12.dp))
                val k = { f: String -> K.c(cs, f) }
                GlassSlider(t("Closing speed", "Kapanış hızı", "Bağlanma sürəti"), p.f(k("speed")), 0.5f..2f, "x", 2) { vm.set(k("speed"), it) }
                GlassSlider(t("End scale", "Bitiş ölçeği", "Son miqyas"), p.f(k("scale")), 0.5f..1f, "", 2) { vm.set(k("scale"), it) }
                GlassSlider(t("End opacity", "Bitiş opaklığı", "Son qeyri-şəffaflıq"), p.f(k("alpha")), 0f..1f, "%", 0, 100f) { vm.set(k("alpha"), it) }
                GlassSlider(t("Blur intensity", "Bulanıklık", "Bulanıqlıq"), p.f(k("blur")), 0f..100f, "%") { vm.set(k("blur"), it) }
                SwitchRow(t("Spring physics", "Yay fiziği", "Yay fizikası"), p.f(k("spring")) > 0.5f) { vm.set(k("spring"), if (it) 1f else 0f) }
                if (p.f(k("spring")) > 0.5f) {
                    GlassSlider(t("Spring stiffness", "Yay sertliği", "Yay sərtliyi"), p.f(k("stiff")), 50f..2000f) { vm.set(k("stiff"), it) }
                    GlassSlider(t("Damping ratio", "Sönümleme oranı", "Sönmə əmsalı"), p.f(k("damp")), 0.2f..1.2f, "", 2) { vm.set(k("damp"), it) }
                } else {
                    GlassSlider(t("Closing duration", "Kapanış süresi", "Bağlanma müddəti"), p.f(k("dur")), 100f..1500f, " ms") { vm.set(k("dur"), it) }
                    Text(t("Easing curve", "Yumuşatma eğrisi", "Yumşaltma əyrisi"), color = g.text, fontSize = 15.sp)
                    Spacer(Modifier.height(6.dp))
                    PillRow(Engine.EASINGS, p.f(k("ease")).toInt()) { vm.set(k("ease"), it.toFloat()) }
                }
            }
        }

        Note(
            t(
                "These styles drive this app's own screen transitions and the preview above. Other apps' launch and close animations belong to One UI and cannot be replaced without system privileges. For those, use Speed (global animation scale) and Blur (transition blur overlay).",
                "Bu stiller uygulamanın kendi ekran geçişlerini ve yukarıdaki önizlemeyi yönetir. Diğer uygulamaların açılış ve kapanış animasyonları One UI'a aittir ve sistem yetkisi olmadan değiştirilemez. Bunlar için Hız (genel animasyon ölçeği) ve Bulanıklık (geçiş bulanıklığı) bölümlerini kullanın.",
                "Bu üslublar tətbiqin öz ekran keçidlərini və yuxarıdakı önbaxışı idarə edir. Digər tətbiqlərin açılış və bağlanma animasiyaları One UI-a məxsusdur və sistem səlahiyyəti olmadan dəyişdirilə bilməz. Bunlar üçün Sürət (qlobal animasiya miqyası) və Bulanıqlıq (keçid bulanıqlığı) bölmələrindən istifadə edin."
            )
        )
    }
}

// ======================= BLUR =======================

@Composable
fun BlurScreen(vm: MainViewModel, s: AppState, st: SysStatus) {
    val g = LocalGlass.current
    val p = s.active
    val cap = Perf.blurCap(s)
    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(0f) }
    var pulsing by remember { mutableStateOf(false) }
    val maxDp = p.f(K.B_INT) * 0.3f * cap
    val bgDp = when {
        pulsing -> lerp(p.f(K.B_START), p.f(K.B_END), anim.value) / 100f * maxDp
        p.f(K.B_BG) > 0.5f -> maxDp
        else -> 0f
    }
    val presetNames = Defaults.BLUR_PRESETS.map { it.first }

    ScreenColumn(t("Blur engine", "Bulanıklık motoru", "Bulanıqlıq mühərriki")) {
        GlassCard {
            PreviewScene(1f, 1f, 0f, bgDp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(t("Play transition blur", "Geçiş bulanıklığını oynat", "Keçid bulanıqlığını oynat"), Modifier.weight(1f), primary = true) {
                    scope.launch {
                        pulsing = true
                        anim.snapTo(0f)
                        anim.animateTo(1f, tween((p.f(K.B_FADE) / (p.f(K.B_SPEED) * p.f(K.S_BLUR))).toInt().coerceAtLeast(1)))
                        delay(250)
                        pulsing = false
                    }
                }
                GlassButton(t("Reset", "Sıfırla", "Sıfırla"), Modifier.weight(1f)) { vm.resetKeys(K.BLUR_KEYS) }
            }
        }

        GlassCard {
            SectionLabel(t("Presets", "Hazır ayarlar", "Hazır ayarlar"))
            Spacer(Modifier.height(8.dp))
            PillRow(presetNames, presetNames.indexOfFirst { n -> Defaults.BLUR_PRESETS.first { it.first == n }.second.all { (k, v) -> abs(p.f(k) - v) < 0.01f } }) {
                vm.setMany(Defaults.BLUR_PRESETS[it].second)
            }
            Spacer(Modifier.height(12.dp))
            GlassSlider(t("Blur intensity", "Bulanıklık yoğunluğu", "Bulanıqlıq intensivliyi"), p.f(K.B_INT), 0f..100f, "%") { vm.set(K.B_INT, it) }
            GlassSlider(t("Blur fade duration", "Bulanıklık geçiş süresi", "Bulanıqlıq müddəti"), p.f(K.B_FADE), 100f..1500f, " ms") { vm.set(K.B_FADE, it) }
            GlassSlider(t("Blur start point", "Bulanıklık başlangıcı", "Bulanıqlıq başlanğıcı"), p.f(K.B_START), 0f..100f, "%") { vm.set(K.B_START, it) }
            GlassSlider(t("Blur end point", "Bulanıklık bitişi", "Bulanıqlıq sonu"), p.f(K.B_END), 0f..100f, "%") { vm.set(K.B_END, it) }
            GlassSlider(t("Blur animation speed", "Bulanıklık animasyon hızı", "Bulanıqlıq animasiya sürəti"), p.f(K.B_SPEED), 0.5f..2f, "x", 2) { vm.set(K.B_SPEED, it) }
        }

        GlassCard {
            SwitchRow(
                t("Background blur", "Arka plan bulanıklığı", "Arxa fon bulanıqlığı"), p.f(K.B_BG) > 0.5f,
                t("Blurs the backdrop in this app's previews", "Uygulama önizlemelerinde arka planı bulanıklaştırır", "Tətbiq önbaxışlarında arxa fonu bulanıqlaşdırır")
            ) { vm.set(K.B_BG, if (it) 1f else 0f) }
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                t("Window blur", "Pencere bulanıklığı", "Pəncərə bulanıqlığı"), p.f(K.B_WIN) > 0.5f,
                t("Real window blur over other apps (Android 12+, needs the accessibility service)", "Diğer uygulamaların üzerinde gerçek pencere bulanıklığı (Android 12+, erişilebilirlik servisi gerekir)", "Digər tətbiqlərin üzərində real pəncərə bulanıqlığı (Android 12+, əlçatanlıq xidməti lazımdır)")
            ) { vm.set(K.B_WIN, if (it) 1f else 0f) }
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                t("Transition blur", "Geçiş bulanıklığı", "Keçid bulanıqlığı"), p.f(K.B_TRANS) > 0.5f,
                t("Short blur pulse when you switch apps", "Uygulama değiştirirken kısa bulanıklık", "Tətbiq dəyişərkən qısa bulanıqlıq")
            ) { vm.set(K.B_TRANS, if (it) 1f else 0f) }
        }

        val state = when (st.blur) {
            BlurSupport.ENABLED -> t("Window blur is supported and currently enabled on this device.", "Pencere bulanıklığı bu cihazda destekleniyor ve açık.", "Pəncərə bulanıqlığı bu cihazda dəstəklənir və aktivdir.")
            BlurSupport.DISABLED -> t("Window blur is turned off by the system (battery saver or developer setting). Previews still work.", "Pencere bulanıklığı sistem tarafından kapatılmış (pil tasarrufu veya geliştirici ayarı). Önizlemeler çalışmaya devam eder.", "Pəncərə bulanıqlığı sistem tərəfindən söndürülüb. Önbaxışlar işləməyə davam edir.")
            BlurSupport.UNSUPPORTED -> t("Blur needs Android 12 or newer.", "Bulanıklık için Android 12 veya üzeri gerekir.", "Bulanıqlıq üçün Android 12 və ya yuxarı lazımdır.")
        }
        Note(state + " " + t(
            "Blur radius is capped by your Performance mode and Animation quality (Settings) to protect frame rate.",
            "Bulanıklık yarıçapı kare hızını korumak için Performans modu ve Animasyon kalitesi ile sınırlandırılır (Ayarlar).",
            "Bulanıqlıq radiusu kadr tezliyini qorumaq üçün Performans rejimi və Animasiya keyfiyyəti ilə məhdudlaşdırılır (Ayarlar)."
        ))
    }
}

// ======================= SPEED =======================

@Composable
fun SpeedScreen(vm: MainViewModel, s: AppState, st: SysStatus) {
    val g = LocalGlass.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val p = s.active
    var confirm by remember { mutableStateOf(false) }
    val target = PermissionManager.scaleFor(p.f(K.S_TRANS))

    ScreenColumn(t("Speed", "Hız", "Sürət")) {
        GlassCard {
            SectionLabel(t("Global presets", "Genel hazır ayarlar", "Qlobal hazır ayarlar"))
            Spacer(Modifier.height(8.dp))
            PillRow(Defaults.SPEED_PRESETS.map { it.first }, Defaults.SPEED_PRESETS.indexOfFirst { abs(it.second - p.f(K.S_TRANS)) < 0.01f && abs(it.second - p.f(K.S_OPEN)) < 0.01f }) {
                vm.speedPreset(Defaults.SPEED_PRESETS[it].second)
            }
            Spacer(Modifier.height(12.dp))
            GlassSlider(t("Opening speed", "Açılış hızı", "Açılış sürəti"), p.f(K.S_OPEN), 0.25f..3f, "x", 2) { vm.set(K.S_OPEN, it) }
            GlassSlider(t("Closing speed", "Kapanış hızı", "Bağlanma sürəti"), p.f(K.S_CLOSE), 0.25f..3f, "x", 2) { vm.set(K.S_CLOSE, it) }
            GlassSlider(t("Transition speed", "Geçiş hızı", "Keçid sürəti"), p.f(K.S_TRANS), 0.25f..3f, "x", 2) { vm.set(K.S_TRANS, it) }
            GlassSlider(t("Gesture speed", "Hareket hızı", "Jest sürəti"), p.f(K.S_GEST), 0.25f..3f, "x", 2) { vm.set(K.S_GEST, it) }
            GlassSlider(t("Blur speed", "Bulanıklık hızı", "Bulanıqlıq sürəti"), p.f(K.S_BLUR), 0.25f..3f, "x", 2) { vm.set(K.S_BLUR, it) }
            Text(
                t("Exact per-style durations are in Animations.", "Stile özel süreler Animasyonlar bölümünde.", "Üsluba aid müddətlər Animasiyalar bölməsindədir."),
                color = g.sub, fontSize = 12.sp
            )
        }

        GlassCard {
            SectionLabel(t("System animation scale", "Sistem animasyon ölçeği", "Sistem animasiya miqyası"))
            Spacer(Modifier.height(6.dp))
            Text(
                t("Current: ", "Mevcut: ", "Cari: ") + fmt(st.systemScale, 2) + "x   ·   " + t("Target: ", "Hedef: ", "Hədəf: ") + fmt(target, 2) + "x",
                color = g.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                t(
                    "This is the same window, transition and animator scale as Developer options. It is the only non-root way to speed up or slow down other apps' animations, and it needs a one-time permission granted from a computer.",
                    "Bu, Geliştirici seçenekleri'ndeki pencere, geçiş ve animatör ölçeğiyle aynıdır. Diğer uygulamaların animasyonlarını root olmadan hızlandırmanın veya yavaşlatmanın tek yoludur ve bilgisayardan bir kez verilen izin gerektirir.",
                    "Bu, Developer options-dakı pəncərə, keçid və animator miqyası ilə eynidir. Digər tətbiqlərin animasiyalarını rootsuz sürətləndirməyin və ya yavaşlatmanın yeganə yoludur və kompüterdən bir dəfə verilən icazə tələb edir."
                ),
                color = g.sub, fontSize = 13.sp, lineHeight = 18.sp
            )
            Spacer(Modifier.height(12.dp))
            if (st.secure) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(t("Apply to system", "Sisteme uygula", "Sistemə tətbiq et"), Modifier.weight(1f), primary = true) { confirm = true }
                    GlassButton(t("Restore 1x", "1x'e döndür", "1x-ə qaytar"), Modifier.weight(1f)) {
                        toast(ctx, if (vm.restoreSystemScale()) "1.00x" else "Failed")
                    }
                }
            } else {
                Text(
                    PermissionManager.ADB_COMMAND,
                    color = g.text, fontSize = 12.sp, fontFamily = FontFamily.Monospace,
                    modifier = Modifier.fillMaxWidth().background(g.chip, RoundedCornerShape(12.dp)).padding(12.dp)
                )
                Spacer(Modifier.height(10.dp))
                GlassButton(t("Copy ADB command", "ADB komutunu kopyala", "ADB əmrini kopyala"), Modifier.fillMaxWidth(), primary = true) {
                    clipboard.setText(AnnotatedString(PermissionManager.ADB_COMMAND))
                    toast(ctx, t("Copied", "Kopyalandı", "Kopyalandı"))
                }
            }
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(t("Change system animation scale?", "Sistem animasyon ölçeği değiştirilsin mi?", "Sistem animasiya miqyası dəyişdirilsin?")) },
            text = {
                Text(
                    t(
                        "Window, transition and animator scales will be set to ${fmt(target, 2)}x for the whole device. You can restore 1x here at any time.",
                        "Pencere, geçiş ve animatör ölçekleri tüm cihaz için ${fmt(target, 2)}x yapılacak. İstediğiniz zaman buradan 1x'e döndürebilirsiniz.",
                        "Pəncərə, keçid və animator miqyasları bütün cihaz üçün ${fmt(target, 2)}x olacaq. İstənilən vaxt buradan 1x-ə qaytara bilərsiniz."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    toast(ctx, if (vm.applySystemScale()) fmt(target, 2) + "x" else "Failed")
                }) { Text(t("Apply", "Uygula", "Tətbiq et")) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(t("Cancel", "İptal", "Ləğv et")) } }
        )
    }
}

// ======================= GESTURES =======================

@Composable
private fun GestureDemo(
    title: String,
    hint: String,
    vertical: Boolean,
    signed: Boolean,
    p: Profile,
    transform: GraphicsLayerScope.(Float) -> Unit
) {
    val g = LocalGlass.current
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var sizePx by remember { mutableFloatStateOf(1f) }
    val speed = p.f(K.S_GEST)
    val sens = p.f(K.G_SENS)
    val velLimit = p.f(K.G_VEL) * 1000f
    val spec = spring<Float>(
        dampingRatio = p.f(K.G_DAMP).coerceIn(0.1f, 1.5f),
        stiffness = (p.f(K.G_STIFF) * speed * speed).coerceAtLeast(30f)
    )

    GlassCard {
        Text(title, color = g.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(hint, color = g.sub, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(190.dp)
                .background(g.chip, RoundedCornerShape(22.dp))
                .onSizeChanged { sizePx = (if (vertical) it.height else it.width).toFloat().coerceAtLeast(1f) }
                .draggable(
                    orientation = if (vertical) Orientation.Vertical else Orientation.Horizontal,
                    state = rememberDraggableState { d ->
                        val delta = (if (vertical) -d else d) * sens / sizePx
                        val raw = progress.value + delta
                        val next = if (signed) raw.coerceIn(-1f, 1f) else raw.coerceIn(0f, 1f)
                        scope.launch { progress.snapTo(next) }
                    },
                    onDragStopped = { v ->
                        val vv = if (vertical) -v else v
                        scope.launch {
                            val pv = progress.value
                            val fast = if (signed) abs(vv) > velLimit else vv > velLimit
                            if (abs(pv) > 0.45f || fast) {
                                progress.animateTo(if (signed && pv < 0f) -1f else 1f, spec)
                                delay(300)
                            }
                            progress.animateTo(0f, spec)
                        }
                    }
                )
        ) {
            Box(
                Modifier
                    .align(Alignment.Center)
                    .fillMaxHeight(0.82f)
                    .fillMaxWidth(0.55f)
                    .graphicsLayer {
                        clip = true
                        shape = RoundedCornerShape(24.dp)
                        this.transform(progress.value)
                    }
                    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFE9EDFB))))
            ) { MockWindowContent() }
        }
    }
}

@Composable
fun GestureScreen(vm: MainViewModel, s: AppState) {
    val p = s.active
    ScreenColumn(t("Gestures", "Hareketler", "Jestlər")) {
        GlassCard {
            SectionLabel(t("Gesture feel", "Hareket hissi", "Jest hissi"))
            Spacer(Modifier.height(8.dp))
            GlassSlider(t("Swipe velocity threshold", "Kaydırma hız eşiği", "Sürüşdürmə sürət həddi"), p.f(K.G_VEL), 0.3f..3f, "x", 2) { vm.set(K.G_VEL, it) }
            GlassSlider(t("Gesture sensitivity", "Hareket hassasiyeti", "Jest həssaslığı"), p.f(K.G_SENS), 0.5f..2f, "x", 2) { vm.set(K.G_SENS, it) }
            GlassSlider(t("Spring response (stiffness)", "Yay tepkisi (sertlik)", "Yay reaksiyası (sərtlik)"), p.f(K.G_STIFF), 100f..1500f) { vm.set(K.G_STIFF, it) }
            GlassSlider(t("Spring damping", "Yay sönümleme", "Yay sönmə"), p.f(K.G_DAMP), 0.2f..1f, "", 2) { vm.set(K.G_DAMP, it) }
            GlassSlider(t("Gesture speed", "Hareket hızı", "Jest sürəti"), p.f(K.S_GEST), 0.25f..3f, "x", 2) { vm.set(K.S_GEST, it) }
        }
        GestureDemo(
            t("Swipe", "Kaydırma", "Sürüşdürmə"),
            t("Drag the card left or right; flick it to dismiss.", "Kartı sola veya sağa sürükleyin; fırlatarak kapatın.", "Kartı sola və ya sağa sürüşdürün."),
            vertical = false, signed = true, p = p
        ) { v ->
            translationX = v * size.width * 1.1f
            rotationZ = v * 10f
            alpha = 1f - abs(v) * 0.4f
        }
        GestureDemo(
            t("Back gesture", "Geri hareketi", "Geri jesti"),
            t("Drag to the right like an edge swipe.", "Kenardan kaydırır gibi sağa sürükleyin.", "Kənardan sürüşdürür kimi sağa çəkin."),
            vertical = false, signed = false, p = p
        ) { v ->
            val sc = 1f - 0.12f * v
            scaleX = sc
            scaleY = sc
            translationX = v * size.width * 0.18f
            shape = RoundedCornerShape((24 + 16 * v).dp)
        }
        GestureDemo(
            t("Home gesture", "Ana ekran hareketi", "Ana ekran jesti"),
            t("Drag upwards; release past the midpoint to go home.", "Yukarı sürükleyin; yarıyı geçince ana ekrana gider.", "Yuxarı çəkin; yarıdan keçəndə ana ekrana gedir."),
            vertical = true, signed = false, p = p
        ) { v ->
            val sc = 1f - 0.5f * v
            scaleX = sc
            scaleY = sc
            translationY = -v * size.height * 0.6f
            alpha = 1f - 0.4f * v
            shape = RoundedCornerShape((24 + 24 * v).dp)
        }
        Note(
            t(
                "These are interactive previews inside the app. Samsung's system navigation gestures cannot be replaced without system privileges.",
                "Bunlar uygulama içi etkileşimli önizlemelerdir. Samsung'un sistem gezinme hareketleri sistem yetkisi olmadan değiştirilemez.",
                "Bunlar tətbiqdaxili interaktiv önbaxışlardır. Samsung-un sistem naviqasiya jestləri sistem səlahiyyəti olmadan dəyişdirilə bilməz."
            )
        )
    }
}

// ======================= FILE IO =======================

class FileIO(val exportProfile: (String) -> Unit, val exportAll: () -> Unit, val import: () -> Unit)

@Composable
fun rememberFileIO(vm: MainViewModel): FileIO {
    val ctx = LocalContext.current
    var pending by remember { mutableStateOf<String?>(null) }
    val okSaved = t("Saved", "Kaydedildi", "Saxlanıldı")
    val okImported = t("Imported", "İçe aktarıldı", "İdxal edildi")
    val failed = t("Failed", "Başarısız", "Uğursuz")

    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        val text = pending
        pending = null
        if (uri != null && text != null) {
            val ok = runCatching { ctx.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) } }.isSuccess
            toast(ctx, if (ok) okSaved else failed)
        }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val text = runCatching { ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } }.getOrNull()
            toast(ctx, if (text != null && vm.importJson(text)) okImported else failed)
        }
    }
    return FileIO(
        exportProfile = { id -> vm.exportProfile(id)?.let { pending = it; create.launch("ios26-profile.json") } },
        exportAll = { vm.exportAll()?.let { pending = it; create.launch("ios26-config.json") } },
        import = { open.launch(arrayOf("*/*")) }
    )
}

// ======================= PROFILES =======================

private sealed interface Dlg {
    data object Create : Dlg
    data class Rename(val id: String, val name: String) : Dlg
    data class Delete(val id: String) : Dlg
}

@Composable
fun ProfilesScreen(vm: MainViewModel, s: AppState, onBack: () -> Unit) {
    val g = LocalGlass.current
    val io = rememberFileIO(vm)
    var dlg by remember { mutableStateOf<Dlg?>(null) }

    ScreenColumn(t("Profiles", "Profiller", "Profillər"), onBack) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassButton(t("Create profile", "Profil oluştur", "Profil yarat"), Modifier.weight(1f), primary = true) { dlg = Dlg.Create }
            GlassButton(t("Import profile", "Profil içe aktar", "Profil idxal et"), Modifier.weight(1f)) { io.import() }
        }
        s.profiles.forEach { pr ->
            val active = pr.id == s.activeId
            GlassCard(onClick = { vm.activate(pr.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(pr.name, color = g.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${Defaults.OPEN_STYLES[pr.openStyle]} · ${Defaults.CLOSE_STYLES[pr.closeStyle]} · ${fmt(pr.f(K.S_TRANS), 2)}x",
                            color = g.sub, fontSize = 12.sp
                        )
                    }
                    if (active) Text(t("Active", "Aktif", "Aktiv"), color = g.green, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(t("Rename", "Yeniden adlandır", "Adını dəyiş")) { dlg = Dlg.Rename(pr.id, pr.name) }
                    GlassButton(t("Duplicate", "Çoğalt", "Dublikat")) { vm.duplicate(pr.id) }
                    GlassButton(t("Export", "Dışa aktar", "İxrac")) { io.exportProfile(pr.id) }
                    GlassButton(t("Reset", "Sıfırla", "Sıfırla")) { vm.resetProfile(pr.id) }
                    GlassButton(t("Delete", "Sil", "Sil"), enabled = s.profiles.size > 1) { dlg = Dlg.Delete(pr.id) }
                }
            }
        }
    }

    when (val d = dlg) {
        null -> Unit
        is Dlg.Create, is Dlg.Rename -> {
            var name by remember(d) { mutableStateOf((d as? Dlg.Rename)?.name ?: "") }
            AlertDialog(
                onDismissRequest = { dlg = null },
                title = { Text(if (d is Dlg.Create) t("Create profile", "Profil oluştur", "Profil yarat") else t("Rename", "Yeniden adlandır", "Adını dəyiş")) },
                text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, label = { Text(t("Name", "Ad", "Ad")) }) },
                confirmButton = {
                    TextButton(onClick = {
                        if (d is Dlg.Rename) vm.rename(d.id, name) else vm.createProfile(name)
                        dlg = null
                    }) { Text(t("Save", "Kaydet", "Saxla")) }
                },
                dismissButton = { TextButton(onClick = { dlg = null }) { Text(t("Cancel", "İptal", "Ləğv et")) } }
            )
        }
        is Dlg.Delete -> AlertDialog(
            onDismissRequest = { dlg = null },
            title = { Text(t("Delete profile?", "Profil silinsin mi?", "Profil silinsin?")) },
            confirmButton = { TextButton(onClick = { vm.delete(d.id); dlg = null }) { Text(t("Delete", "Sil", "Sil")) } },
            dismissButton = { TextButton(onClick = { dlg = null }) { Text(t("Cancel", "İptal", "Ləğv et")) } }
        )
    }
}

// ======================= SETTINGS =======================

@Composable
fun SettingsScreen(vm: MainViewModel, s: AppState, st: SysStatus, onBack: () -> Unit) {
    val g = LocalGlass.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val io = rememberFileIO(vm)
    var confirmReset by remember { mutableStateOf(false) }
    val version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "1.0.0"

    ScreenColumn(t("Settings", "Ayarlar", "Ayarlar"), onBack) {
        GlassCard {
            SectionLabel(t("Language", "Dil", "Dil"))
            Spacer(Modifier.height(8.dp))
            PillRow(listOf("English", "Türkçe", "Azərbaycanca"), s.lang) { vm.setLang(it) }
            Spacer(Modifier.height(14.dp))
            SectionLabel(t("Theme", "Tema", "Tema"))
            Spacer(Modifier.height(8.dp))
            PillRow(listOf(t("System", "Sistem", "Sistem"), t("Light", "Açık", "İşıqlı"), t("Dark", "Koyu", "Tünd")), s.theme) { vm.setTheme(it) }
            Spacer(Modifier.height(14.dp))
            SectionLabel(t("Animation quality", "Animasyon kalitesi", "Animasiya keyfiyyəti"))
            Spacer(Modifier.height(8.dp))
            PillRow(listOf(t("Low", "Düşük", "Aşağı"), t("Medium", "Orta", "Orta"), t("High", "Yüksek", "Yüksək")), s.quality) { vm.setQuality(it) }
            Spacer(Modifier.height(14.dp))
            SectionLabel(t("Performance mode", "Performans modu", "Performans rejimi"))
            Spacer(Modifier.height(8.dp))
            PillRow(Defaults.PERF_NAMES, s.perf) { vm.setPerf(it) }
            Spacer(Modifier.height(6.dp))
            Text(
                t(
                    "Maximum Smoothness: full blur. Balanced: blur capped at 70%. Battery Saver: no blur and no overlay.",
                    "Maksimum akıcılık: tam bulanıklık. Dengeli: bulanıklık %70 ile sınırlı. Pil tasarrufu: bulanıklık ve yer paylaşımı yok.",
                    "Maksimum axıcılıq: tam bulanıqlıq. Balanslı: bulanıqlıq 70% ilə məhdud. Batareya qənaəti: bulanıqlıq və overlay yoxdur."
                ),
                color = g.sub, fontSize = 12.sp
            )
            Spacer(Modifier.height(14.dp))
            SectionLabel(t("Default profile", "Varsayılan profil", "Defolt profil"))
            Spacer(Modifier.height(8.dp))
            PillRow(s.profiles.map { it.name }, s.profiles.indexOfFirst { it.id == s.activeId }) { vm.activate(s.profiles[it].id) }
        }

        GlassCard {
            SectionLabel(t("Permission management", "İzin yönetimi", "İcazə idarəsi"))
            Spacer(Modifier.height(8.dp))
            Text(t("Accessibility service", "Erişilebilirlik servisi", "Əlçatanlıq xidməti") + ": " +
                if (st.accessibility) t("Enabled", "Etkin", "Aktiv") else t("Disabled", "Kapalı", "Deaktiv"),
                color = g.text, fontWeight = FontWeight.SemiBold)
            Text(
                t(
                    "Needed only to know when another app opens, so a short blur can be drawn over the transition. It cannot read your screen, text or input. You enable it yourself and can disable it at any time.",
                    "Yalnızca başka bir uygulamanın ne zaman açıldığını bilmek ve geçişin üzerine kısa bir bulanıklık çizmek için gerekir. Ekranınızı, metninizi veya girdinizi okuyamaz. Kendiniz açarsınız, istediğiniz zaman kapatabilirsiniz.",
                    "Yalnız başqa tətbiqin nə vaxt açıldığını bilmək və keçid üzərində qısa bulanıqlıq çəkmək üçün lazımdır. Ekranınızı, mətninizi və ya daxiletmənizi oxuya bilməz. Özünüz aktiv edirsiniz, istədiyiniz vaxt söndürə bilərsiniz."
                ),
                color = g.sub, fontSize = 12.sp, lineHeight = 17.sp
            )
            Spacer(Modifier.height(8.dp))
            GlassButton(t("Open accessibility settings", "Erişilebilirlik ayarlarını aç", "Əlçatanlıq ayarlarını aç")) { PermissionManager.openAccessibilitySettings(ctx) }
            Spacer(Modifier.height(14.dp))
            Text(t("Secure settings (animation scale)", "Güvenli ayarlar (animasyon ölçeği)", "Təhlükəsiz ayarlar (animasiya miqyası)") + ": " +
                if (st.secure) t("Granted", "Verildi", "Verilib") else t("Not granted", "Verilmedi", "Verilməyib"),
                color = g.text, fontWeight = FontWeight.SemiBold)
            if (!st.secure) {
                Spacer(Modifier.height(8.dp))
                GlassButton(t("Copy ADB command", "ADB komutunu kopyala", "ADB əmrini kopyala")) {
                    clipboard.setText(AnnotatedString(PermissionManager.ADB_COMMAND))
                    toast(ctx, t("Copied", "Kopyalandı", "Kopyalandı"))
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(t("Overlay permission", "Yer paylaşımı izni", "Üstdə göstərmə icazəsi") + ": " + t("Not required", "Gerekmiyor", "Tələb olunmur"),
                color = g.text, fontWeight = FontWeight.SemiBold)
            Text(
                t("The blur overlay is an accessibility window, so SYSTEM_ALERT_WINDOW is never requested.", "Bulanıklık katmanı bir erişilebilirlik penceresidir, bu yüzden SYSTEM_ALERT_WINDOW hiç istenmez.", "Bulanıqlıq qatı əlçatanlıq pəncərəsidir, ona görə SYSTEM_ALERT_WINDOW heç vaxt istənmir."),
                color = g.sub, fontSize = 12.sp
            )
        }

        GlassCard {
            SectionLabel(t("Configuration", "Yapılandırma", "Konfiqurasiya"))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(t("Export", "Dışa aktar", "İxrac"), Modifier.weight(1f)) { io.exportAll() }
                GlassButton(t("Import", "İçe aktar", "İdxal"), Modifier.weight(1f)) { io.import() }
            }
            Spacer(Modifier.height(8.dp))
            GlassButton(t("Reset settings", "Ayarları sıfırla", "Ayarları sıfırla"), Modifier.fillMaxWidth()) { confirmReset = true }
        }

        GlassCard {
            SectionLabel(t("About", "Hakkında", "Haqqında"))
            Spacer(Modifier.height(6.dp))
            Text("iOS 26 Animations", color = g.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(t("Version", "Sürüm", "Versiya") + " $version", color = g.sub, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                t(
                    "What works without root:\nA. Inside this app: all opening/closing styles, previews, springs, blur, gestures, profiles.\nB. Other apps: global animation speed (after the one-time ADB grant) and a transition blur pulse (accessibility service, Android 12+).\nC. Not possible without root or OEM access: replacing One UI's per-app launch/close animations, the Samsung launcher, or system navigation gestures. These are not offered.",
                    "Root olmadan çalışanlar:\nA. Uygulama içinde: tüm açılış/kapanış stilleri, önizlemeler, yaylar, bulanıklık, hareketler, profiller.\nB. Diğer uygulamalar: genel animasyon hızı (tek seferlik ADB izninden sonra) ve geçiş bulanıklığı (erişilebilirlik servisi, Android 12+).\nC. Root veya OEM erişimi olmadan imkânsız: One UI'ın uygulama başına açılış/kapanış animasyonlarını, Samsung başlatıcısını veya sistem gezinme hareketlerini değiştirmek. Bunlar sunulmaz.",
                    "Rootsuz işləyənlər:\nA. Tətbiq daxilində: bütün açılış/bağlanma üslubları, önbaxışlar, yaylar, bulanıqlıq, jestlər, profillər.\nB. Digər tətbiqlər: qlobal animasiya sürəti (bir dəfəlik ADB icazəsindən sonra) və keçid bulanıqlığı (əlçatanlıq xidməti, Android 12+).\nC. Root və ya OEM girişi olmadan mümkün deyil: One UI-ın tətbiq üzrə açılış/bağlanma animasiyalarını, Samsung launcher-i və ya sistem naviqasiya jestlərini dəyişmək. Bunlar təklif edilmir."
                ),
                color = g.sub, fontSize = 12.sp, lineHeight = 17.sp
            )
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(t("Reset settings?", "Ayarlar sıfırlansın mı?", "Ayarlar sıfırlansın?")) },
            text = { Text(t("Language, theme, quality and performance mode return to defaults. Profiles are kept.", "Dil, tema, kalite ve performans modu varsayılana döner. Profiller korunur.", "Dil, tema, keyfiyyət və performans rejimi defolta qayıdır. Profillər saxlanılır.")) },
            confirmButton = { TextButton(onClick = { vm.resetSettings(); confirmReset = false }) { Text(t("Reset", "Sıfırla", "Sıfırla")) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(t("Cancel", "İptal", "Ləğv et")) } }
        )
    }
}
