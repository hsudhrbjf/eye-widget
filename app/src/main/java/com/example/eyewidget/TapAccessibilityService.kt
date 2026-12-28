package com.example.eyewidget

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Rect
import android.view.MotionEvent
import android.view.accessibility.AccessibilityEvent

class TapAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = serviceInfo ?: AccessibilityServiceInfo()
        info.eventTypes = AccessibilityEvent.TYPE_VIEW_CLICKED
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
        info.flags = AccessibilityServiceInfo.FLAG_DEFAULT or
                AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE
        info.notificationTimeout = 0
        serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_CLICKED) {
            val rect = Rect()
            event.source?.getBoundsInScreen(rect)
            if (!rect.isEmpty) {
                EyeState.lastTapX = rect.centerX()
                EyeState.lastTapY = rect.centerY()
            }
        }
    }

    override fun onMotionEvent(event: MotionEvent?) {
        if (event == null) return
        if (event.action == MotionEvent.ACTION_UP) {
            EyeState.lastTapX = event.rawX.toInt()
            EyeState.lastTapY = event.rawY.toInt()
        }
    }

    override fun onInterrupt() {}
}
