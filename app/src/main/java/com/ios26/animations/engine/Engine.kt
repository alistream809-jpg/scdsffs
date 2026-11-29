package com.ios26.animations.engine

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import com.ios26.animations.data.AppState
import com.ios26.animations.data.Defaults
import com.ios26.animations.data.K
import com.ios26.animations.data.Profile
import com.ios26.animations.data.f
import kotlinx.coroutines.delay

data class OpenCfg(
    val dur: Float, val speed: Float, val s0: Float, val s1: Float, val alpha: Float, val blur: Float,
    val stiff: Float, val damp: Float, val spring: Boolean, val ease: Int, val delayMs: Long
) {
    fun spec(): FiniteAnimationSpec<Float> = Engine.spec(dur, speed, spring, stiff, damp, ease)
}

data class CloseCfg(
    val dur: Float, val speed: Float, val scale: Float, val blur: Float, val alpha: Float,
    val ease: Int, val stiff: Float, val damp: Float, val spring: Boolean
) {
    fun spec(): FiniteAnimationSpec<Float> = Engine.spec(dur, speed, spring, stiff, damp, ease)
}

val Profile.openStyle: Int get() = f(K.O_STYLE).toInt().coerceIn(0, Defaults.OPEN_STYLES.lastIndex)
val Profile.closeStyle: Int get() = f(K.C_STYLE).toInt().coerceIn(0, Defaults.CLOSE_STYLES.lastIndex)

fun Profile.openCfg(style: Int = openStyle): OpenCfg {
    fun g(n: String) = f(K.o(style, n))
    return OpenCfg(
        g("dur"), g("speed") * f(K.S_OPEN), g("s0"), g("s1"), g("alpha"), g("blur"),
        g("stiff"), g("damp"), g("spring") > 0.5f, g("ease").toInt(), g("delay").toLong()
    )
}

fun Profile.closeCfg(style: Int = closeStyle): CloseCfg {
    fun g(n: String) = f(K.c(style, n))
    return CloseCfg(
        g("dur"), g("speed") * f(K.S_CLOSE), g("scale"), g("blur"), g("alpha"),
        g("ease").toInt(), g("stiff"), g("damp"), g("spring") > 0.5f
    )
}

object Engine {
    val EASINGS = listOf("iOS Curve", "Decelerate", "Ease In-Out", "Standard", "Linear")

    fun easing(i: Int): Easing = when (i) {
        0 -> CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
        1 -> LinearOutSlowInEasing
        2 -> CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
        3 -> FastOutSlowInEasing
        else -> LinearEasing
    }

    /** Spring time scales with sqrt(stiffness), so speed multiplies stiffness by speed squared. */
    fun spec(durMs: Float, speed: Float, spring: Boolean, stiff: Float, damp: Float, ease: Int): FiniteAnimationSpec<Float> =
        if (spring) {
            spring<Float>(dampingRatio = damp.coerceIn(0.1f, 1.5f), stiffness = (stiff * speed * speed).coerceAtLeast(20f))
        } else {
            tween<Float>((durMs / speed).toInt().coerceAtLeast(1), easing = easing(ease))
        }
}

/** Screen transition used inside this app, built from the active profile's opening and closing styles. */
fun appTransition(p: Profile): ContentTransform {
    val o = p.openCfg()
    val c = p.closeCfg()
    val inMs = (o.dur / o.speed * 0.8f).toInt().coerceIn(60, 1200)
    val outMs = (c.dur / c.speed * 0.8f).toInt().coerceIn(60, 1200)
    val enter: EnterTransition = fadeIn(tween<Float>(inMs), o.alpha.coerceIn(0f, 1f)) + scaleIn(o.spec(), o.s0)
    val exit: ExitTransition = fadeOut(tween<Float>(outMs), c.alpha.coerceIn(0f, 1f)) + scaleOut(c.spec(), c.scale)
    return enter togetherWith exit
}

suspend fun Animatable<Float, AnimationVector1D>.playOpen(c: OpenCfg) {
    snapTo(0f)
    if (c.delayMs > 0) delay(c.delayMs)
    animateTo(1f, c.spec())
}

suspend fun Animatable<Float, AnimationVector1D>.playClose(c: CloseCfg) {
    snapTo(0f)
    animateTo(1f, c.spec())
}

object Perf {
    /** Upper bound (0..1) applied to every blur radius, derived from performance mode and animation quality. */
    fun blurCap(s: AppState): Float {
        val perf = floatArrayOf(1f, 0.7f, 0f)[s.perf.coerceIn(0, 2)]
        val quality = floatArrayOf(0.4f, 0.7f, 1f)[s.quality.coerceIn(0, 2)]
        return perf * quality
    }
}
