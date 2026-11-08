package com.jon.pinchazos.ui.informes

import com.jon.pinchazos.dominio.Formatos
import com.jon.pinchazos.dominio.Informes
import com.jon.pinchazos.textos.T
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.jon.pinchazos.dominio.Periodo

/**
 * El resumen de lo que se ve en Informes, en texto plano, para mandárselo al médico por donde sea
 * (mensaje, correo…). Lleva lo mismo que la pantalla y nada más: no incluye la glucosa porque la app no la guarda.
 */
object ResumenCompartir {
    fun texto(e: InformesUiState): String = buildString {
        val formato = DateTimeFormatter.ofPattern(T.patronDiaMes, T.locale)
        fun fecha(d: LocalDate) = formato.format(d)

        // "Todo" va desde el primer registro; con 7 o 30 días, desde el primero que haya dentro del periodo.
        val inicioPeriodo = Informes.primerDia(e.periodo, e.hoy)
        val primero = e.primerRegistro ?: e.hoy
        val desde = if (inicioPeriodo == null) primero else maxOf(inicioPeriodo, primero)

        appendLine(T.resumenTitulo(e.periodo.etiqueta, fecha(desde), fecha(e.hoy)))
        e.filtro?.let { appendLine(T.resumenInsulina(it)) }

        val rapida = e.resumenRapida
        val basal = e.resumenBasal
        if (rapida != null && basal != null) {
            appendLine(T.resumenTotal(Formatos.unidades(e.resumen.mediaDiaria), Formatos.unidades(rapida.mediaDiaria), Formatos.unidades(basal.mediaDiaria)))
        } else {
            appendLine(T.resumenMedia(Formatos.unidades(e.resumen.mediaDiaria)))
        }
        if (e.periodo != Periodo.HOY) appendLine(if (e.primerRegistro == e.hoy) T.mediaSoloHoy else T.mediaSinHoy)
        appendLine(T.resumenPinchazos(e.resumen.pinchazos))

        e.basal?.takeIf { it.considerados > 0 }?.let { appendLine(T.resumenBasal(it.puestas, it.considerados)) }

        val conDatos = e.franjas.filter { it.pinchazos > 0 }
        if (conDatos.isNotEmpty()) {
            appendLine()
            appendLine(T.resumenPorMomento)
            conDatos.forEach { appendLine(T.resumenFranja(it.franja.nombre, Formatos.unidades(it.media), T.veces(it.pinchazos))) }
        }

        appendLine()
        append(T.resumenPie)
    }
}
