package com.jon.pinchazos.textos

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList

/**
 * El idioma elegido en Ajustes. Se lee al arrancar, antes de pintar nada, así que va en
 * SharedPreferences (lectura inmediata) y no en DataStore.
 */
object IdiomaGuardado {
    private const val ARCHIVO = "idioma"
    private const val CLAVE = "codigo"

    /** null = el del móvil. */
    fun codigo(contexto: Context): String? =
        contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).getString(CLAVE, null)

    fun guardar(contexto: Context, codigo: String?) {
        contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit().apply {
            if (codigo == null) remove(CLAVE) else putString(CLAVE, codigo)
        }.commit()
        aplicar(contexto)
    }

    /** Pone en uso el idioma guardado (o el del móvil) y lo devuelve. */
    fun aplicar(contexto: Context): Textos {
        val delMovil = Resources.getSystem().configuration.locales[0]
        return Idiomas.elegir(codigo(contexto), delMovil).also { Idiomas.actual = it }
    }

    /** El contexto con el idioma en uso, para que los selectores de fecha y hora de Android digan lo mismo. */
    fun envolver(base: Context): Context {
        val textos = aplicar(base)
        val config = Configuration(base.resources.configuration).apply { setLocales(LocaleList(textos.locale)) }
        return base.createConfigurationContext(config)
    }
}
