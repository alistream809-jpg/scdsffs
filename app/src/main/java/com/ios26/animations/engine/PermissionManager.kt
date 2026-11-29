package com.ios26.animations.engine

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.WindowManager
import com.ios26.animations.service.TransitionService

enum class BlurSupport { UNSUPPORTED, DISABLED, ENABLED }

data class SysStatus(
    val accessibility: Boolean,
    val secure: Boolean,
    val blur: BlurSupport,
    val systemScale: Float
)

object PermissionManager {
    const val SECURE = "android.permission.WRITE_SECURE_SETTINGS"
    const val ADB_COMMAND = "adb shell pm grant com.ios26.animations android.permission.WRITE_SECURE_SETTINGS"

    fun status(ctx: Context) = SysStatus(
        accessibility = isAccessibilityEnabled(ctx),
        secure = hasSecureSettings(ctx),
        blur = blurSupport(ctx),
        systemScale = readScale(ctx)
    )

    fun isAccessibilityEnabled(ctx: Context): Boolean {
        val enabled = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        val cn = ComponentName(ctx, TransitionService::class.java)
        return enabled.split(':').any {
            it.equals(cn.flattenToString(), true) || it.equals(cn.flattenToShortString(), true)
        }
    }

    fun hasSecureSettings(ctx: Context): Boolean =
        ctx.checkSelfPermission(SECURE) == PackageManager.PERMISSION_GRANTED

    fun blurSupport(ctx: Context): BlurSupport {
        if (Build.VERSION.SDK_INT < 31) return BlurSupport.UNSUPPORTED
        val wm = ctx.getSystemService(WindowManager::class.java)
        return if (wm != null && wm.isCrossWindowBlurEnabled) BlurSupport.ENABLED else BlurSupport.DISABLED
    }

    fun readScale(ctx: Context): Float =
        Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)

    /** Android scale is a duration multiplier, so a speed of 2x means a scale of 0.5. */
    fun scaleFor(speed: Float): Float = (Math.round((1f / speed).coerceIn(0.1f, 3f) * 100f) / 100f)

    fun writeScale(ctx: Context, scale: Float): Boolean = try {
        val r = ctx.contentResolver
        val a = Settings.Global.putFloat(r, Settings.Global.WINDOW_ANIMATION_SCALE, scale)
        val b = Settings.Global.putFloat(r, Settings.Global.TRANSITION_ANIMATION_SCALE, scale)
        val c = Settings.Global.putFloat(r, Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        a && b && c
    } catch (e: SecurityException) {
        false
    }

    fun openAccessibilitySettings(ctx: Context) {
        ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
