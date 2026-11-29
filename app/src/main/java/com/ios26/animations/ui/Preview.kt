package com.ios26.animations.ui

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.ios26.animations.engine.CloseCfg
import com.ios26.animations.engine.OpenCfg
import com.ios26.animations.engine.playClose
import com.ios26.animations.engine.playOpen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Drives the in-app preview with the exact same specs the engine uses for real transitions. */
class Player(private val scope: CoroutineScope) {
    val p = Animatable(0f)
    var phase by mutableIntStateOf(0) // 0 idle, 1 opening, 2 closing
    private var job: Job? = null

    fun open(c: OpenCfg) {
        job?.cancel()
        job = scope.launch { phase = 1; p.playOpen(c); delay(250); phase = 0 }
    }

    fun close(c: CloseCfg) {
        job?.cancel()
        job = scope.launch { phase = 2; p.playClose(c); delay(450); phase = 0 }
    }

    fun both(o: OpenCfg, c: CloseCfg) {
        job?.cancel()
        job = scope.launch {
            phase = 1; p.playOpen(o); delay(600)
            phase = 2; p.playClose(c); delay(450)
            phase = 0
        }
    }
}

@Composable
fun Player.Render(o: OpenCfg, c: CloseCfg, bgBlurDp: Float, cap: Float, modifier: Modifier = Modifier) {
    val pv = p.value
    var sc = 1f
    var al = 1f
    var bl = 0f
    when (phase) {
        1 -> { sc = lerp(o.s0, o.s1, pv); al = lerp(o.alpha, 1f, pv); bl = o.blur * (1f - pv) }
        2 -> { sc = lerp(1f, c.scale, pv); al = lerp(1f, c.alpha, pv); bl = c.blur * pv }
    }
    PreviewScene(sc, al, (bl * 0.3f * cap).coerceAtLeast(0f), bgBlurDp, modifier)
}

private val ICON_COLORS = listOf(
    Color(0xFFFF9F0A), Color(0xFF30D158), Color(0xFFFF453A), Color(0xFFBF5AF2), Color(0xFF64D2FF), Color(0xFFFFD60A)
)

@Composable
fun PreviewScene(
    winScale: Float,
    winAlpha: Float,
    winBlurDp: Float,
    bgBlurDp: Float,
    modifier: Modifier = Modifier,
    height: Dp = 250.dp
) {
    val canBlur = Build.VERSION.SDK_INT >= 31
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF5E5CE6), Color(0xFF0A84FF), Color(0xFF64D2FF))))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .then(if (canBlur && bgBlurDp > 0.5f) Modifier.blur(bgBlurDp.dp) else Modifier)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            repeat(3) { r ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    repeat(4) { c ->
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ICON_COLORS[(r * 4 + c) % ICON_COLORS.size])
                        )
                    }
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.62f)
                .fillMaxHeight(0.78f)
                .graphicsLayer {
                    scaleX = winScale
                    scaleY = winScale
                    this.alpha = winAlpha.coerceIn(0f, 1f)
                }
                .then(if (canBlur && winBlurDp > 0.5f) Modifier.blur(winBlurDp.dp) else Modifier)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFE9EDFB))))
        ) { MockWindowContent() }
    }
}

@Composable
fun MockWindowContent() {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(Color(0xFF0A84FF)))
        Spacer(Modifier.height(4.dp))
        listOf(0.9f, 0.7f, 0.8f, 0.5f).forEach {
            Box(Modifier.fillMaxWidth(it).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0x22000000)))
        }
    }
}
