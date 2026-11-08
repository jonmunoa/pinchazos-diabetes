package com.jon.pinchazos.ui.ajustes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jon.pinchazos.data.Insulina
import com.jon.pinchazos.data.TipoInsulina
import com.jon.pinchazos.dominio.Formatos
import com.jon.pinchazos.textos.Idiomas
import com.jon.pinchazos.textos.T
import com.jon.pinchazos.ui.comun.Iconos
import com.jon.pinchazos.ui.comun.entradaEscalonada

/** Lo que se configura, en un sitio: las insulinas, los datos, el idioma y la ayuda. */
@Composable
fun AjustesScreen(
    insulinas: List<Insulina>,
    version: String,
    idioma: String?,
    onAnadirInsulina: () -> Unit,
    onEditarInsulina: (Insulina) -> Unit,
    onGuardarCopia: () -> Unit,
    onRestaurarCopia: () -> Unit,
    onExportar: () -> Unit,
    onImportar: () -> Unit,
    onIdioma: (String?) -> Unit,
    onGuia: () -> Unit,
    onPrivacidad: () -> Unit,
) {
    var eligiendoIdioma by remember { mutableStateOf(false) }
    if (eligiendoIdioma) {
        ElegirIdioma(idioma, onCerrar = { eligiendoIdioma = false }) {
            eligiendoIdioma = false
            if (it != idioma) onIdioma(it)
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Text(T.ajustes, style = MaterialTheme.typography.headlineMedium) }

        item { Seccion(T.insulinas, T.insulinasAyuda, Modifier.entradaEscalonada(0)) }
        item {
            Tarjeta(Modifier.entradaEscalonada(1)) {
                insulinas.forEachIndexed { i, insulina ->
                    if (i > 0) Separador()
                    Fila(onClick = { onEditarInsulina(insulina) }) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                insulina.nombre,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (insulina.archivada) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                if (insulina.archivada) {
                                    T.archivada
                                } else {
                                    val pasos = if (insulina.paso == 0.5) T.mediasUnidades.lowercase(T.locale) else T.unidadesEnteras.lowercase(T.locale)
                                    val tipo = if (insulina.tipo == TipoInsulina.RAPIDA) T.tipoRapida else T.tipoBasal
                                    T.insulinaHasta(tipo, Formatos.unidades(insulina.tope), pasos)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(T.editar, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (insulinas.isNotEmpty()) Separador()
                Anadir(T.anadirInsulina, onAnadirInsulina)
            }
        }

        item { Seccion(T.datos, T.datosAyuda, Modifier.entradaEscalonada(2)) }
        item {
            Tarjeta(Modifier.entradaEscalonada(3)) {
                Fila(onClick = onGuardarCopia) { Etiqueta(T.guardarCopia) }
                Separador()
                Fila(onClick = onRestaurarCopia) { Etiqueta(T.restaurarCopia) }
                Separador()
                Fila(onClick = onExportar) { Etiqueta(T.exportarCsv) }
                Separador()
                Fila(onClick = onImportar) { Etiqueta(T.importarCsv) }
            }
        }

        if (Idiomas.todos.size > 1) {
            item { Seccion(T.idioma, null, Modifier.entradaEscalonada(4)) }
            item {
                Tarjeta(Modifier.entradaEscalonada(4)) {
                    Fila(onClick = { eligiendoIdioma = true }) {
                        Text(
                            Idiomas.todos.firstOrNull { it.codigo == idioma }?.nombre ?: T.idiomaDelMovil,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(T.cambiar, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item { Seccion(T.ayuda, null, Modifier.entradaEscalonada(5)) }
        item {
            Tarjeta(Modifier.entradaEscalonada(5)) {
                Fila(onClick = onGuia) { Etiqueta(T.verGuia) }
                Separador()
                Fila(onClick = onPrivacidad) { Etiqueta(T.politicaPrivacidad) }
            }
        }

        item {
            Column(Modifier.padding(top = 16.dp).entradaEscalonada(6), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    T.avisoMedico,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    T.version(version),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Cada idioma con su propio nombre, para que lo reconozca quien no entiende el que está puesto. */
@Composable
private fun ElegirIdioma(actual: String?, onCerrar: () -> Unit, onElegir: (String?) -> Unit) {
    val opciones = listOf<Pair<String?, String>>(null to T.idiomaDelMovil) + Idiomas.todos.map { it.codigo to it.nombre }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(T.idioma) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                opciones.forEach { (codigo, nombre) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(selected = codigo == actual, role = Role.RadioButton) { onElegir(codigo) },
                    ) {
                        RadioButton(selected = codigo == actual, onClick = null)
                        Text(nombre, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text(T.cancelar) } },
    )
}

@Composable
private fun Seccion(titulo: String, texto: String?, modifier: Modifier) {
    Column(modifier.padding(top = 16.dp, bottom = 2.dp)) {
        Text(
            titulo.uppercase(T.locale),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (texto != null) {
            Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Tarjeta(modifier: Modifier, contenido: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) { Column { contenido() } }
}

@Composable
private fun Fila(onClick: () -> Unit, contenido: @Composable RowScope.() -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) { contenido() }
}

@Composable
private fun RowScope.Etiqueta(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
}

@Composable
private fun Anadir(texto: String, onClick: () -> Unit) {
    Fila(onClick = onClick) {
        Icon(Iconos.Mas, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
            texto,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
private fun Separador() {
    HorizontalDivider(Modifier.padding(start = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
}
