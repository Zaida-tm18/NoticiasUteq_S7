package com.example.noticiasuteq_s7.utils

import android.app.Activity
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.example.noticiasuteq_s7.R

// El fondo ocupa toda la pantalla; solo el contenido respeta las barras del sistema
fun Activity.ajustarBarras() {
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        findViewById<View>(R.id.franjaEstado).updateLayoutParams { height = barras.top }
        findViewById<View>(R.id.contenido).updatePadding(
            left = barras.left, top = barras.top, right = barras.right, bottom = barras.bottom
        )
        insets
    }
}
