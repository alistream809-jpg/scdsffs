package com.ios26.animations.service

import android.accessibilityservice.AccessibilityService
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.PixelFormat
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.animation.DecelerateInterpolator
import com.ios26.animations.App
import com.ios26.animations.data.AppState
import com.ios26.animations.data.K
import com.ios26.animations.data.f
import com.ios26.animations.engine.Perf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Listens ONLY to window-state-changed events (which app came to the foreground) and draws a short
 * window-blur pulse over the transition. It never reads screen content (canRetrieveWindowContent=false).
 * Idle cost: one event per app switch, no timers, no polling.
 */
class TransitionService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile private var state: AppState? = null
    private var lastPkg: String? = null
    private var lastPulse = 0L
    private var overlay: View? = null
    private var animator: ValueAnimator? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        scope.launch { (application as App).repo.state.collect { state = it } }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui" || isKeyboard(pkg)) return
        val previous = lastPkg
        lastPkg = pkg
        if (previous == null || previous == pkg) return

        val s = state ?: return
        val p = s.active
        if (Build.VERSION.SDK_INT < 31 || s.perf == 2) return
        if (p.f(K.B_TRANS) < 0.5f || p.f(K.B_WIN) < 0.5f) return
        val now = SystemClock.uptimeMillis()
        if (now - lastPulse < 350) return
        lastPulse = now
        pulse(s)
    }

    private fun isKeyboard(pkg: String): Boolean {
        val ime = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: return false
        return ime.startsWith("$pkg/")
    }

    private fun pulse(s: AppState) {
        if (Build.VERSION.SDK_INT < 31) return
        val p = s.active
        val wm = getSystemService(WindowManager::class.java) ?: return
        if (!wm.isCrossWindowBlurEnabled) return
        clear()

        val maxPx = 80f * resources.displayMetrics.density * (p.f(K.B_INT) / 100f) * Perf.blurCap(s)
        if (maxPx < 1f) return
        val from = p.f(K.B_START) / 100f
        val to = p.f(K.B_END) / 100f
        val durMs = (p.f(K.B_FADE) / (p.f(K.B_SPEED) * p.f(K.S_BLUR))).toLong().coerceIn(80L, 3000L)

        val view = View(this)
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_BLUR_BEHIND,
            PixelFormat.TRANSLUCENT
        )
        lp.blurBehindRadius = (maxPx * from).toInt()
        try {
            wm.addView(view, lp)
        } catch (e: Exception) {
            return
        }
        overlay = view
        animator = ValueAnimator.ofFloat(from, to).apply {
            duration = durMs
            interpolator = DecelerateInterpolator()
            addUpdateListener { a ->
                lp.blurBehindRadius = (maxPx * (a.animatedValue as Float)).toInt()
                try {
                    wm.updateViewLayout(view, lp)
                } catch (e: Exception) {
                    // view already removed
                }
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) = clear()
            })
            start()
        }
    }

    private fun clear() {
        animator?.let {
            it.removeAllListeners()
            it.cancel()
        }
        animator = null
        overlay?.let {
            try {
                getSystemService(WindowManager::class.java)?.removeView(it)
            } catch (e: Exception) {
                // already gone
            }
        }
        overlay = null
    }

    override fun onInterrupt() = clear()

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        clear()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        clear()
        scope.cancel()
        super.onDestroy()
    }
}
