package com.example.androidwidget

import android.content.Context

object WallpaperProfileManager {
    private const val PREFS = "wp_prefs"
    private const val KEY_PROFILES = "profiles"

    fun saveProfile(context: Context, name: String, data: Map<String, String>) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val all = prefs.getStringSet(KEY_PROFILES, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        all.add(name)
        prefs.edit().putStringSet(KEY_PROFILES, all).apply()
        prefs.edit().putString("profile_" + name, data.entries.joinToString(";") { "${it.key}=${it.value}" }).apply()

        // Also store a lightweight fingerprint of current wallpaper so we can auto-apply profiles
        try {
            val hash = getCurrentWallpaperHash(context)
            if (hash != null) {
                prefs.edit().putString("wallpaper_" + hash, name).apply()
            }
        } catch (_: Exception) {
            // ignore hashing errors on low-spec devices
        }
    }

    fun assignProfileToWidget(context: Context, widgetId: Int, profileName: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString("widget_$widgetId", profileName).apply()
    }

    fun getProfileForWidget(context: Context, widgetId: Int): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString("widget_$widgetId", null)
    }

    fun getAllProfiles(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_PROFILES, emptySet()) ?: emptySet()
    }

    fun findProfileByWallpaperHash(context: Context, hash: String): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString("wallpaper_" + hash, null)
    }

    private fun getCurrentWallpaperHash(context: Context): String? {
        try {
            val wm = android.app.WallpaperManager.getInstance(context)
            val drawable = wm.drawable
            val bitmap = if (drawable is android.graphics.drawable.BitmapDrawable) {
                drawable.bitmap
            } else {
                val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: 1
                val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: 1
                val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bmp
            }

            val buffer = java.nio.ByteBuffer.allocate(bitmap.byteCount)
            bitmap.copyPixelsToBuffer(buffer)
            val bytes = buffer.array()
            val md = java.security.MessageDigest.getInstance("MD5")
            val digest = md.digest(bytes)
            return digest.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            return null
        }
    }
}
