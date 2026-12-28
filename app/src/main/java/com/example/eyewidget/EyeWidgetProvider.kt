package com.example.eyewidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle

class EyeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        EyeUpdateService.start(context)
        EyeUpdateService.notifyUpdate(context)
    }

    override fun onEnabled(context: Context) {
        EyeUpdateService.start(context)
    }

    override fun onDisabled(context: Context) {
        EyeUpdateService.stop(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle
    ) {
        EyeUpdateService.notifyUpdate(context)
    }
}
