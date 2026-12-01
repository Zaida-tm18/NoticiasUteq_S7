package com.example.noticiasuteq_s7

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_main)
        // El fondo ocupa toda la pantalla; solo se ajustan la franja superior y el pie
        val franja = findViewById<View>(R.id.franjaEstado)
        val pie = findViewById<View>(R.id.pie)
        val margenPie = pie.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            franja.updateLayoutParams { height = systemBars.top }
            pie.updatePadding(bottom = margenPie + systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btnNoticias).setOnClickListener {
            startActivity(Intent(this, ActNoticias::class.java))
        }
        findViewById<View>(R.id.btnVideos).setOnClickListener {
            startActivity(Intent(this, ActVideos::class.java))
        }
        findViewById<View>(R.id.btnRevistas).setOnClickListener {
            startActivity(Intent(this, ActRevistas::class.java))
        }
    }
}