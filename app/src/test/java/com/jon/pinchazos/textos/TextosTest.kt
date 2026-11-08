package com.jon.pinchazos.textos

import com.jon.pinchazos.dominio.Formatos
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class TextosTest {
    @After
    fun volverAlEspanol() {
        Idiomas.actual = Es
    }

    /** Lo que se puede traducir: los getters y funciones públicos de [Textos], salvo el código, el nombre y el locale. */
    private val traducibles: List<Method> = Textos::class.java.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && !Modifier.isStatic(it.modifiers) && !it.isSynthetic }
        .filterNot { it.name in setOf("getCodigo", "getNombre", "getLocale") }

    @Test
    fun hayNueveIdiomasConElEspanolPrimero() {
        assertEquals(listOf("es", "en", "ca", "eu", "gl", "fr", "de", "it", "pt"), Idiomas.todos.map { it.codigo })
    }

    @Test
    fun cadaIdiomaTraduceTodo() {
        val faltan = Idiomas.todos.filter { it != Es }.flatMap { idioma ->
            val propios = idioma.javaClass.declaredMethods.map { it.name to it.parameterTypes.toList() }.toSet()
            traducibles
                .filter { (it.name to it.parameterTypes.toList()) !in propios }
                .map { "${idioma.codigo}: ${it.name}" }
        }
        assertTrue("Sin traducir:\n" + faltan.joinToString("\n"), faltan.isEmpty())
    }

    @Test
    fun lasListasTienenLosMismosElementos() {
        Idiomas.todos.forEach { t ->
            assertEquals(t.codigo, Es.guiaPromesas.size, t.guiaPromesas.size)
            assertEquals(t.codigo, Es.guiaPasosRegistrar.size, t.guiaPasosRegistrar.size)
            assertEquals(t.codigo, Es.guiaPasosInformes.size, t.guiaPasosInformes.size)
        }
    }

    /** Un texto con datos que se olvida de usar alguno de ellos (un `$param` que falta) enseñaría una frase a medias. */
    @Test
    fun cadaTextoConDatosUsaTodosSusDatos() {
        val fallos = mutableListOf<String>()
        Idiomas.todos.forEach { idioma ->
            traducibles.filter { it.parameterCount > 0 }.forEach { metodo ->
                var siguienteNumero = 71
                val args: List<Any> = metodo.parameterTypes.mapIndexed<Class<*>, Any> { i, tipo ->
                    when (tipo) {
                        String::class.java -> "ZZ${'A' + i}"
                        Int::class.javaPrimitiveType -> siguienteNumero.also { siguienteNumero += 11 }
                        Long::class.javaPrimitiveType -> (siguienteNumero.toLong()).also { siguienteNumero += 11 }
                        else -> error("tipo no previsto en ${metodo.name}")
                    }
                }
                val texto = metodo.invoke(idioma, *args.toTypedArray()) as String
                args.forEach { if (it.toString() !in texto) fallos += "${idioma.codigo}.${metodo.name}: falta $it en «$texto»" }
            }
        }
        assertTrue(fallos.joinToString("\n"), fallos.isEmpty())
    }

    @Test
    fun losPluralesRespetanLaReglaDeCadaIdioma() {
        assertEquals("1 día", Es.dias(1))
        assertEquals("3 días", Es.dias(3))
        assertEquals("1 injection", En.pinchazos(1))
        assertEquals("0 injections", En.pinchazos(0))
        // En francés, 0 es singular.
        assertEquals("0 injection", Fr.pinchazos(0))
        assertEquals("2 injections", Fr.pinchazos(2))
        assertEquals("1 Injektion", De.pinchazos(1))
        assertEquals("2 Injektionen", De.pinchazos(2))
    }

    @Test
    fun lasFechasSeFormateanEnCadaIdioma() {
        val dia = LocalDate.of(2026, 11, 9)
        Idiomas.todos.forEach { t ->
            listOf(t.patronDiaLargo, t.patronDiaLargoConAno, t.patronDiaCorto, t.patronDiaMes)
                .forEach { DateTimeFormatter.ofPattern(it, t.locale).format(dia) }
        }
    }

    @Test
    fun seEligeElGuardadoOElDelMovil() {
        assertEquals(Eu, Idiomas.elegir("eu", Locale.forLanguageTag("es-ES")))
        assertEquals(Ca, Idiomas.elegir(null, Locale.forLanguageTag("ca-ES")))
        assertEquals(Pt, Idiomas.elegir(null, Locale.forLanguageTag("pt-BR")))
        assertEquals(En, Idiomas.elegir(null, Locale.forLanguageTag("nl-NL")))
        assertEquals(Es, Idiomas.elegir("es", Locale.forLanguageTag("de-DE")))
    }

    @Test
    fun lasFechasYLosNumerosSiguenAlIdioma() {
        val dia = LocalDate.of(2026, 11, 9)
        Idiomas.actual = En
        assertEquals("Monday 9 November", Formatos.etiquetaDia(dia, dia.plusDays(3)))
        assertEquals("4.5 u", Formatos.unidades(4.5))
        Idiomas.actual = Es
        assertEquals("Lunes, 9 de noviembre", Formatos.etiquetaDia(dia, dia.plusDays(3)))
        assertEquals("4,5 u", Formatos.unidades(4.5))
    }

    @Test
    fun elCsvLlevaSiempreComaDecimalAunqueLaAppEsteEnInglesOAlemanOFrances() {
        listOf(En, De, Fr, Es).forEach {
            Idiomas.actual = it
            assertEquals("4,5", Formatos.numeroCsv(4.5))
            assertEquals("2", Formatos.numeroCsv(2.0))
        }
    }

    @Test
    fun noQuedaNingunTextoVacio() {
        val vacios = Idiomas.todos.flatMap { idioma ->
            traducibles.filter { it.parameterCount == 0 && it.returnType == String::class.java }
                .filter { (it.invoke(idioma) as String).isEmpty() }
                .map { "${idioma.codigo}.${it.name}" }
        }
        assertFalse("Vacíos: $vacios", vacios.isNotEmpty())
    }
}
