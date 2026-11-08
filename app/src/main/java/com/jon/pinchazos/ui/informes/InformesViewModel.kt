package com.jon.pinchazos.ui.informes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jon.pinchazos.PinchazosApp
import com.jon.pinchazos.data.Insulina
import com.jon.pinchazos.data.Pinchazo
import com.jon.pinchazos.data.PinchazoRepository
import com.jon.pinchazos.data.TipoInsulina
import com.jon.pinchazos.dominio.DiaPinchazos
import com.jon.pinchazos.dominio.Formatos
import com.jon.pinchazos.dominio.Informes
import com.jon.pinchazos.dominio.Periodo
import com.jon.pinchazos.dominio.Resumen
import com.jon.pinchazos.dominio.ResumenBasal
import com.jon.pinchazos.dominio.ResumenFranja
import com.jon.pinchazos.dominio.TotalDia
import com.jon.pinchazos.dominio.relojCada
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import com.jon.pinchazos.textos.T

data class InformesUiState(
    /** Todas las insulinas, también las archivadas (para editar sus pinchazos). */
    val insulinas: List<Insulina> = emptyList(),
    /** Las que se pueden elegir para filtrar: las que tienen pinchazos, en orden de alta. */
    val filtrables: List<String> = emptyList(),
    /** null = todas: suma las unidades de todas las insulinas. */
    val filtro: String? = null,
    val periodo: Periodo = Periodo.SIETE_DIAS,
    val hoy: LocalDate = LocalDate.now(),
    val resumen: Resumen = Resumen(0, 0.0, 0.0),
    /** Las rápidas y las basales por separado; null salvo viendo todas las insulinas y habiendo de las dos. */
    val resumenRapida: Resumen? = null,
    val resumenBasal: Resumen? = null,
    /** Cuánto sube o baja la media diaria frente al periodo anterior (0,1 = un 10 % más); null si no se puede comparar. */
    val comparacion: Double? = null,
    /** Los últimos días de basal; null si no se ve ninguna basal. */
    val basal: ResumenBasal? = null,
    val franjas: List<ResumenFranja> = emptyList(),
    /** Las franjas son solo de las rápidas (porque también hay basales): una basal por la noche no es "lo que se pone a cenar". */
    val franjasSoloRapida: Boolean = false,
    /** Total de cada día, rápida y basal, para el gráfico; vacío en "Hoy". */
    val totales: List<TotalDia> = emptyList(),
    val tipos: Map<String, TipoInsulina> = emptyMap(),
    /** La media diaria usa lo de hoy porque no hay ningún día completo con registros en el periodo. */
    val mediaSoloHoy: Boolean = false,
    /** El día del primer registro, para decir desde cuándo es el resumen de "Todo". */
    val primerRegistro: LocalDate? = null,
    val diasGrafico: List<DiaPinchazos> = emptyList(),
    val historial: List<DiaPinchazos> = emptyList(),
) {
    /** El tipo de la insulina de un pinchazo; si ya no está dada de alta, se adivina por el nombre. */
    fun tipoDe(p: Pinchazo): TipoInsulina = tipos[p.insulina] ?: TipoInsulina.deNombre(p.insulina)
}

sealed interface EventoInformes {
    data class Mensaje(val texto: String) : EventoInformes
    data class Borrado(val pinchazo: Pinchazo) : EventoInformes
}

class InformesViewModel(
    private val repositorio: PinchazoRepository,
    reloj: Flow<Long> = relojCada(60_000),
    private val zona: () -> ZoneId = ZoneId::systemDefault,
) : ViewModel() {

    private val periodo = MutableStateFlow(Periodo.SIETE_DIAS)
    private val filtro = MutableStateFlow<String?>(null)
    private val canal = Channel<EventoInformes>(Channel.BUFFERED)
    val eventos: Flow<EventoInformes> = canal.receiveAsFlow()

    val estado: StateFlow<InformesUiState> = combine(
        repositorio.pinchazos,
        repositorio.insulinas,
        periodo,
        filtro,
        reloj,
    ) { pinchazos, insulinas, periodo, filtro, ahora ->
        val zona = zona()
        val hoy = Formatos.fecha(ahora, zona)
        val usadas = pinchazos.mapTo(mutableSetOf()) { it.insulina }
        val filtrables = insulinas.map { it.nombre }.filter { it in usadas } +
            (usadas - insulinas.map { it.nombre }.toSet()).sorted()
        // Si la insulina filtrada ya no tiene pinchazos (o ha cambiado de nombre), se vuelve a todas.
        val elegido = filtro?.takeIf { it in filtrables }
        val todos = if (elegido == null) pinchazos else pinchazos.filter { it.insulina == elegido }
        val delPeriodo = Informes.filtrar(todos, periodo, hoy, zona)

        val tipos = insulinas.associate { it.nombre to it.tipo }
        val tipoDe = { p: Pinchazo -> tipos[p.insulina] ?: TipoInsulina.deNombre(p.insulina) }
        val rapidas = todos.filter { tipoDe(it) == TipoInsulina.RAPIDA }
        val basales = todos.filter { tipoDe(it) == TipoInsulina.BASAL }
        val deLasDos = elegido == null && rapidas.isNotEmpty() && basales.isNotEmpty()

        InformesUiState(
            insulinas = insulinas,
            filtrables = filtrables,
            filtro = elegido,
            periodo = periodo,
            hoy = hoy,
            resumen = Informes.resumen(todos, periodo, hoy, zona),
            resumenRapida = if (deLasDos) Informes.resumenDe(todos, rapidas, periodo, hoy, zona) else null,
            resumenBasal = if (deLasDos) Informes.resumenDe(todos, basales, periodo, hoy, zona) else null,
            comparacion = Informes.comparacion(todos, periodo, hoy, zona),
            basal = Informes.basal(basales, hoy, zona),
            franjas = Informes.porFranja(if (deLasDos) delPeriodo.filter { tipoDe(it) == TipoInsulina.RAPIDA } else delPeriodo, zona),
            franjasSoloRapida = deLasDos,
            totales = if (periodo == Periodo.HOY) emptyList() else Informes.totalesPorDia(todos, tipoDe, periodo, hoy, zona),
            tipos = tipos,
            mediaSoloHoy = Informes.mediaSoloConHoy(todos, periodo, hoy, zona),
            primerRegistro = todos.minOfOrNull { it.timestamp }?.let { Formatos.fecha(it, zona) },
            diasGrafico = Informes.diasGrafico(todos, periodo, hoy, zona),
            historial = Informes.agruparPorDia(delPeriodo, zona),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InformesUiState())

    fun elegirPeriodo(nuevo: Periodo) {
        periodo.value = nuevo
    }

    fun filtrar(insulina: String?) {
        filtro.value = insulina
    }

    fun actualizar(pinchazo: Pinchazo) {
        viewModelScope.launch {
            repositorio.actualizar(pinchazo)
            canal.send(EventoInformes.Mensaje(T.pinchazoActualizado))
        }
    }

    fun borrar(pinchazo: Pinchazo) {
        viewModelScope.launch {
            repositorio.borrar(pinchazo)
            canal.send(EventoInformes.Borrado(pinchazo))
        }
    }

    fun restaurar(pinchazo: Pinchazo) {
        viewModelScope.launch { repositorio.restaurar(pinchazo) }
    }

    suspend fun exportarCsv(): String = repositorio.exportarCsv()

    suspend fun exportarCopia(): String = repositorio.exportarCopia()

    /** Restaura una copia de seguridad (JSON): añade lo que falte y avisa de lo que ha traído. */
    fun restaurarCopia(texto: String) {
        viewModelScope.launch {
            val mensaje = try {
                val r = repositorio.restaurarCopia(texto)
                buildString {
                    append(T.restaurados(r.pinchazos))
                    if (r.insulinas > 0) append(" · ${T.insulinasNuevas(r.insulinas)}")
                    if (r.duplicados > 0) append(" · ${T.yaEstaban(r.duplicados)}")
                }
            } catch (e: IllegalArgumentException) {
                T.noSePudoRestaurar(e.message.orEmpty())
            }
            canal.send(EventoInformes.Mensaje(mensaje))
        }
    }

    fun importarCsv(texto: String) {
        viewModelScope.launch {
            val mensaje = try {
                val r = repositorio.importarCsv(texto)
                buildString {
                    append(T.importados(r.importados))
                    if (r.duplicados > 0) append(" · ${T.yaEstaban(r.duplicados)}")
                    if (r.lineasConError > 0) append(" · ${T.conErrores(r.lineasConError)}")
                }
            } catch (e: IllegalArgumentException) {
                T.noSePudoImportar(e.message.orEmpty())
            }
            canal.send(EventoInformes.Mensaje(mensaje))
        }
    }

    fun avisar(texto: String) {
        canal.trySend(EventoInformes.Mensaje(texto))
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PinchazosApp
                InformesViewModel(app.repositorio)
            }
        }
    }
}
