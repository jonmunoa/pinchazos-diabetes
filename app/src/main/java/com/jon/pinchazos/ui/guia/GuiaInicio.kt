package com.jon.pinchazos.ui.guia

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jon.pinchazos.data.Insulina
import com.jon.pinchazos.textos.T
import com.jon.pinchazos.ui.comun.EditarInsulina
import com.jon.pinchazos.ui.comun.InsulinasHabituales
import com.jon.pinchazos.ui.comun.Iconos
import com.jon.pinchazos.ui.comun.Movimiento
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

private const val PASOS = 4

/**
 * Guía de la primera vez, en cuatro pasos que se pueden saltar: qué es la app, qué insulinas usas,
 * cómo se registra un pinchazo y dónde ver cómo vas. [insulinas] son las que ya hay; las que se
 * dan de alta aquí se pueden quitar tocándolas otra vez, las que ya existían no.
 */
@Composable
fun GuiaInicio(
    insulinas: List<Insulina>,
    creadasAqui: Set<String>,
    viewModel: InicioViewModel,
    onRestaurar: () -> Unit,
    onTerminar: () -> Unit,
) {
    var paso by rememberSaveable { mutableIntStateOf(0) }
    var hojaInsulina by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val ultimo = paso == PASOS - 1
    val faltaInsulina = paso == 1 && insulinas.isEmpty()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 24.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                Puntos(paso, Modifier.weight(1f).semantics { contentDescription = T.guiaPaso(paso + 1, PASOS) })
                if (!ultimo) {
                    TextButton(onClick = onTerminar) { Text(T.guiaSaltar) }
                }
            }

            AnimatedContent(
                targetState = paso,
                transitionSpec = {
                    val adelante = targetState > initialState
                    (fadeIn(Movimiento.rapido(220)) + slideInHorizontally(Movimiento.rapido(260)) { (if (adelante) 1 else -1) * it / 10 }) togetherWith
                        fadeOut(Movimiento.rapido(120))
                },
                label = "pasoGuia",
                modifier = Modifier.weight(1f),
            ) { actual ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    when (actual) {
                        0 -> Bienvenida(onRestaurar)
                        1 -> Insulinas(
                            insulinas = insulinas,
                            creadasAqui = creadasAqui,
                            onHabitual = { h ->
                                if (h.nombre in creadasAqui) {
                                    viewModel.quitar(h.nombre)
                                } else if (insulinas.none { it.nombre.equals(h.nombre, ignoreCase = true) }) {
                                    scope.launch { viewModel.anadir(h.comoInsulina()) }
                                }
                            },
                            onOtra = { hojaInsulina = true },
                        )
                        2 -> Pasos(T.guiaTitulo3, T.guiaPasosRegistrar)
                        else -> {
                            Pasos(T.guiaTitulo4, T.guiaPasosInformes)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            ) {
                                Text(T.avisoMedico, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                }
            }

            Column(Modifier.padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (faltaInsulina) {
                    Text(
                        T.guiaEligeUna,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (paso > 0) {
                        TextButton(onClick = { paso -= 1 }, modifier = Modifier.heightIn(min = 56.dp)) { Text(T.atras) }
                    }
                    Button(
                        onClick = { if (ultimo) onTerminar() else paso += 1 },
                        enabled = !faltaInsulina,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                    ) { Text(if (ultimo) T.guiaEmpezar else T.siguiente, style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }

    if (hojaInsulina) {
        EditarInsulina(
            insulina = null,
            onGuardar = viewModel::guardarInsulina,
            tienePinchazos = viewModel::tienePinchazos,
            onBorrar = viewModel::borrarInsulina,
            onCerrar = { hojaInsulina = false },
        )
    }
}

/** Una raya por paso; la del paso actual es más larga. */
@Composable
private fun Puntos(paso: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(PASOS) { i ->
            val ancho by animateDpAsState(if (i == paso) 28.dp else 8.dp, Movimiento.rapido(200), label = "punto")
            Box(
                Modifier
                    .width(ancho)
                    .size(width = ancho, height = 8.dp)
                    .clip(CircleShape)
                    .background(if (i <= paso) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
            )
        }
    }
}

@Composable
private fun Bienvenida(onRestaurar: () -> Unit) {
    Spacer(Modifier.heightIn(min = 8.dp))
    Box(
        Modifier.size(88.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Iconos.Gota, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(T.guiaTitulo1, style = MaterialTheme.typography.headlineLarge)
        Text(T.guiaTexto1, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        T.guiaPromesas.forEach { promesa ->
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("✓", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(promesa, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
    TextButton(onClick = onRestaurar, modifier = Modifier.heightIn(min = 48.dp)) { Text(T.guiaTengoCopia) }
}

@Composable
private fun Insulinas(
    insulinas: List<Insulina>,
    creadasAqui: Set<String>,
    onHabitual: (Insulina.Habitual) -> Unit,
    onOtra: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(T.guiaTitulo2, style = MaterialTheme.typography.headlineMedium)
        Text(T.guiaTexto2, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    InsulinasHabituales(elegidas = insulinas.map { it.nombre }.toSet(), onElegir = onHabitual, modifier = Modifier.animateContentSize())
    // Las que no son de la lista (de otra copia o escritas a mano) salen también, para ver todo lo que hay.
    val propias = insulinas.filter { i -> (Insulina.HABITUALES_RAPIDAS + Insulina.HABITUALES_BASALES).none { it.nombre.equals(i.nombre, true) } }
    if (propias.isNotEmpty()) {
        Text(
            propias.joinToString(" · ") { it.nombre },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    OutlinedButton(onClick = onOtra, shape = RoundedCornerShape(12.dp), modifier = Modifier.heightIn(min = 48.dp)) { Text(T.guiaOtra) }
}

@Composable
private fun Pasos(titulo: String, pasos: List<String>) {
    Text(titulo, style = MaterialTheme.typography.headlineMedium)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        pasos.forEachIndexed { i, texto ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${i + 1}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Text(texto, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(top = 4.dp))
            }
        }
    }
}
