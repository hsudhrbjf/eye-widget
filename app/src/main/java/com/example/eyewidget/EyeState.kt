package com.example.eyewidget

object EyeState {
    @Volatile var lastTapX: Int = -1
    @Volatile var lastTapY: Int = -1
    @Volatile var screenW: Int = 1080
    @Volatile var screenH: Int = 1920
}
