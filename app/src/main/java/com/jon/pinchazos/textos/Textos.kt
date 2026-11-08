package com.jon.pinchazos.textos

import java.util.Locale

/** Los textos del idioma en uso. Se elige al arrancar y al cambiarlo en Ajustes (se recrea la pantalla). */
val T: Textos get() = Idiomas.actual

/**
 * Todos los textos de la app. Los valores de esta clase son los españoles; cada idioma es un
 * objeto que los sobrescribe todos (un test comprueba que no se le escapa ninguno).
 *
 * Los textos con datos son funciones: el orden de las palabras cambia de un idioma a otro.
 */
open class Textos(val codigo: String, val nombre: String, val locale: Locale) {

    // --- Fechas, números y tiempos ---
    open val patronDiaLargo = "EEEE, d 'de' MMMM"
    open val patronDiaLargoConAno = "EEEE, d 'de' MMMM 'de' yyyy"
    open val patronDiaCorto = "EEE d"
    open val patronDiaMes = "d/M"
    open val hoy = "Hoy"
    open val ayer = "Ayer"

    /** Detrás de cada cantidad: "4,5 u". */
    open val unidadAbreviada = "u"
    open fun pinchazos(n: Int) = if (n == 1) "1 pinchazo" else "$n pinchazos"
    open val haceMenosDeUnMinuto = "hace menos de 1 min"
    open fun haceDiasHoras(d: Long, h: Long) = "hace $d d $h h"
    open fun haceHorasMinutos(h: Long, m: Long) = "hace $h h $m min"
    open fun haceMinutos(m: Long) = "hace $m min"
    open fun aLas(hora: String) = "a las $hora"
    open fun ayerALas(hora: String) = "ayer a las $hora"
    open fun elDiaALas(dia: String, hora: String) = "el $dia a las $hora"

    // --- Periodos y franjas del día ---
    open val periodo7 = "7 días"
    open val periodo30 = "30 días"
    open val periodoTodo = "Todo"
    open val franjaMadrugada = "Madrugada"
    open val franjaManana = "Mañana"
    open val franjaMediodia = "Mediodía"
    open val franjaTarde = "Tarde"
    open val franjaNoche = "Noche"
    open fun franjaRango(desde: Int, hasta: Int) = "$desde–$hasta h"

    // --- Comunes ---
    open val guardar = "Guardar"
    open val cancelar = "Cancelar"
    open val aceptar = "Aceptar"
    open val atras = "Atrás"
    open val siguiente = "Siguiente"
    open val borrar = "Borrar"
    open val siBorrar = "Sí, borrar"
    open val no = "No"
    open val editar = "Editar"
    open val deshacer = "Deshacer"
    open val ahora = "Ahora"
    open val otra = "Otra…"
    open val masAnadir = "+ Añadir"
    open val nombreCampo = "Nombre"

    // --- Pestañas ---
    open val pestanaRegistrar = "Registrar"
    open val pestanaInformes = "Informes"
    open val pestanaAjustes = "Ajustes"

    // --- Registrar ---
    open val noHayInsulina = "No hay ninguna insulina"
    open val noHayInsulinaTexto = "Añade la que te pinchas: su nombre, si la pluma marca medias unidades y la dosis máxima."
    open val anadirInsulina = "Añadir insulina"
    open val ultimoPinchazo = "Último pinchazo"
    open val corregirOBorrar = "Corregir o borrar"
    open val todaviaNoHayNinguno = "Todavía no hay ninguno"
    open fun hoyResumen(pinchazos: String, unidades: String) = "Hoy: $pinchazos · $unidades"
    open fun editarInsulinaDe(nombre: String) = "Editar $nombre"
    open val cuando = "¿Cuándo?"
    open val registrarPinchazo = "Registrar pinchazo"
    open val registrado = "✓ Registrado"
    open val ahoraMinuscula = "ahora"
    open fun registradoAviso(unidades: String, cuando: String) = "Registrado: $unidades $cuando"
    open fun borradoAviso(unidades: String, cuando: String) = "Borrado: $unidades $cuando"
    open val noSeHaPodidoGuardar = "No se ha podido guardar. Vuelve a intentarlo."

    // --- Selectores de dosis y de hora ---
    open val mediaUnidad = "media unidad"
    open fun restarPaso(paso: String) = "Restar $paso"
    open fun sumarPaso(paso: String) = "Sumar $paso"
    open val hace15 = "Hace 15 min"
    open val hace30 = "Hace 30 min"
    open val hace1h = "Hace 1 h"
    open val hace2h = "Hace 2 h"
    open val horaDelPinchazo = "Hora del pinchazo"
    open val noPuedeSerFutura = "No puede ser una hora futura"

    // --- Editar un pinchazo ---
    open val editarPinchazo = "Editar pinchazo"
    open val hora = "Hora"
    open fun borrarPinchazoPregunta(unidades: String, cuando: String) = "¿Borrar el pinchazo de $unidades $cuando?"

    // --- Editar una insulina ---
    open val nuevaInsulina = "Nueva insulina"
    open val editarInsulina = "Editar insulina"
    open val nombreInsulinaEjemplo = "Humalog, Lantus, Tresiba…"
    open val plumaMarca = "La pluma marca"
    open val mediasUnidades = "Medias unidades"
    open val unidadesEnteras = "Unidades enteras"
    open val dosisMaxima = "Dosis máxima"
    open val dosisMaximaAyuda = "Lo más que se pincha de una vez. Hasta ahí llegan el + y los botones rápidos."
    open fun borrarInsulinaPregunta(nombre: String) = "¿Borrar $nombre?"
    open val borrarInsulinaAviso = "Se borran también todos sus pinchazos. No se puede deshacer. Si solo quieres que deje de salir, archívala."
    open val recuperar = "Recuperar"
    open val archivar = "Archivar"
    open val archivada = "Archivada"
    open val errorPonleNombre = "Ponle un nombre"
    open val errorPonDosisMaxima = "Pon una dosis máxima, por ejemplo 12"
    open val errorInsulinaRepetida = "Ya hay una insulina que se llama así"

    // --- Ajustes ---
    open val ajustes = "Ajustes"
    open val insulinas = "Insulinas"
    open val insulinasAyuda = "Las que te pinchas: si la pluma marca medias unidades y la dosis máxima de cada una."
    open fun insulinaHasta(tope: String, pasos: String) = "Hasta $tope · $pasos"
    open val datos = "Datos"
    open val datosAyuda = "Todo se guarda solo en este móvil. Puedes sacar una copia en CSV o traer una."
    open val exportarCsv = "Exportar pinchazos (CSV)"
    open val importarCsv = "Importar pinchazos (CSV)"
    open fun version(version: String) = "Pinchazos $version"

    // --- Informes ---
    open val informes = "Informes"
    open val todas = "Todas"
    open val pinchazoUno = "pinchazo"
    open val pinchazosVarios = "pinchazos"
    open val unidadesEtiqueta = "unidades"
    open val unidadesAlDiaDeMedia = "u al día de media"
    open val momentoDelDia = "Momento del día"
    open val cuandoYCuanto = "Cuándo y cuánto"
    open val historial = "Historial"
    open val historialAyuda = "Toca un pinchazo para cambiar la dosis o la hora."
    open val noHayPinchazosPeriodo = "No hay pinchazos en este periodo"
    open fun borrarFilaPregunta(unidades: String, hora: String) = "¿Borrar $unidades de las $hora?"
    open fun filaDescripcion(hora: String, unidades: String, insulina: String) = "$hora, $unidades de $insulina. Toca para cambiarlo."
    open fun borrarPinchazoDeLas(hora: String) = "Borrar el pinchazo de las $hora"
    open val sinPinchazos = "sin pinchazos"
    open fun unidadesALas(unidades: String, hora: String) = "$unidades a las $hora"

    // --- Mensajes ---
    open val pinchazoActualizado = "Pinchazo actualizado"
    open val noSePudoLeerArchivo = "No se pudo leer el archivo"
    open val noSePudoExportar = "No se pudo exportar"
    open fun noSePudoImportar(motivo: String) = "No se pudo importar: $motivo"
    open fun importados(n: Int) = if (n == 1) "Importado 1 pinchazo" else "Importados $n pinchazos"
    open fun yaEstaban(n: Int) = "$n ya estaban"
    open fun conErrores(n: Int) = "$n con errores"
    open val archivoVacio = "El archivo está vacío"
    open val faltanColumnas = "El archivo no tiene las columnas fecha, hora y dosis"
    open val asuntoExportar = "Pinchazos de insulina"
    open val tituloExportar = "Exportar CSV"
}

object Idiomas {
    /** El que se usa ahora. Por defecto el español, para los tests. */
    @Volatile var actual: Textos = Es

    /** Los idiomas de la app; el español primero. */
    val todos: List<Textos> by lazy { listOf(Es) }

    /** El del código guardado en Ajustes o, si no hay, el del móvil; si el móvil está en otro idioma, inglés. */
    fun elegir(codigoGuardado: String?, delMovil: Locale = Locale.getDefault()): Textos =
        todos.firstOrNull { it.codigo == codigoGuardado }
            ?: todos.firstOrNull { it.codigo == delMovil.language }
            ?: todos.firstOrNull { it.codigo == "en" }
            ?: Es
}

/** Español: los valores de [Textos] tal cual. */
object Es : Textos("es", "Español", Locale.forLanguageTag("es-ES"))
