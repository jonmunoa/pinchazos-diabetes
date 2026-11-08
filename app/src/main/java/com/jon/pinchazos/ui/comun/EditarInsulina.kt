package com.jon.pinchazos.ui.comun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jon.pinchazos.data.Insulina
import com.jon.pinchazos.data.TipoInsulina
import com.jon.pinchazos.dominio.Formatos
import com.jon.pinchazos.textos.T
import kotlinx.coroutines.launch

/**
 * Hoja inferior para dar de alta una insulina ([insulina] null) o cambiarla: nombre, para qué se usa
 * (rápida o basal), de cuánto en cuánto va la pluma y la dosis máxima. Al dar de alta se pueden elegir
 * las habituales y solo queda ajustar. Las que tienen pinchazos se pueden archivar (dejan de salir
 * en Registrar y sus pinchazos se quedan) o borrar del todo.
 *
 * [onGuardar] devuelve el error a enseñar, o null si se ha guardado (y entonces se cierra).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarInsulina(
    insulina: Insulina?,
    onGuardar: suspend (Insulina) -> String?,
    tienePinchazos: suspend (Insulina) -> Boolean,
    onBorrar: (Insulina) -> Unit,
    onCerrar: () -> Unit,
) {
    val inicial = insulina ?: Insulina(nombre = "")
    var nombre by remember { mutableStateOf(inicial.nombre) }
    var tipo by remember { mutableStateOf(inicial.tipo) }
    var paso by remember { mutableDoubleStateOf(inicial.paso) }
    var maximo by remember { mutableStateOf(Formatos.numero(inicial.maximo)) }
    var error by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }
    var confirmandoBorrado by remember { mutableStateOf(false) }
    // null mientras se comprueba; solo se ofrece "Archivar" a las que tienen pinchazos.
    var conPinchazos by remember { mutableStateOf<Boolean?>(null) }
    val scope = rememberCoroutineScope()

    if (insulina != null) {
        LaunchedEffect(insulina.id) { conPinchazos = tienePinchazos(insulina) }
    }

    fun guardar(cambiada: Insulina) {
        if (guardando) return
        guardando = true
        scope.launch {
            error = onGuardar(cambiada)
            guardando = false
            if (error == null) onCerrar()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                if (insulina == null) T.nuevaInsulina else T.editarInsulina,
                style = MaterialTheme.typography.titleLarge,
            )

            if (insulina == null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        T.habitualesAyuda,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    InsulinasHabituales(
                        elegidas = setOf(nombre.trim()),
                        onElegir = {
                            nombre = it.nombre
                            tipo = it.tipo
                            paso = it.paso
                            maximo = Formatos.numero(it.maximo)
                            error = null
                        },
                    )
                }
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    error = null
                },
                label = { Text(T.nombreCampo) },
                placeholder = { Text(T.nombreInsulinaEjemplo) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    T.tipoInsulina,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TipoInsulina.entries.forEach { t ->
                        FilterChip(
                            selected = tipo == t,
                            onClick = { tipo = t },
                            label = {
                                Text(
                                    if (t == TipoInsulina.RAPIDA) T.tipoRapida else T.tipoBasal,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 40.dp),
                        )
                    }
                }
                Text(
                    if (tipo == TipoInsulina.RAPIDA) T.tipoRapidaAyuda else T.tipoBasalAyuda,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    T.plumaMarca,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Insulina.PASOS.forEach { p ->
                        FilterChip(
                            selected = paso == p,
                            onClick = { paso = p },
                            label = {
                                Text(
                                    if (p == 0.5) T.mediasUnidades else T.unidadesEnteras,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 40.dp),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = maximo,
                onValueChange = {
                    maximo = it
                    error = null
                },
                label = { Text(T.dosisMaxima) },
                suffix = { Text(T.unidadAbreviada) },
                supportingText = { Text(T.dosisMaximaAyuda) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
            }

            if (confirmandoBorrado && insulina != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(T.borrarInsulinaPregunta(insulina.nombre), style = MaterialTheme.typography.titleMedium)
                        if (conPinchazos == true) {
                            Text(T.borrarInsulinaAviso, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = { confirmandoBorrado = false },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) { Text(T.cancelar) }
                            Button(
                                onClick = { onBorrar(insulina) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) { Text(T.siBorrar) }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            val max = maximo.trim().replace(',', '.').toDoubleOrNull()
                            if (max == null || max <= 0) {
                                error = T.errorPonDosisMaxima
                            } else {
                                guardar(inicial.copy(nombre = nombre, tipo = tipo, paso = paso, maximo = max))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text(T.guardar) }
                    if (insulina != null && conPinchazos != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (insulina.archivada) {
                                TextButton(
                                    onClick = { guardar(insulina.copy(archivada = false)) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) { Text(T.recuperar) }
                            } else if (conPinchazos == true) {
                                TextButton(
                                    onClick = { guardar(insulina.copy(archivada = true)) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) { Text(T.archivar) }
                            }
                            TextButton(
                                onClick = { confirmandoBorrado = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) { Text(T.borrar) }
                        }
                    }
                }
            }
        }
    }
}
