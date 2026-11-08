package com.jon.pinchazos.ui

import com.jon.pinchazos.data.Insulina
import com.jon.pinchazos.data.Pinchazo
import com.jon.pinchazos.data.PinchazoRepository
import com.jon.pinchazos.ui.guia.Inicio
import com.jon.pinchazos.ui.guia.InicioViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class InicioViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val zona = ZoneId.of("Europe/Madrid")

    @Before
    fun preparar() = Dispatchers.setMain(dispatcher)

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun repo(insulinas: List<Insulina> = emptyList()) =
        PinchazoRepository(FakePinchazoDao(), FakeInsulinaDao(insulinas)) { zona }

    @Test
    fun hastaSaberloNoSeEnseñaNada() = runTest(dispatcher) {
        val vm = InicioViewModel(repo(), FakeMemoriaInicio())
        assertEquals(Inicio.CARGANDO, vm.estado.value)
        runCurrent()
        assertEquals(Inicio.GUIA, vm.estado.value)
    }

    @Test
    fun laPrimeraVezSinNadaSaleLaGuia() = runTest(dispatcher) {
        val vm = InicioViewModel(repo(), FakeMemoriaInicio(vista = false))
        runCurrent()
        assertEquals(Inicio.GUIA, vm.estado.value)
    }

    @Test
    fun quienYaTieneInsulinasNoVeLaGuia() = runTest(dispatcher) {
        val vm = InicioViewModel(repo(listOf(Insulina.humalogJunior().copy(id = 1))), FakeMemoriaInicio())
        runCurrent()
        assertEquals(Inicio.NORMAL, vm.estado.value)
    }

    @Test
    fun quienYaTienePinchazosNoVeLaGuia() = runTest(dispatcher) {
        val dao = FakePinchazoDao().also { it.insertar(Pinchazo(timestamp = 1_000, dosis = 2.0, insulina = "Lantus")) }
        val vm = InicioViewModel(PinchazoRepository(dao, FakeInsulinaDao(emptyList())) { zona }, FakeMemoriaInicio())
        runCurrent()
        assertEquals(Inicio.NORMAL, vm.estado.value)
    }

    @Test
    fun quienYaLaViNoLaVuelveAVer() = runTest(dispatcher) {
        val vm = InicioViewModel(repo(), FakeMemoriaInicio(vista = true))
        runCurrent()
        assertEquals(Inicio.NORMAL, vm.estado.value)
    }

    @Test
    fun terminarLaRecuerdaYRepetirLaVuelveAEnseñar() = runTest(dispatcher) {
        val memoria = FakeMemoriaInicio()
        val vm = InicioViewModel(repo(), memoria)
        runCurrent()
        vm.terminar()
        runCurrent()
        assertEquals(Inicio.NORMAL, vm.estado.value)
        assertEquals(true, memoria.guiaVista.first())

        vm.repetir()
        assertEquals(Inicio.GUIA, vm.estado.value)
    }

    @Test
    fun anadirDaDeAltaLaInsulinaYSePuedeQuitarDesdeLaGuia() = runTest(dispatcher) {
        val repositorio = repo()
        val vm = InicioViewModel(repositorio, FakeMemoriaInicio())
        runCurrent()
        assertNull(vm.anadir(Insulina.HABITUALES_BASALES.first().comoInsulina()))
        assertEquals(setOf("Lantus"), vm.creadasAqui.value)
        assertEquals(listOf("Lantus"), repositorio.insulinas.first().map { it.nombre })

        vm.quitar("Lantus")
        runCurrent()
        assertEquals(emptyList<String>(), repositorio.insulinas.first().map { it.nombre })
        assertEquals(emptySet<String>(), vm.creadasAqui.value)
    }

    @Test
    fun desdeLaGuiaNuncaSeQuitaUnaInsulinaQueYaExistia() = runTest(dispatcher) {
        val repositorio = repo(listOf(Insulina.humalogJunior().copy(id = 1)))
        val vm = InicioViewModel(repositorio, FakeMemoriaInicio())
        runCurrent()
        vm.quitar(Insulina.HUMALOG_JUNIOR)
        runCurrent()
        assertEquals(listOf(Insulina.HUMALOG_JUNIOR), repositorio.insulinas.first().map { it.nombre })
    }
}
