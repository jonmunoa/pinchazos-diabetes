package com.jon.pinchazos

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jon.pinchazos.ui.PinchazosRaiz
import com.jon.pinchazos.ui.theme.PinchazosTheme
import com.jon.pinchazos.textos.IdiomaGuardado

class MainActivity : ComponentActivity() {
    // El idioma elegido en Ajustes (o el del móvil), también para los selectores de fecha y hora de Android.
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(IdiomaGuardado.envolver(base))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app va siempre en claro: iconos oscuros en las barras del sistema aunque el móvil esté en oscuro.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            PinchazosTheme {
                PinchazosRaiz()
            }
        }
    }
}
