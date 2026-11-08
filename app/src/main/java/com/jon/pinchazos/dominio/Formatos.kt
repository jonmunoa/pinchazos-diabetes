package com.jon.pinchazos.dominio

import com.jon.pinchazos.textos.T
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Textos con el formato del idioma en uso: coma o punto decimal, "hace 2 h 15 min", "Lunes, 26 de octubre"… */
object Formatos {
    /** Para lo que no cambia con el idioma: el CSV siempre lleva coma decimal. */
    val ES: Locale = Locale.forLanguageTag("es-ES")

    private fun formato(patron: String): DateTimeFormatter = DateTimeFormatter.ofPattern(patron, T.locale)

    /** 4.5 → "4,5" (o "4.5" en inglés); 4.0 → "4" */
    fun numero(valor: Double): String = DecimalFormat("0.#", DecimalFormatSymbols(T.locale)).format(valor)

    /** Como [numero], pero siempre con coma: lo que se escribe en el CSV, que se lee igual en cualquier idioma. */
    fun numeroCsv(valor: Double): String = DecimalFormat("0.#", DecimalFormatSymbols(ES)).format(valor)

    fun unidades(valor: Double): String = "${numero(valor)} ${T.unidadAbreviada}"

    fun pinchazos(n: Int): String = T.pinchazos(n)

    fun hora(timestamp: Long, zona: ZoneId): String =
        formato("HH:mm").format(Instant.ofEpochMilli(timestamp).atZone(zona))

    fun fecha(timestamp: Long, zona: ZoneId): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(zona).toLocalDate()

    /** "hace 2 h 15 min", "hace 5 min", "hace 1 d 3 h" */
    fun transcurrido(desde: Long, ahora: Long): String {
        val minutos = ((ahora - desde) / 60_000).coerceAtLeast(0)
        if (minutos < 1) return T.haceMenosDeUnMinuto
        val dias = minutos / (24 * 60)
        val horas = (minutos % (24 * 60)) / 60
        val mins = minutos % 60
        return when {
            dias > 0 -> T.haceDiasHoras(dias, horas)
            horas > 0 -> T.haceHorasMinutos(horas, mins)
            else -> T.haceMinutos(mins)
        }
    }

    /** "a las 14:10" (hoy), "ayer a las 22:10", "el 26/10 a las 09:05" */
    fun cuando(timestamp: Long, hoy: LocalDate, zona: ZoneId): String {
        val dia = fecha(timestamp, zona)
        val hora = hora(timestamp, zona)
        return when (dia) {
            hoy -> T.aLas(hora)
            hoy.minusDays(1) -> T.ayerALas(hora)
            else -> T.elDiaALas(formato(T.patronDiaMes).format(dia), hora)
        }
    }

    /** "Hoy", "Ayer", "Lunes, 26 de octubre" (con año si no es el actual). */
    fun etiquetaDia(dia: LocalDate, hoy: LocalDate): String = when (dia) {
        hoy -> T.hoy
        hoy.minusDays(1) -> T.ayer
        else -> formato(if (dia.year == hoy.year) T.patronDiaLargo else T.patronDiaLargoConAno).format(dia).capitalizada()
    }

    /** "Hoy", "Ayer", "Lun 26" */
    fun etiquetaCorta(dia: LocalDate, hoy: LocalDate): String = when (dia) {
        hoy -> T.hoy
        hoy.minusDays(1) -> T.ayer
        else -> formato(T.patronDiaCorto).format(dia).replace(".", "").capitalizada()
    }

    private fun String.capitalizada() = replaceFirstChar { it.titlecase(T.locale) }
}
