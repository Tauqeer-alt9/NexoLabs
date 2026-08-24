package com.example.androidwidget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent

class WallpaperChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_WALLPAPER_CHANGED) {
            // compute current wallpaper hash and try to find a matching profile
            val hash = try {
                // reuse internal method
                val method = WallpaperProfileManager::class.java.getDeclaredMethod("getCurrentWallpaperHash", Context::class.java)
                method.isAccessible = true
                method.invoke(null, context) as? String
            } catch (e: Exception) {
                null
            }

            if (hash != null) {
                val profile = WallpaperProfileManager.findProfileByWallpaperHash(context, hash)
                if (profile != null) {
                    // assign found profile to all widgets
                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    val thisWidget = ComponentName(context, WidgetProvider::class.java)
                    val ids = appWidgetManager.getAppWidgetIds(thisWidget)
                    for (id in ids) {
                        WallpaperProfileManager.assignProfileToWidget(context, id, profile)
                        WidgetProvider.updateAppWidget(context, appWidgetManager, id)
                    }
                }
            }
        }
    }
}
