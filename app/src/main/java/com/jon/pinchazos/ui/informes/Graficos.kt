package com.jon.pinchazos.ui.informes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jon.pinchazos.data.Pinchazo
import com.jon.pinchazos.data.TipoInsulina
import com.jon.pinchazos.dominio.DiaPinchazos
import com.jon.pinchazos.dominio.Formatos
import com.jon.pinchazos.dominio.Informes
import com.jon.pinchazos.dominio.ResumenFranja
import com.jon.pinchazos.dominio.TotalDia
import com.jon.pinchazos.textos.T
import com.jon.pinchazos.ui.comun.Movimiento
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.sqrt

/** El color de cada tipo de insulina: la rápida en el acento de la app y la basal en el color de apoyo. */
@Composable
fun colorDe(tipo: TipoInsulina): Color =
    if (tipo == TipoInsulina.RAPIDA) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary

@Composable
private fun colorSobre(tipo: TipoInsulina): Color =
    if (tipo == TipoInsulina.RAPIDA) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onTertiary

/** Un punto de color y su nombre: "● Rápida". */
@Composable
fun LeyendaTipo(tipo: TipoInsulina, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(colorDe(tipo)))
        Text(
            if (tipo == TipoInsulina.RAPIDA) T.tipoRapida else T.tipoBasal,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Barras horizontales de lo que se pone de media en cada pinchazo de cada franja del día, con las veces
 * que se ha pinchado. Una franja sin pinchazos queda vacía.
 */
@Composable
fun BarrasFranjas(franjas: List<ResumenFranja>, tipo: TipoInsulina) {
    val maximo = franjas.maxOfOrNull { it.media }?.takeIf { it > 0 } ?: 1.0
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        franjas.forEach { f ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.width(104.dp)) {
                    Text(f.franja.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        f.franja.rango,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    Modifier
                        .weight(1f)
                        .height(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                ) {
                    val fraccion = (f.media / maximo).toFloat()
                    if (fraccion > 0f) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraccion)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colorDe(tipo)),
                        )
                    }
                }
                Column(Modifier.width(92.dp), horizontalAlignment = Alignment.End) {
                    if (f.pinchazos == 0) {
                        Text("–", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text(
                            Formatos.unidades(f.media),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End,
                        )
                        Text(
                            T.veces(f.pinchazos),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Una fila por día con un eje de 0 a 24 h; cada pinchazo es un círculo en su hora, del color de su tipo
 * y con el tamaño según la dosis (dentro de su tipo: una basal de 30 u no hace diminutas las rápidas).
 */
@Composable
fun GraficoCuandoCuanto(
    dias: List<DiaPinchazos>,
    hoy: LocalDate,
    tipoDe: (Pinchazo) -> TipoInsulina,
    modifier: Modifier = Modifier,
) {
    val medidor = rememberTextMeasurer()
    val colores = MaterialTheme.colorScheme
    val estiloEje = MaterialTheme.typography.labelMedium.copy(color = colores.onSurfaceVariant)
    val estiloDia = MaterialTheme.typography.labelLarge.copy(color = colores.onSurface)
    val estiloDosis = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
    val colorRapida = colorDe(TipoInsulina.RAPIDA)
    val colorBasal = colorDe(TipoInsulina.BASAL)
    val sobreRapida = colorSobre(TipoInsulina.RAPIDA)
    val sobreBasal = colorSobre(TipoInsulina.BASAL)
    val zona = ZoneId.systemDefault()
    // El círculo más grande de cada tipo es su dosis más alta (12 u de rápida o 20 u de basal como poco).
    val todos = dias.flatMap { it.pinchazos }
    val maximoRapida = maxOf(12.0, todos.filter { tipoDe(it) == TipoInsulina.RAPIDA }.maxOfOrNull { it.dosis } ?: 0.0)
    val maximoBasal = maxOf(20.0, todos.filter { tipoDe(it) == TipoInsulina.BASAL }.maxOfOrNull { it.dosis } ?: 0.0)
    val alturaFila = 46.dp
    val alturaCabecera = 22.dp
    val descripcion = dias.joinToString(". ") { d ->
        "${Formatos.etiquetaDia(d.fecha, hoy)}: " + if (d.pinchazos.isEmpty()) {
            T.sinPinchazos
        } else {
            d.pinchazos.joinToString { T.unidadesALas(Formatos.unidades(it.dosis), Formatos.hora(it.timestamp, zona)) }
        }
    }

    Canvas(
        modifier
            .fillMaxWidth()
            .height(alturaCabecera + alturaFila * dias.size)
            .semantics { contentDescription = descripcion },
    ) {
        val anchoEtiqueta = 52.dp.toPx()
        val radioMin = 11.dp.toPx()
        val radioMax = 21.dp.toPx()
        val cabecera = alturaCabecera.toPx()
        val fila = alturaFila.toPx()
        val x0 = anchoEtiqueta + radioMax
        val anchoUtil = size.width - x0 - radioMax
        fun x(horas: Float) = x0 + horas / 24f * anchoUtil

        for (h in 0..24 step 6) {
            val xh = x(h.toFloat())
            drawLine(colores.outlineVariant, Offset(xh, cabecera), Offset(xh, size.height), strokeWidth = 1.dp.toPx())
            val t = medidor.measure("$h", estiloEje)
            drawText(t, topLeft = Offset(xh - t.size.width / 2f, 0f))
        }

        dias.forEachIndexed { i, dia ->
            val y = cabecera + fila * i + fila / 2f
            val etiqueta = medidor.measure(Formatos.etiquetaCorta(dia.fecha, hoy), estiloDia)
            drawText(etiqueta, topLeft = Offset(0f, y - etiqueta.size.height / 2f))
            drawLine(colores.outlineVariant, Offset(x(0f), y), Offset(x(24f), y), strokeWidth = 1.dp.toPx())

            val reales = dia.pinchazos.map { p ->
                val momento = Instant.ofEpochMilli(p.timestamp).atZone(zona)
                x(momento.hour + momento.minute / 60f)
            }
            val radios = dia.pinchazos.map {
                val maximo = if (tipoDe(it) == TipoInsulina.RAPIDA) maximoRapida else maximoBasal
                radioMin + (radioMax - radioMin) * sqrt((it.dosis / maximo).toFloat())
            }
            val centros = Informes.repartirSinSolapar(reales, radios, hueco = 3.dp.toPx(), maxX = size.width)

            // Punto en la hora exacta: se ve cuando el círculo ha tenido que apartarse.
            dia.pinchazos.forEachIndexed { j, p ->
                drawCircle(if (tipoDe(p) == TipoInsulina.RAPIDA) colorRapida else colorBasal, 3.dp.toPx(), Offset(reales[j], y))
            }
            dia.pinchazos.forEachIndexed { j, p ->
                val rapida = tipoDe(p) == TipoInsulina.RAPIDA
                val centro = Offset(centros[j], y)
                drawCircle(colores.surfaceContainerLowest, radios[j] + 2.dp.toPx(), centro)
                drawCircle(if (rapida) colorRapida else colorBasal, radios[j], centro)
                val t = medidor.measure(Formatos.numero(p.dosis), estiloDosis.copy(color = if (rapida) sobreRapida else sobreBasal))
                drawText(t, topLeft = Offset(centro.x - t.size.width / 2f, centro.y - t.size.height / 2f))
            }
        }
    }
}

/**
 * Una barra por día con lo que se ha puesto: la basal abajo y la rápida encima. Una raya discontinua marca
 * la media del periodo. Las barras crecen una sola vez, al enseñarse el gráfico.
 */
@Composable
fun GraficoTotales(totales: List<TotalDia>, hoy: LocalDate, media: Double, modifier: Modifier = Modifier) {
    val medidor = rememberTextMeasurer()
    val colores = MaterialTheme.colorScheme
    val estiloEje = MaterialTheme.typography.labelMedium.copy(color = colores.onSurfaceVariant)
    val colorRapida = colorDe(TipoInsulina.RAPIDA)
    val colorBasal = colorDe(TipoInsulina.BASAL)
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progreso.animateTo(1f, tween(450, easing = Movimiento.Salida)) }
    val maximo = maxOf(1.0, totales.maxOfOrNull { it.total } ?: 0.0)
    val altura = 140.dp
    val alturaEje = 20.dp
    val descripcion = totales.joinToString(". ") { "${Formatos.etiquetaCorta(it.fecha, hoy)}: ${Formatos.unidades(it.total)}" }

    Canvas(
        modifier
            .fillMaxWidth()
            .height(altura + alturaEje)
            .semantics { contentDescription = descripcion },
    ) {
        val n = totales.size
        val hueco = 3.dp.toPx()
        val ancho = (size.width - hueco * (n - 1)) / n
        val base = altura.toPx()
        val util = base - 14.dp.toPx() // deja sitio arriba para que no toque el borde

        drawLine(colores.outlineVariant, Offset(0f, base), Offset(size.width, base), strokeWidth = 1.dp.toPx())
        totales.forEachIndexed { i, dia ->
            val izquierda = i * (ancho + hueco)
            val altoBasal = (dia.basal / maximo).toFloat() * util * progreso.value
            val altoRapida = (dia.rapida / maximo).toFloat() * util * progreso.value
            val esquina = CornerRadius(minOf(3.dp.toPx(), ancho / 2))
            if (altoBasal > 0f) {
                drawRoundRect(colorBasal, Offset(izquierda, base - altoBasal), Size(ancho, altoBasal), esquina)
            }
            if (altoRapida > 0f) {
                drawRoundRect(colorRapida, Offset(izquierda, base - altoBasal - altoRapida), Size(ancho, altoRapida), esquina)
            }
        }
        if (media > 0) {
            val ym = base - (media / maximo).toFloat() * util
            drawLine(
                colores.onSurface.copy(alpha = 0.55f),
                Offset(0f, ym),
                Offset(size.width, ym),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            )
        }

        // Primera y última fecha, a los lados del eje.
        val primera = medidor.measure(Formatos.etiquetaCorta(totales.first().fecha, hoy), estiloEje)
        val ultima = medidor.measure(Formatos.etiquetaCorta(totales.last().fecha, hoy), estiloEje)
        drawText(primera, topLeft = Offset(0f, base + 4.dp.toPx()))
        drawText(ultima, topLeft = Offset(size.width - ultima.size.width, base + 4.dp.toPx()))
    }
}

/** Una raya de color con dos tramos proporcionales (rápida y basal) para ver de un vistazo el reparto. */
@Composable
fun BarraProporcion(rapida: Double, basal: Double, modifier: Modifier = Modifier) {
    val total = rapida + basal
    if (total <= 0) return
    Row(modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
        if (rapida > 0) Box(Modifier.weight(rapida.toFloat()).fillMaxHeight().background(colorDe(TipoInsulina.RAPIDA)))
        if (basal > 0) Box(Modifier.weight(basal.toFloat()).fillMaxHeight().background(colorDe(TipoInsulina.BASAL)))
    }
}

/** Un círculo, relleno o con borde, para marcar un día de la basal. */
@Composable
fun Marca(relleno: Color?, borde: Color?, tamano: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(tamano.dp)
            .clip(CircleShape)
            .then(if (relleno != null) Modifier.background(relleno) else Modifier)
            .then(if (borde != null) Modifier.border(2.dp, borde, CircleShape) else Modifier),
    )
}
