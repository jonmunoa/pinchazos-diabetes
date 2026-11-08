package com.jon.pinchazos.ui.guia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jon.pinchazos.PinchazosApp
import com.jon.pinchazos.data.Insulina
import com.jon.pinchazos.data.MemoriaInicio
import com.jon.pinchazos.data.PinchazoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Lo que se enseña al abrir la app. */
enum class Inicio {
    /** Aún no se sabe si es la primera vez: no se pinta nada, para no parpadear. */
    CARGANDO,
    GUIA,
    NORMAL,
}

/**
 * Decide si toca la guía de inicio: solo a quien abre la app por primera vez (sin insulinas ni
 * pinchazos y sin haberla visto). Quien ya tiene datos, o la termina o la salta, no la vuelve a ver
 * salvo que la pida en Ajustes.
 */
class InicioViewModel(
    private val repositorio: PinchazoRepository,
    private val memoria: MemoriaInicio,
) : ViewModel() {
    private val _estado = MutableStateFlow(Inicio.CARGANDO)
    val estado: StateFlow<Inicio> = _estado

    /** Insulinas dadas de alta durante esta guía: las únicas que se pueden quitar desde ella. */
    private val creadas = MutableStateFlow<Set<String>>(emptySet())
    val creadasAqui: StateFlow<Set<String>> = creadas

    init {
        viewModelScope.launch {
            _estado.value = try {
                val vista = memoria.guiaVista.first()
                val vacio = repositorio.insulinas.first().isEmpty() && repositorio.pinchazos.first().isEmpty()
                if (!vista && vacio) Inicio.GUIA else Inicio.NORMAL
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Inicio.NORMAL // preferencias o base de datos ilegibles: mejor la app normal que atascarse en la guía
            }
        }
    }

    /** Vuelve a enseñar la guía (desde Ajustes). */
    fun repetir() {
        creadas.value = emptySet()
        _estado.value = Inicio.GUIA
    }

    fun terminar() {
        _estado.value = Inicio.NORMAL
        viewModelScope.launch {
            try {
                memoria.marcarGuiaVista()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // No recordarlo no es grave: como mucho se vuelve a ofrecer.
            }
        }
    }

    /** Da de alta una insulina habitual; devuelve el error a enseñar, o null si se ha guardado. */
    suspend fun anadir(insulina: Insulina): String? {
        val error = repositorio.guardarInsulina(insulina)
        if (error == null) creadas.value = creadas.value + insulina.nombre.trim()
        return error
    }

    /** Quita una insulina que se dio de alta en esta misma guía (nunca una con historial). */
    fun quitar(nombre: String) {
        if (nombre !in creadas.value) return
        viewModelScope.launch {
            val insulina = repositorio.insulinas.first().firstOrNull { it.nombre == nombre } ?: return@launch
            if (!repositorio.tienePinchazos(insulina)) {
                repositorio.borrarInsulina(insulina)
                creadas.value = creadas.value - nombre
            }
        }
    }

    suspend fun tienePinchazos(insulina: Insulina): Boolean = repositorio.tienePinchazos(insulina)

    suspend fun guardarInsulina(insulina: Insulina): String? = anadir(insulina)

    fun borrarInsulina(insulina: Insulina) {
        viewModelScope.launch { repositorio.borrarInsulina(insulina) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PinchazosApp
                InicioViewModel(app.repositorio, app.preferencias)
            }
        }
    }
}
