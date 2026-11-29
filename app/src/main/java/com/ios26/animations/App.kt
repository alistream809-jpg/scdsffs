package com.ios26.animations

import android.app.Application
import com.ios26.animations.data.Repository

class App : Application() {
    val repo: Repository by lazy { Repository(this) }
}
