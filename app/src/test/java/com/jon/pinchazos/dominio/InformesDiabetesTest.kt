package com.jon.pinchazos.dominio

import com.jon.pinchazos.data.Pinchazo
import com.jon.pinchazos.data.TipoInsulina
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Lo que mira una persona con diabetes: la basal de cada día, el total al día y cuánto se pone en cada comida. */
class InformesDiabetesTest {
    private val zona = ZoneId.of("Europe/Madrid")
    private val hoy = LocalDate.of(2026, 11, 8)

    private fun p(dias: Long, hora: String, dosis: Double, insulina: String) = Pinchazo(
        timestamp = LocalDateTime.of(hoy.minusDays(dias), java.time.LocalTime.parse(hora)).atZone(zona).toInstant().toEpochMilli(),
        dosis = dosis,
        insulina = insulina,
    )

    private fun rapida(dias: Long, hora: String, dosis: Double) = p(dias, hora, dosis, "Humalog")
    private fun basal(dias: Long, hora: String, dosis: Double) = p(dias, hora, dosis, "Lantus")

    private val tipoDe: (Pinchazo) -> TipoInsulina = { TipoInsulina.deNombre(it.insulina) }

    // --- Basal ---

    @Test
    fun sinBasalNoHayResumenDeBasal() {
        assertNull(Informes.basal(emptyList(), hoy, zona))
    }

    @Test
    fun laBasalDistingueEntrePuestaOlvidadaYPendiente() {
        // Se la puso de hace 5 días a hoy-3, se saltó ayer y anteayer, y hoy aún no.
        val basales = listOf(basal(5, "22:30", 20.0), basal(4, "22:30", 20.0), basal(3, "22:30", 20.0))
        val r = Informes.basal(basales, hoy, zona)!!

        assertEquals(Informes.DIAS_BASAL, r.dias.size)
        assertEquals(hoy, r.dias.last().fecha)
        assertEquals(EstadoBasal.PENDIENTE, r.dias.last().estado)
        assertEquals(EstadoBasal.FALTO, r.dias[r.dias.size - 2].estado)
        assertEquals(EstadoBasal.FALTO, r.dias[r.dias.size - 3].estado)
        assertEquals(EstadoBasal.PUESTA, r.dias[r.dias.size - 4].estado)
        assertEquals(3, r.puestas)
        // Cuentan los días desde la primera basal hasta ayer: 5 (hace 5 a hace 1).
        assertEquals(5, r.considerados)
        assertEquals(listOf(hoy.minusDays(2), hoy.minusDays(1)), r.olvidos)
        assertNull(r.ultimaHoy)
    }

    @Test
    fun losDiasAnterioresALaPrimeraBasalNoSonOlvidos() {
        val r = Informes.basal(listOf(basal(2, "22:00", 18.0)), hoy, zona)!!
        assertEquals(Informes.DIAS_BASAL - 3, r.dias.count { it.estado == EstadoBasal.SIN_DATOS })
        assertEquals(1, r.puestas)
        // Cuentan hace 2 días (puesta) y ayer (olvidada); hoy aún no es un olvido.
        assertEquals(2, r.considerados)
    }

    @Test
    fun siYaSeLaHaPuestoHoyCuentaYSeEnseñaLaUltima() {
        val basales = listOf(basal(1, "22:30", 20.0), basal(0, "08:00", 10.0), basal(0, "21:00", 10.0))
        val r = Informes.basal(basales, hoy, zona)!!
        assertEquals(EstadoBasal.PUESTA, r.dias.last().estado)
        assertEquals(20.0, r.dias.last().unidades, 0.0)
        assertEquals(10.0, r.ultimaHoy!!.dosis, 0.0)
        assertEquals(LocalDateTime.of(hoy, java.time.LocalTime.of(21, 0)).atZone(zona).toInstant().toEpochMilli(), r.ultimaHoy!!.timestamp)
        assertTrue(r.olvidos.isEmpty())
    }

    @Test
    fun dosBasalesAlDiaCuentanComoUnDiaPuesto() {
        val basales = listOf(basal(1, "08:00", 10.0), basal(1, "20:00", 10.0), basal(0, "08:00", 10.0))
        val r = Informes.basal(basales, hoy, zona)!!
        assertEquals(2, r.puestas)
        assertEquals(2, r.considerados)
    }

    // --- Medias y comparación ---

    @Test
    fun laMediaDeLasRapidasMasLaDeLasBasalesEsLaMediaTotal() {
        val todos = listOf(
            rapida(0, "08:00", 6.0), rapida(1, "08:00", 4.0), rapida(2, "14:00", 5.0),
            basal(0, "22:00", 20.0), basal(1, "22:00", 20.0), basal(2, "22:00", 20.0),
        )
        val rapidas = todos.filter { tipoDe(it) == TipoInsulina.RAPIDA }
        val basales = todos.filter { tipoDe(it) == TipoInsulina.BASAL }
        val total = Informes.resumen(todos, Periodo.SIETE_DIAS, hoy, zona)
        val r = Informes.resumenDe(todos, rapidas, Periodo.SIETE_DIAS, hoy, zona)
        val b = Informes.resumenDe(todos, basales, Periodo.SIETE_DIAS, hoy, zona)

        // Los 2 días completos de uso (hace 2 y ayer; hoy no cuenta): 9 u rápidas / 2 = 4,5; 40 u basales / 2 = 20; total 24,5.
        assertEquals(4.5, r.mediaDiaria, 1e-9)
        assertEquals(20.0, b.mediaDiaria, 1e-9)
        assertEquals(24.5, total.mediaDiaria, 1e-9)
        assertEquals(total.mediaDiaria, r.mediaDiaria + b.mediaDiaria, 1e-9)
        assertEquals(3, r.pinchazos)
    }

    @Test
    fun resumenDeUnSubconjuntoVacioEsCero() {
        val todos = listOf(basal(0, "22:00", 20.0))
        assertEquals(Resumen(0, 0.0, 0.0), Informes.resumenDe(todos, emptyList(), Periodo.SIETE_DIAS, hoy, zona))
    }

    @Test
    fun comparaConElPeriodoAnteriorDelMismoTamanoSinContarHoy() {
        // Los últimos 7 días completos, 10 u al día; los 7 anteriores, 8 u al día: sube un 25 %.
        // Lo de hoy (2 u, el día a medias) no cambia nada.
        val reciente = (1L..7L).map { rapida(it, "12:00", 10.0) }
        val anterior = (8L..14L).map { rapida(it, "12:00", 8.0) }
        val c = Informes.comparacion(reciente + anterior + rapida(0, "08:00", 2.0), Periodo.SIETE_DIAS, hoy, zona)
        assertEquals(0.25, c!!, 1e-9)
    }

    @Test
    fun noComparaSinPeriodoAnteriorSuficienteNiEnHoyNiEnTodo() {
        val pocos = (0L..6L).map { rapida(it, "12:00", 10.0) } + listOf(rapida(7, "12:00", 8.0), rapida(8, "12:00", 8.0))
        assertNull("solo 2 días antes", Informes.comparacion(pocos, Periodo.SIETE_DIAS, hoy, zona))
        val muchos = (0L..13L).map { rapida(it, "12:00", 10.0) }
        assertNull(Informes.comparacion(muchos, Periodo.HOY, hoy, zona))
        assertNull(Informes.comparacion(muchos, Periodo.TODO, hoy, zona))
        assertNotNull(Informes.comparacion(muchos, Periodo.SIETE_DIAS, hoy, zona))
    }

    // --- Totales por día ---

    @Test
    fun totalesPorDiaSeparaRapidaYBasalYVaDelMasAntiguoAlMasReciente() {
        val todos = listOf(
            rapida(2, "08:00", 4.0), basal(2, "22:00", 20.0),
            rapida(0, "08:00", 6.0), rapida(0, "14:00", 5.5), basal(0, "22:00", 20.0),
        )
        val t = Informes.totalesPorDia(todos, tipoDe, Periodo.SIETE_DIAS, hoy, zona)

        assertEquals(listOf(hoy.minusDays(2), hoy.minusDays(1), hoy), t.map { it.fecha })
        assertEquals(TotalDia(hoy.minusDays(2), 4.0, 20.0), t[0])
        assertEquals(TotalDia(hoy.minusDays(1), 0.0, 0.0), t[1])
        assertEquals(11.5, t[2].rapida, 0.0)
        assertEquals(31.5, t[2].total, 0.0)
    }

    @Test
    fun totalesPorDiaTieneComoMaximoTreintaDias() {
        val todos = (0L..60L).map { rapida(it, "12:00", 5.0) }
        val t = Informes.totalesPorDia(todos, tipoDe, Periodo.TODO, hoy, zona)
        assertEquals(Informes.MAX_DIAS_TOTALES, t.size)
        assertEquals(hoy, t.last().fecha)
    }

    // --- Franjas ---

    @Test
    fun laMediaDeUnaFranjaEsLoQueSePoneEnCadaPinchazo() {
        val lista = listOf(rapida(0, "08:00", 6.0), rapida(1, "09:00", 4.0), rapida(0, "14:00", 8.0))
        val r = Informes.porFranja(lista, zona)
        assertEquals(5.0, r.single { it.franja == Franja.MANANA }.media, 0.0)
        assertEquals(8.0, r.single { it.franja == Franja.MEDIODIA }.media, 0.0)
        assertEquals(0.0, r.single { it.franja == Franja.NOCHE }.media, 0.0)
    }
}
