package com.example.androidwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText

class WidgetConfigureActivity : Activity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Set result to canceled in case user backs out
        setResult(RESULT_CANCELED)

        val intent = intent
        val extras = intent.extras
        if (extras != null) {
            appWidgetId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        }

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val saveBtn = findViewById<Button>(R.id.save_button)
        val nameInput = findViewById<EditText>(R.id.name_input)
        val previewBtn = findViewById<Button?>(R.id.preview_button)

        previewBtn?.setOnClickListener {
            val profileName = nameInput.text.toString().ifEmpty { "default" }
            val pi = Intent(this, PreviewActivity::class.java)
            pi.putExtra("profileName", profileName)
            startActivity(pi)
        }

        saveBtn.setOnClickListener {
            val profileName = nameInput.text.toString().ifEmpty { "default" }
            WallpaperProfileManager.saveProfile(this, profileName, mapOf("label" to profileName))
            WallpaperProfileManager.assignProfileToWidget(this, appWidgetId, profileName)

            // Update widget
            val appWidgetManager = AppWidgetManager.getInstance(this)
            WidgetProvider.updateAppWidget(this, appWidgetManager, appWidgetId)

            val result = Intent()
            result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(RESULT_OK, result)
            finish()
        }
    }
}
