package com.jon.pinchazos.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant

/** org.json va dentro de Android, así que estos tests corren con Robolectric. */
@RunWith(RobolectricTestRunner::class)
class CopiaSeguridadTest {
    private val creada = Instant.parse("2026-11-08T10:00:00Z")

    private val contenido = CopiaSeguridad.Contenido(
        insulinas = listOf(
            Insulina(nombre = "Humalog Junior", paso = 0.5, maximo = 12.0, tipo = TipoInsulina.RAPIDA),
            Insulina(nombre = "Lantus", paso = 1.0, maximo = 60.0, archivada = true, tipo = TipoInsulina.BASAL),
        ),
        pinchazos = listOf(
            Pinchazo(timestamp = 1_700_000_000_000, dosis = 4.5, insulina = "Humalog Junior"),
            Pinchazo(timestamp = 1_700_000_100_000, dosis = 20.0, insulina = "Lantus"),
        ),
    )

    private fun mensajeDeError(texto: String): String =
        try {
            CopiaSeguridad.leer(texto)
            error("debía fallar")
        } catch (e: IllegalArgumentException) {
            e.message.orEmpty()
        }

    @Test
    fun loGuardadoSeVuelveALeerIgual() {
        val leido = CopiaSeguridad.leer(CopiaSeguridad.escribir(contenido, creada))
        assertEquals(contenido.insulinas, leido.insulinas)
        assertEquals(contenido.pinchazos, leido.pinchazos)
    }

    @Test
    fun guardaElTipoElPasoYElMaximoDeCadaInsulina() {
        val leido = CopiaSeguridad.leer(CopiaSeguridad.escribir(contenido, creada))
        val lantus = leido.insulinas.single { it.nombre == "Lantus" }
        assertEquals(TipoInsulina.BASAL, lantus.tipo)
        assertEquals(1.0, lantus.paso, 0.0)
        assertEquals(60.0, lantus.maximo, 0.0)
        assertTrue(lantus.archivada)
    }

    @Test
    fun aceptaLaMarcaDeOrdenDeBytes() {
        val conMarca = "﻿" + CopiaSeguridad.escribir(contenido, creada)
        assertEquals(contenido.pinchazos, CopiaSeguridad.leer(conMarca).pinchazos)
    }

    @Test
    fun sinTipoLoAdivinaPorElNombre() {
        val texto = CopiaSeguridad.escribir(contenido, creada).replace("\"tipo\": \"BASAL\"", "\"tipo\": \"otra cosa\"")
        assertEquals(TipoInsulina.BASAL, CopiaSeguridad.leer(texto).insulinas.single { it.nombre == "Lantus" }.tipo)
    }

    @Test
    fun rechazaLoQueNoEsUnaCopiaDePinchazos() {
        assertTrue(mensajeDeError("esto no es json").isNotEmpty())
        assertTrue(mensajeDeError("{\"app\":\"dosify\",\"version\":1}").isNotEmpty())
        assertTrue(mensajeDeError("{\"app\":\"pinchazos\",\"version\":99,\"insulinas\":[],\"pinchazos\":[]}").isNotEmpty())
        assertTrue(mensajeDeError("{\"app\":\"pinchazos\",\"version\":1}").isNotEmpty())
    }

    @Test
    fun rechazaDatosImposiblesAntesDeTocarNada() {
        val dosisDeMas = CopiaSeguridad.escribir(contenido, creada).replace("\"dosis\": 4.5", "\"dosis\": 9999")
        assertTrue(mensajeDeError(dosisDeMas).isNotEmpty())
        val fechaNegativa = CopiaSeguridad.escribir(contenido, creada).replace("1700000000000", "-5")
        assertTrue(mensajeDeError(fechaNegativa).isNotEmpty())
        val pasoRaro = CopiaSeguridad.escribir(contenido, creada).replace("\"paso\": 0.5", "\"paso\": 0.3")
        assertTrue(mensajeDeError(pasoRaro).isNotEmpty())
    }

    @Test
    fun laCopiaDeUnaBaseVaciaSeLee() {
        val vacia = CopiaSeguridad.leer(CopiaSeguridad.escribir(CopiaSeguridad.Contenido(emptyList(), emptyList()), creada))
        assertTrue(vacia.insulinas.isEmpty() && vacia.pinchazos.isEmpty())
    }

    @Test
    fun adivinaElTipoPorElNombre() {
        assertEquals(TipoInsulina.BASAL, TipoInsulina.deNombre("Lantus"))
        assertEquals(TipoInsulina.BASAL, TipoInsulina.deNombre("  tresiba flextouch"))
        assertEquals(TipoInsulina.BASAL, TipoInsulina.deNombre("Insulina NPH"))
        assertEquals(TipoInsulina.RAPIDA, TipoInsulina.deNombre("Humalog"))
        assertEquals(TipoInsulina.RAPIDA, TipoInsulina.deNombre("NovoRapid"))
        assertEquals(TipoInsulina.RAPIDA, TipoInsulina.deNombre("Humalog Junior"))
    }
}
