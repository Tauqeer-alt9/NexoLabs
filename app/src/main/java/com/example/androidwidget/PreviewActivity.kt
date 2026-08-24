package com.example.androidwidget

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.LayoutInflater
import android.widget.FrameLayout

class PreviewActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.preview_activity)

        val profile = intent.getStringExtra("profileName") ?: "default"

        val container = findViewById<FrameLayout>(R.id.preview_container)
        val view = LayoutInflater.from(this).inflate(R.layout.widget_layout, container, false)
        val tv = view.findViewById<android.widget.TextView>(R.id.widget_text)
        tv.text = profile

        container.removeAllViews()
        container.addView(view)
    }
}
