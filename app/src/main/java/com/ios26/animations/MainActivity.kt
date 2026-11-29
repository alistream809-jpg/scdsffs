package com.ios26.animations

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ios26.animations.data.AppState
import com.ios26.animations.engine.SysStatus
import com.ios26.animations.engine.appTransition
import com.ios26.animations.ui.AnimateScreen
import com.ios26.animations.ui.BlurScreen
import com.ios26.animations.ui.BottomBar
import com.ios26.animations.ui.GestureScreen
import com.ios26.animations.ui.GlassBackground
import com.ios26.animations.ui.HomeScreen
import com.ios26.animations.ui.IosTheme
import com.ios26.animations.ui.LocalLang
import com.ios26.animations.ui.MainViewModel
import com.ios26.animations.ui.ProfilesScreen
import com.ios26.animations.ui.Screen
import com.ios26.animations.ui.SettingsScreen
import com.ios26.animations.ui.SpeedScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Root() }
    }
}

@Composable
private fun Root(vm: MainViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    val s = state
    val dark = when (s?.theme ?: 0) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val activity = LocalContext.current as ComponentActivity
    LaunchedEffect(dark) {
        val clear = android.graphics.Color.TRANSPARENT
        val style = if (dark) SystemBarStyle.dark(clear) else SystemBarStyle.light(clear, clear)
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    IosTheme(dark) {
        GlassBackground {
            if (s != null) {
                CompositionLocalProvider(LocalLang provides s.lang) { Content(vm, s, status) }
            }
        }
    }
}

@Composable
private fun Content(vm: MainViewModel, s: AppState, st: SysStatus) {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    val nav = { sc: Screen -> screen = sc }
    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { appTransition(s.active) },
            modifier = Modifier.fillMaxSize(),
            label = "nav"
        ) { sc ->
            when (sc) {
                Screen.Home -> HomeScreen(vm, s, st, nav)
                Screen.Animate -> AnimateScreen(vm, s)
                Screen.Blur -> BlurScreen(vm, s, st)
                Screen.Speed -> SpeedScreen(vm, s, st)
                Screen.Gesture -> GestureScreen(vm, s)
                Screen.Profiles -> ProfilesScreen(vm, s) { screen = Screen.Home }
                Screen.Settings -> SettingsScreen(vm, s, st) { screen = Screen.Home }
            }
        }
        if (screen != Screen.Profiles && screen != Screen.Settings) {
            BottomBar(screen, nav, Modifier.align(Alignment.BottomCenter))
        }
    }
}
