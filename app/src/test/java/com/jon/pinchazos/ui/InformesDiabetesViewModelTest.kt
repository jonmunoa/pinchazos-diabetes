package com.jon.pinchazos.ui

import com.jon.pinchazos.data.Insulina
import com.jon.pinchazos.data.PinchazoRepository
import com.jon.pinchazos.data.TipoInsulina
import com.jon.pinchazos.dominio.EstadoBasal
import com.jon.pinchazos.dominio.Periodo
import com.jon.pinchazos.ui.informes.InformesViewModel
import com.jon.pinchazos.ui.informes.ResumenCompartir
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class InformesDiabetesViewModelTest {
    private val zona = ZoneId.of("Europe/Madrid")
    private val hoy = LocalDate.of(2026, 11, 8)
    private val ahora = LocalDateTime.of(hoy, LocalTime.of(14, 10)).atZone(zona).toInstant().toEpochMilli()
    private val dispatcher = StandardTestDispatcher()

    private val humalog = Insulina.humalogJunior().copy(id = 1)
    private val lantus = Insulina(id = 2, nombre = "Lantus", paso = 1.0, maximo = 60.0, tipo = TipoInsulina.BASAL)

    @Before
    fun preparar() = Dispatchers.setMain(dispatcher)

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun momento(dias: Long, hora: String) =
        LocalDateTime.of(hoy.minusDays(dias), LocalTime.parse(hora)).atZone(zona).toInstant().toEpochMilli()

    private suspend fun kotlinx.coroutines.test.TestScope.vmCon(insulinas: List<Insulina>, preparar: suspend PinchazoRepository.() -> Unit): InformesViewModel {
        val repo = PinchazoRepository(FakePinchazoDao(), FakeInsulinaDao(insulinas)) { zona }
        repo.preparar()
        val vm = InformesViewModel(repo, reloj = flowOf(ahora), zona = { zona })
        backgroundScope.launch { vm.estado.collect {} }
        vm.elegirPeriodo(Periodo.SIETE_DIAS)
        runCurrent()
        return vm
    }

    @Test
    fun conRapidaYBasalSeparaElResumenYLasFranjasSonSoloDeLaRapida() = runTest(dispatcher) {
        val vm = vmCon(listOf(humalog, lantus)) {
            registrar(6.0, humalog, momento(0, "08:00"))
            registrar(4.0, humalog, momento(1, "08:30"))
            registrar(20.0, lantus, momento(0, "07:00"))
            registrar(20.0, lantus, momento(1, "07:00"))
        }
        val e = vm.estado.value
        assertNotNull(e.resumenRapida)
        assertNotNull(e.resumenBasal)
        // La media no cuenta hoy: el único día completo es ayer (4 u de rápida y 20 u de basal).
        assertEquals(4.0, e.resumenRapida!!.mediaDiaria, 1e-9)
        assertEquals(20.0, e.resumenBasal!!.mediaDiaria, 1e-9)
        assertEquals(e.resumen.mediaDiaria, e.resumenRapida!!.mediaDiaria + e.resumenBasal!!.mediaDiaria, 1e-9)
        assertTrue(e.franjasSoloRapida)
        assertEquals(2, e.franjas.sumOf { it.pinchazos })
        assertEquals(EstadoBasal.PUESTA, e.basal!!.dias.last().estado)
        assertEquals(2, e.totales.size)
        assertEquals(20.0, e.totales.last().basal, 0.0)
    }

    @Test
    fun conSoloRapidasNoHayBasalNiResumenSeparado() = runTest(dispatcher) {
        val vm = vmCon(listOf(humalog, lantus)) {
            registrar(6.0, humalog, momento(0, "08:00"))
        }
        val e = vm.estado.value
        assertNull(e.resumenRapida)
        assertNull(e.resumenBasal)
        assertNull(e.basal)
        assertFalse(e.franjasSoloRapida)
    }

    @Test
    fun alFiltrarUnaBasalSeVeLaBasalYNoElReparto() = runTest(dispatcher) {
        val vm = vmCon(listOf(humalog, lantus)) {
            registrar(6.0, humalog, momento(0, "08:00"))
            registrar(20.0, lantus, momento(0, "07:00"))
        }
        vm.filtrar("Lantus")
        runCurrent()
        val e = vm.estado.value
        assertNull(e.resumenRapida)
        assertNotNull(e.basal)
        assertEquals(1, e.resumen.pinchazos)
        assertFalse(e.franjasSoloRapida)
    }

    @Test
    fun alFiltrarUnaRapidaNoSaleLaBasal() = runTest(dispatcher) {
        val vm = vmCon(listOf(humalog, lantus)) {
            registrar(6.0, humalog, momento(0, "08:00"))
            registrar(20.0, lantus, momento(0, "07:00"))
        }
        vm.filtrar(Insulina.HUMALOG_JUNIOR)
        runCurrent()
        assertNull(vm.estado.value.basal)
    }

    @Test
    fun elTextoParaElMedicoLlevaLoQueSeVeEnInformes() = runTest(dispatcher) {
        val vm = vmCon(listOf(humalog, lantus)) {
            registrar(6.0, humalog, momento(0, "08:00"))
            registrar(4.0, humalog, momento(1, "08:30"))
            registrar(20.0, lantus, momento(0, "07:00"))
            registrar(20.0, lantus, momento(1, "07:00"))
        }
        val texto = ResumenCompartir.texto(vm.estado.value)
        val lineas = texto.lines()
        assertEquals("Pinchazos · 7 días (7/11 – 8/11)", lineas[0])
        assertTrue(texto, "Total al día de media: 24 u (rápida 4 u · lenta 20 u)" in lineas)
        assertTrue(texto, "Pinchazos: 4" in lineas)
        assertTrue(texto, "Insulina lenta: puesta 2 de 2 días" in lineas)
        assertTrue(texto, "• Mañana: 5 u (2 veces)" in lineas)
        assertTrue(texto, texto.endsWith("no incluye glucosa."))
    }
}
