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
    open val insulinaEtiqueta = "Insulina"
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
    open fun insulinaHasta(tipo: String, tope: String, pasos: String) = "$tipo · Hasta $tope · $pasos"
    open val datos = "Datos"
    open val datosAyuda = "Todo se guarda solo en este móvil. Guarda una copia en un archivo para no perder nada si cambias de móvil, o saca un CSV para verlo en Excel."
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
    open val cuandoYCuanto = "Cuándo y cuánto"
    open val historial = "Historial"
    open val historialAyuda = "Toca un pinchazo para cambiar la dosis o la hora."
    open val noHayPinchazosPeriodo = "No hay pinchazos en este periodo"
    open fun borrarFilaPregunta(unidades: String, hora: String) = "¿Borrar $unidades de las $hora?"
    open fun filaDescripcion(hora: String, unidades: String, insulina: String) = "$hora, $unidades de $insulina. Toca para cambiarlo."
    open fun borrarPinchazoDeLas(hora: String) = "Borrar el pinchazo de las $hora"
    open val sinPinchazos = "sin pinchazos"
    open fun unidadesALas(unidades: String, hora: String) = "$unidades a las $hora"

    // --- Informes pensados para quien se pincha insulina ---
    open val compartir = "Compartir"
    open val compartirDescripcion = "Compartir un resumen con tu médico"
    open val alDiaDeMedia = "al día de media"
    open val mediaSinHoy = "La media no cuenta hoy, que aún no ha terminado."
    open val mediaSoloHoy = "Todavía solo hay datos de hoy, así que la media es la de hoy."
    open fun dias(n: Int) = if (n == 1) "1 día" else "$n días"
    open fun masQueAntes(pct: Int) = "↑ $pct % más que en el periodo anterior"
    open fun menosQueAntes(pct: Int) = "↓ $pct % menos que en el periodo anterior"
    open val igualQueAntes = "Como en el periodo anterior"
    open val basalTitulo = "Insulina lenta"
    open fun ultimosDias(n: Int) = "Últimos $n días"
    open fun basalPuestaDe(puestas: Int, total: Int) = "Puesta $puestas de ${dias(total)}"
    open fun basalHoyPuesta(unidades: String, hora: String) = "Hoy: ✓ $unidades a las $hora"
    open val basalHoyPendiente = "Hoy: aún no"
    open fun basalSinBasal(dias: String) = "Sin ponerla: $dias"
    open fun basalDescripcion(puestas: Int, total: Int) = "Insulina lenta puesta $puestas de ${dias(total)}"
    open val porMomento = "Por momento del día"
    open val porMomentoRapida = "Insulina rápida por momento del día"
    open val porMomentoAyuda = "Lo que te pones de media cada vez."
    open fun veces(n: Int) = if (n == 1) "1 vez" else "$n veces"
    open val totalPorDia = "Total por día"
    open fun mediaDelPeriodo(unidades: String) = "Media: $unidades al día"

    // --- Resumen para compartir ---
    open fun resumenTitulo(periodo: String, desde: String, hasta: String) = "Pinchazos · $periodo ($desde – $hasta)"
    open fun resumenInsulina(nombre: String) = "Insulina: $nombre"
    open fun resumenTotal(total: String, rapida: String, basal: String) = "Total al día de media: $total (rápida $rapida · lenta $basal)"
    open fun resumenMedia(media: String) = "Al día de media: $media"
    open fun resumenPinchazos(n: Int) = "Pinchazos: $n"
    open fun resumenBasal(puestas: Int, total: Int) = "Insulina lenta: puesta $puestas de ${dias(total)}"
    open val resumenPorMomento = "Por momento del día, lo que se pone de media cada vez:"
    open fun resumenFranja(franja: String, media: String, veces: String) = "• $franja: $media ($veces)"
    open val resumenPie = "Apuntado con Pinchazos. Solo son pinchazos de insulina, no incluye glucosa."
    open val asuntoResumen = "Resumen de pinchazos"
    open val tituloResumen = "Compartir resumen"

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

    // --- Copia de seguridad ---
    open val guardarCopia = "Guardar copia de seguridad"
    open val restaurarCopia = "Restaurar copia de seguridad"
    open val asuntoCopia = "Copia de seguridad de Pinchazos"
    open val tituloCopia = "Guardar copia de seguridad"
    open val noSePudoGuardarCopia = "No se pudo guardar la copia"
    open val noEsCopiaPinchazos = "Este archivo no es una copia de seguridad de Pinchazos"
    open val copiaMasNueva = "Esta copia es de una versión más nueva de Pinchazos. Actualiza la app para abrirla."
    open val copiaDanada = "El archivo de la copia está dañado o incompleto"
    open fun noSePudoRestaurar(motivo: String) = "No se pudo restaurar: $motivo"
    open fun restaurados(n: Int) = if (n == 1) "Restaurado 1 pinchazo" else "Restaurados $n pinchazos"
    open fun insulinasNuevas(n: Int) = if (n == 1) "1 insulina nueva" else "$n insulinas nuevas"

    // --- Guía de inicio ---
    open val guiaSaltar = "Saltar"
    open val guiaEmpezar = "Empezar"
    open fun guiaPaso(n: Int, total: Int) = "Paso $n de $total"
    open val guiaTitulo1 = "Bienvenido a Pinchazos"
    open val guiaTexto1 = "Apunta cada pinchazo de insulina en dos toques y mira cómo vas."
    open val guiaPromesas = listOf("Tus datos se quedan en este móvil.", "Sin cuentas ni Internet.", "Gratis, siempre.")
    open val guiaTengoCopia = "Ya tengo una copia de seguridad"
    open val guiaTitulo2 = "¿Qué insulinas usas?"
    open val guiaTexto2 = "Elige las tuyas: la rápida es la de las comidas y la lenta, la de una o dos veces al día. Luego puedes cambiarlas en Ajustes."
    open val guiaOtra = "Otra insulina…"
    open val guiaEligeUna = "Elige al menos una para seguir"
    open val guiaTitulo3 = "Así se registra un pinchazo"
    open val guiaPasosRegistrar = listOf(
        "Elige la insulina y la dosis con + y −, o con los botones rápidos.",
        "Si no ha sido ahora, cambia la hora: «Hace 15 min», «Otra…».",
        "Pulsa «Registrar pinchazo». Si te equivocas, toca «Deshacer» o «Corregir o borrar».",
    )
    open val guiaTitulo4 = "Mira cómo vas"
    open val guiaPasosInformes = listOf(
        "Informes: cuánto te pinchas al día, a qué hora y si has puesto la lenta cada día.",
        "Ajustes: la copia de seguridad, para no perder nada si cambias de móvil, y el idioma.",
    )

    // --- Idioma y ayuda (Ajustes) ---
    open val idioma = "Idioma"
    open val idiomaDelMovil = "Idioma del móvil"
    open val cambiar = "Cambiar"
    open val ayuda = "Ayuda"
    open val verGuia = "Ver la guía de inicio"
    open val politicaPrivacidad = "Política de privacidad"
    open val avisoMedico = "Pinchazos solo anota lo que te pinchas: no calcula dosis ni sustituye a tu equipo médico."
    open val noSePudoAbrirEnlace = "No se pudo abrir el enlace"

    // --- Tipo de insulina y habituales ---
    open val tipoInsulina = "Para qué se usa"
    open val tipoRapida = "Rápida"
    open val tipoRapidaAyuda = "Con las comidas"
    open val tipoBasal = "Lenta"
    open val tipoBasalAyuda = "Una o dos veces al día"
    open val habitualesRapidas = "Rápidas"
    open val habitualesBasales = "Lentas"
    open val habitualesAyuda = "Toca una para rellenar el formulario. Luego puedes cambiarlo todo."
}

object Idiomas {
    /** El que se usa ahora. Por defecto el español, para los tests. */
    @Volatile var actual: Textos = Es

    /** Los idiomas de la app; el español primero. */
    val todos: List<Textos> by lazy { listOf(Es, En, Ca, Eu, Gl, Fr, De, It, Pt) }

    /** El del código guardado en Ajustes o, si no hay, el del móvil; si el móvil está en otro idioma, inglés. */
    fun elegir(codigoGuardado: String?, delMovil: Locale = Locale.getDefault()): Textos =
        todos.firstOrNull { it.codigo == codigoGuardado }
            ?: todos.firstOrNull { it.codigo == delMovil.language }
            ?: todos.firstOrNull { it.codigo == "en" }
            ?: Es
}

/** Español: los valores de [Textos] tal cual. */
object Es : Textos("es", "Español", Locale.forLanguageTag("es-ES"))
