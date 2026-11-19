package com.jon.pinchazos.data

import com.jon.pinchazos.textos.T
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.Instant

/**
 * La copia de seguridad completa: las insulinas (con su tipo, su paso y su dosis máxima) y todos los
 * pinchazos, en un archivo JSON (son dos tablas relacionadas entre sí). Al leer se valida todo antes de
 * tocar la base de datos: un dato imposible (una dosis de 9999 u) estropearía los informes después.
 */
object CopiaSeguridad {
    const val VERSION = 1
    const val TIPO = "application/json"

    /**
     * Al restaurar se deja elegir cualquier archivo: según por dónde haya llegado (WhatsApp, correo, Drive…) el
     * .json puede venir marcado con casi cualquier tipo y el selector lo dejaría gris. Lo que no sea una copia
     * válida lo rechaza [leer] con su mensaje.
     */
    val TIPOS_IMPORTABLES = arrayOf("*/*")

    private const val APP = "pinchazos"

    /** Más que esto en un pinchazo es un error del archivo. */
    private const val MAX_DOSIS = 100.0

    /** Margen de fechas razonable (de 1970 al año 4000): evita fechas que desborden al calcular. */
    private val INSTANTES_VALIDOS = 0L..64_060_588_800_000L

    data class Contenido(val insulinas: List<Insulina>, val pinchazos: List<Pinchazo>)

    fun escribir(contenido: Contenido, creada: Instant): String = JSONObject()
        .put("app", APP)
        .put("version", VERSION)
        .put("creada", creada.toString())
        .put(
            "insulinas",
            lista(contenido.insulinas) {
                JSONObject()
                    .put("nombre", it.nombre)
                    .put("tipo", it.tipo.name)
                    .put("paso", it.paso)
                    .put("maximo", it.maximo)
                    .put("archivada", it.archivada)
            },
        )
        .put(
            "pinchazos",
            lista(contenido.pinchazos.sortedBy { it.timestamp }) {
                JSONObject()
                    .put("timestamp", it.timestamp)
                    .put("insulina", it.insulina)
                    .put("dosis", it.dosis)
            },
        )
        .toString(2)

    /** @throws IllegalArgumentException con un mensaje para el usuario si el archivo no vale. */
    fun leer(texto: String): Contenido {
        val raiz = try {
            JSONObject(texto.removePrefix("﻿"))
        } catch (_: JSONException) {
            throw IllegalArgumentException(T.noEsCopiaPinchazos)
        }
        require(raiz.optString("app") == APP) { T.noEsCopiaPinchazos }
        val version = raiz.optInt("version", 0)
        require(version <= VERSION) { T.copiaMasNueva }
        require(version >= 1) { T.noEsCopiaPinchazos }

        return try {
            val insulinas = objetos(raiz.getJSONArray("insulinas")).map(::insulina)
            val pinchazos = objetos(raiz.getJSONArray("pinchazos")).map(::pinchazo)
            Contenido(insulinas, pinchazos)
        } catch (_: JSONException) {
            throw IllegalArgumentException(T.copiaDanada)
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException(T.copiaDanada)
        }
    }

    private fun insulina(o: JSONObject): Insulina {
        val nombre = o.getString("nombre").trim()
        require(nombre.isNotEmpty() && nombre.length <= 100)
        val paso = o.getDouble("paso")
        require(paso in Insulina.PASOS)
        val maximo = o.getDouble("maximo")
        require(maximo.isFinite() && maximo > 0 && maximo <= MAX_DOSIS * 10)
        val tipo = runCatching { TipoInsulina.valueOf(o.getString("tipo")) }.getOrDefault(TipoInsulina.deNombre(nombre))
        return Insulina(nombre = nombre, paso = paso, maximo = maximo, archivada = o.optBoolean("archivada", false), tipo = tipo)
    }

    private fun pinchazo(o: JSONObject): Pinchazo {
        val nombre = o.getString("insulina").trim()
        require(nombre.isNotEmpty() && nombre.length <= 100)
        val dosis = o.getDouble("dosis")
        require(dosis.isFinite() && dosis in 0.0..MAX_DOSIS)
        val timestamp = o.getLong("timestamp")
        require(timestamp in INSTANTES_VALIDOS)
        return Pinchazo(timestamp = timestamp, dosis = dosis, insulina = nombre)
    }

    private fun <A> lista(elementos: List<A>, aJson: (A) -> JSONObject): JSONArray =
        JSONArray().also { array -> elementos.forEach { array.put(aJson(it)) } }

    private fun objetos(array: JSONArray): List<JSONObject> = (0 until array.length()).map { array.getJSONObject(it) }
}
