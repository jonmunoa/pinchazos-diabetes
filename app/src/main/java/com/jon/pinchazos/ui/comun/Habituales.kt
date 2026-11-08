package com.jon.pinchazos.ui.comun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jon.pinchazos.data.Insulina
import com.jon.pinchazos.textos.T

/**
 * Las insulinas más usadas, en dos grupos (rápidas y basales), para elegir una sin escribir su nombre.
 * Las de [elegidas] salen marcadas (se compara sin mirar mayúsculas).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsulinasHabituales(
    elegidas: Set<String>,
    onElegir: (Insulina.Habitual) -> Unit,
    modifier: Modifier = Modifier,
) {
    val marcadas = elegidas.map { it.lowercase() }.toSet()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Grupo(T.habitualesRapidas, Insulina.HABITUALES_RAPIDAS, marcadas, onElegir)
        Grupo(T.habitualesBasales, Insulina.HABITUALES_BASALES, marcadas, onElegir)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Grupo(titulo: String, lista: List<Insulina.Habitual>, marcadas: Set<String>, onElegir: (Insulina.Habitual) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            lista.forEach { h ->
                FilterChip(
                    selected = h.nombre.lowercase() in marcadas,
                    onClick = { onElegir(h) },
                    label = { Text(h.nombre, style = MaterialTheme.typography.labelLarge) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 40.dp),
                )
            }
        }
    }
}
