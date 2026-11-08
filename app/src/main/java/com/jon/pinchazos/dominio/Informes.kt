package com.jon.pinchazos.dominio

import com.jon.pinchazos.data.Pinchazo
import com.jon.pinchazos.data.TipoInsulina
import com.jon.pinchazos.textos.T
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

enum class Periodo(val dias: Int?) {
    HOY(1),
    SIETE_DIAS(7),
    TREINTA_DIAS(30),
    TODO(null);

    val etiqueta: String
        get() = when (this) {
            HOY -> T.hoy
            SIETE_DIAS -> T.periodo7
            TREINTA_DIAS -> T.periodo30
            TODO -> T.periodoTodo
        }
}

/** Franjas del día; [hasta] es exclusivo. */
enum class Franja(val desde: Int, val hasta: Int) {
    MADRUGADA(0, 6),
    MANANA(6, 12),
    MEDIODIA(12, 16),
    TARDE(16, 20),
    NOCHE(20, 24);

    val nombre: String
        get() = when (this) {
            MADRUGADA -> T.franjaMadrugada
            MANANA -> T.franjaManana
            MEDIODIA -> T.franjaMediodia
            TARDE -> T.franjaTarde
            NOCHE -> T.franjaNoche
        }

    val rango: String get() = T.franjaRango(desde, hasta)

    companion object {
        fun de(hora: Int): Franja = entries.first { hora >= it.desde && hora < it.hasta }
    }
}

data class Resumen(val pinchazos: Int, val unidades: Double, val mediaDiaria: Double)

data class ResumenFranja(val franja: Franja, val pinchazos: Int, val unidades: Double) {
    /** Lo que se pone de media en cada pinchazo de esta franja (0 si no hay ninguno). */
    val media: Double get() = if (pinchazos == 0) 0.0 else unidades / pinchazos
}

/** Cómo va un día de la basal. */
enum class EstadoBasal {
    PUESTA,
    FALTO,

    /** Antes de la primera basal que se apuntó: no se sabe, así que no cuenta como olvido. */
    SIN_DATOS,

    /** Hoy, y aún no se ha apuntado: todavía no es un olvido. */
    PENDIENTE,
}

data class DiaBasal(val fecha: LocalDate, val estado: EstadoBasal, val unidades: Double)

/**
 * La basal de los últimos días: [dias] del más antiguo al de hoy, cuántos se puso ([puestas]) de los que
 * cuentan ([considerados]) y la última de hoy, si ya está. Los días sin datos y el de hoy si aún no se ha
 * puesto no cuentan como olvidos.
 */
data class ResumenBasal(val dias: List<DiaBasal>, val puestas: Int, val considerados: Int, val ultimaHoy: Pinchazo?) {
    val olvidos: List<LocalDate> get() = dias.filter { it.estado == EstadoBasal.FALTO }.map { it.fecha }
}

/** Lo que se pone en un día, separado por tipo de insulina. */
data class TotalDia(val fecha: LocalDate, val rapida: Double, val basal: Double) {
    val total: Double get() = rapida + basal
}

data class DiaPinchazos(val fecha: LocalDate, val pinchazos: List<Pinchazo>) {
    val unidades: Double get() = pinchazos.sumOf { it.dosis }
}

object Informes {
    const val MAX_DIAS_GRAFICO = 14

    /** Los días de basal que se enseñan. */
    const val DIAS_BASAL = 14

    /** Como mucho, los días del gráfico de totales por día. */
    const val MAX_DIAS_TOTALES = 30

    fun primerDia(periodo: Periodo, hoy: LocalDate): LocalDate? =
        periodo.dias?.let { hoy.minusDays(it - 1L) }

    fun filtrar(pinchazos: List<Pinchazo>, periodo: Periodo, hoy: LocalDate, zona: ZoneId): List<Pinchazo> {
        val desde = primerDia(periodo, hoy) ?: return pinchazos
        val desdeMs = desde.atStartOfDay(zona).toInstant().toEpochMilli()
        return pinchazos.filter { it.timestamp >= desdeMs }
    }

    /**
     * Totales del periodo. La media diaria divide entre los días del periodo, pero sin contar
     * días anteriores al primer registro (si se empezó a usar la app hace 3 días, "7 días"
     * divide entre 3).
     */
    fun resumen(todos: List<Pinchazo>, periodo: Periodo, hoy: LocalDate, zona: ZoneId): Resumen =
        resumenDe(todos, todos, periodo, hoy, zona)

    /**
     * Unidades al día entre [desde] y [hasta] (ambos incluidos) de [subconjunto], sin contar los días
     * anteriores al primer registro de [todos] (que es lo que da los días de uso). null si ese tramo
     * es anterior a todo registro.
     */
    fun mediaDiariaEn(todos: List<Pinchazo>, subconjunto: List<Pinchazo>, desde: LocalDate, hasta: LocalDate, zona: ZoneId): Double? =
        mediaYDias(todos, subconjunto, desde, hasta, zona)?.first

    private fun mediaYDias(
        todos: List<Pinchazo>,
        subconjunto: List<Pinchazo>,
        desde: LocalDate,
        hasta: LocalDate,
        zona: ZoneId,
    ): Pair<Double, Long>? {
        if (todos.isEmpty()) return null
        val inicio = maxOf(desde, Formatos.fecha(todos.minOf { it.timestamp }, zona))
        if (inicio.isAfter(hasta)) return null
        val dias = ChronoUnit.DAYS.between(inicio, hasta) + 1
        val unidades = subconjunto
            .filter { Formatos.fecha(it.timestamp, zona).let { dia -> !dia.isBefore(inicio) && !dia.isAfter(hasta) } }
            .sumOf { it.dosis }
        return unidades / dias to dias
    }

    /**
     * Como [resumen], pero de un [subconjunto] (por ejemplo, solo las rápidas) dividiendo entre los mismos
     * días que el total de [todos]: así la media de las rápidas y la de las basales suman la media total.
     *
     * Los pinchazos y las unidades son los del periodo, hoy incluido. La media diaria **no cuenta hoy**: el
     * día aún no ha terminado y, por ejemplo, la basal de la noche todavía no está puesta, así que contarlo
     * bajaría la media (una basal de 20 u cada día saldría como 17 u). Se calcula con los últimos días
     * completos: 7 o 30 desde ayer hacia atrás, o todos los que hay desde el primer registro. "Hoy" es lo de hoy.
     */
    fun resumenDe(todos: List<Pinchazo>, subconjunto: List<Pinchazo>, periodo: Periodo, hoy: LocalDate, zona: ZoneId): Resumen {
        val delPeriodo = filtrar(subconjunto, periodo, hoy, zona)
        if (delPeriodo.isEmpty()) return Resumen(0, 0.0, 0.0)
        val unidades = delPeriodo.sumOf { it.dosis }
        return Resumen(delPeriodo.size, unidades, mediaDeDiasCompletos(todos, subconjunto, periodo, hoy, zona) ?: unidades)
    }

    /**
     * La media diaria de los últimos días completos del periodo; null si todavía no hay ninguno (todo lo
     * que se ha apuntado es de hoy) o si el periodo es "Hoy".
     */
    private fun mediaDeDiasCompletos(todos: List<Pinchazo>, subconjunto: List<Pinchazo>, periodo: Periodo, hoy: LocalDate, zona: ZoneId): Double? {
        if (periodo == Periodo.HOY || todos.isEmpty()) return null
        val desde = periodo.dias?.let { hoy.minusDays(it.toLong()) } ?: Formatos.fecha(todos.minOf { it.timestamp }, zona)
        return mediaDiariaEn(todos, subconjunto, desde, hoy.minusDays(1), zona)
    }

    /**
     * Cuánto sube o baja (0,12 = un 12 % más) la media diaria respecto al periodo anterior del mismo
     * tamaño, los dos de días completos (sin hoy). Solo con 7 o 30 días y si del periodo anterior hay al
     * menos [MIN_DIAS_COMPARAR] días de uso.
     */
    fun comparacion(todos: List<Pinchazo>, periodo: Periodo, hoy: LocalDate, zona: ZoneId): Double? {
        val n = periodo.dias?.takeIf { it >= 7 } ?: return null
        val actual = mediaDiariaEn(todos, todos, hoy.minusDays(n.toLong()), hoy.minusDays(1), zona) ?: return null
        val (anterior, diasAnterior) = mediaYDias(todos, todos, hoy.minusDays(2L * n), hoy.minusDays(n + 1L), zona) ?: return null
        if (diasAnterior < MIN_DIAS_COMPARAR || anterior <= 0) return null
        return (actual - anterior) / anterior
    }

    const val MIN_DIAS_COMPARAR = 3

    /** La basal de los últimos [dias] días; null si nunca se ha apuntado ninguna. */
    fun basal(basales: List<Pinchazo>, hoy: LocalDate, zona: ZoneId, dias: Int = DIAS_BASAL): ResumenBasal? {
        if (basales.isEmpty()) return null
        val primero = Formatos.fecha(basales.minOf { it.timestamp }, zona)
        val porDia = basales.groupBy { Formatos.fecha(it.timestamp, zona) }
        val lista = (dias - 1 downTo 0).map { atras ->
            val dia = hoy.minusDays(atras.toLong())
            val delDia = porDia[dia].orEmpty()
            val estado = when {
                dia.isBefore(primero) -> EstadoBasal.SIN_DATOS
                delDia.isNotEmpty() -> EstadoBasal.PUESTA
                dia == hoy -> EstadoBasal.PENDIENTE
                else -> EstadoBasal.FALTO
            }
            DiaBasal(dia, estado, delDia.sumOf { it.dosis })
        }
        return ResumenBasal(
            dias = lista,
            puestas = lista.count { it.estado == EstadoBasal.PUESTA },
            considerados = lista.count { it.estado == EstadoBasal.PUESTA || it.estado == EstadoBasal.FALTO },
            ultimaHoy = porDia[hoy]?.maxByOrNull { it.timestamp },
        )
    }

    /**
     * Lo que se pone cada día, separado en rápida y basal, del más antiguo al más reciente: desde el
     * inicio del periodo o el primer registro hasta hoy (los días vacíos también salen), como mucho
     * [MAX_DIAS_TOTALES].
     */
    fun totalesPorDia(
        todos: List<Pinchazo>,
        tipoDe: (Pinchazo) -> TipoInsulina,
        periodo: Periodo,
        hoy: LocalDate,
        zona: ZoneId,
    ): List<TotalDia> {
        val (inicio, fin) = rangoDeDias(todos, periodo, hoy, zona) ?: return emptyList()
        val porDia = filtrar(todos, periodo, hoy, zona).groupBy { Formatos.fecha(it.timestamp, zona) }
        return generateSequence(fin) { it.minusDays(1) }
            .takeWhile { !it.isBefore(inicio) }
            .take(MAX_DIAS_TOTALES)
            .map { dia ->
                val delDia = porDia[dia].orEmpty()
                TotalDia(
                    fecha = dia,
                    rapida = delDia.filter { tipoDe(it) == TipoInsulina.RAPIDA }.sumOf { it.dosis },
                    basal = delDia.filter { tipoDe(it) == TipoInsulina.BASAL }.sumOf { it.dosis },
                )
            }
            .toList()
            .reversed()
    }

    /** Las cinco franjas, en orden, con sus totales (también las vacías). */
    fun porFranja(pinchazos: List<Pinchazo>, zona: ZoneId): List<ResumenFranja> {
        val agrupados = pinchazos.groupBy { Franja.de(hora(it, zona)) }
        return Franja.entries.map { franja ->
            val lista = agrupados[franja].orEmpty()
            ResumenFranja(franja, lista.size, lista.sumOf { it.dosis })
        }
    }

    /** Días con pinchazos, del más reciente al más antiguo; dentro de cada día, también descendente. */
    fun agruparPorDia(pinchazos: List<Pinchazo>, zona: ZoneId): List<DiaPinchazos> =
        pinchazos
            .groupBy { Formatos.fecha(it.timestamp, zona) }
            .map { (fecha, lista) -> DiaPinchazos(fecha, lista.sortedByDescending { it.timestamp }) }
            .sortedByDescending { it.fecha }

    /**
     * Filas del gráfico "Cuándo y cuánto": un día por fila (incluidos los días sin pinchazos,
     * para que se vean los huecos), desde el inicio del periodo o el primer registro hasta hoy.
     * Como mucho [MAX_DIAS_GRAFICO] días; el primero de la lista es el más reciente.
     */
    fun diasGrafico(todos: List<Pinchazo>, periodo: Periodo, hoy: LocalDate, zona: ZoneId): List<DiaPinchazos> {
        val (inicio, fin) = rangoDeDias(todos, periodo, hoy, zona) ?: return emptyList()
        val porDia = filtrar(todos, periodo, hoy, zona).groupBy { Formatos.fecha(it.timestamp, zona) }
        return generateSequence(fin) { it.minusDays(1) }
            .takeWhile { !it.isBefore(inicio) }
            .take(MAX_DIAS_GRAFICO)
            .map { dia -> DiaPinchazos(dia, porDia[dia].orEmpty().sortedBy { it.timestamp }) }
            .toList()
    }

    /**
     * Posiciones horizontales para los círculos de una fila del gráfico de modo que no se tapen
     * (dos pinchazos con minutos de diferencia caerían en el mismo sitio y se vería uno solo).
     * [xs] van en orden de hora; cada círculo se mueve lo mínimo hacia la derecha y, si se sale
     * por [maxX], la fila se recoloca hacia la izquierda.
     */
    fun repartirSinSolapar(xs: List<Float>, radios: List<Float>, hueco: Float, maxX: Float): List<Float> {
        if (xs.isEmpty()) return xs
        val r = xs.indices.map { radios[it] }
        val salida = xs.toMutableList()
        for (i in 1 until salida.size) {
            salida[i] = maxOf(salida[i], salida[i - 1] + r[i - 1] + r[i] + hueco)
        }
        val ultimo = salida.lastIndex
        salida[ultimo] = minOf(salida[ultimo], maxX - r[ultimo])
        for (i in ultimo - 1 downTo 0) {
            salida[i] = minOf(salida[i], salida[i + 1] - r[i + 1] - r[i] - hueco)
        }
        return salida
    }

    /** Del primer día con datos (sin salir del periodo) a hoy; null si no hay datos en el periodo. */
    private fun rangoDeDias(
        todos: List<Pinchazo>,
        periodo: Periodo,
        hoy: LocalDate,
        zona: ZoneId,
    ): Pair<LocalDate, LocalDate>? {
        if (filtrar(todos, periodo, hoy, zona).isEmpty()) return null
        val primerRegistro = Formatos.fecha(todos.minOf { it.timestamp }, zona)
        val inicioPeriodo = primerDia(periodo, hoy)
        val inicio = if (inicioPeriodo == null) primerRegistro else maxOf(inicioPeriodo, primerRegistro)
        return minOf(inicio, hoy) to hoy
    }

    private fun hora(p: Pinchazo, zona: ZoneId): Int =
        Instant.ofEpochMilli(p.timestamp).atZone(zona).hour
}
