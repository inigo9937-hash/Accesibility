package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.model.EstadoConformidad
import com.example.ui.theme.AmarilloStroke
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.RojoStroke
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.VerdeStroke
import kotlin.math.min

@Composable
fun TechnicalDiagramView(
  elementoId: String,
  elementoNombre: String,
  valores: Map<String, String>,
  overallEstado: EstadoConformidad,
  modifier: Modifier = Modifier,
) {
  val bgColor = MaterialTheme.colorScheme.surfaceVariant
  val borderColor = MaterialTheme.colorScheme.outline
  val inkColor = MaterialTheme.colorScheme.onSurface
  val mutedInk = MaterialTheme.colorScheme.onSurfaceVariant
  val badgeColor =
    when (overallEstado) {
      EstadoConformidad.VERDE -> VerdeStroke
      EstadoConformidad.AMARILLO -> AmarilloStroke
      EstadoConformidad.ROJO -> RojoStroke
      EstadoConformidad.PENDIENTE -> SlateMuted
    }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.size(10.dp).clip(CircleShape).background(badgeColor)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Plano técnico · $elementoNombre",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.weight(1f))
      Text(
        text = overallEstado.label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = badgeColor,
      )
    }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(210.dp)
          .clip(MaterialTheme.shapes.medium)
          .background(bgColor)
          .border(1.dp, borderColor, MaterialTheme.shapes.medium)
          .semantics {
            contentDescription = "Diagrama técnico interactivo de $elementoNombre"
          }
    ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        drawBlueprintGrid(borderColor.copy(alpha = 0.35f))

        when (elementoId) {
          "rampa" -> drawRampa(valores, inkColor, mutedInk)
          "puerta" -> drawPuerta(valores, inkColor, mutedInk)
          "ascensor" -> drawAscensor(valores, inkColor, mutedInk)
          "itinerario" -> drawItinerario(valores, inkColor, mutedInk)
          "aseo" -> drawAseo(valores, inkColor, mutedInk)
          "cocina" -> drawCocina(valores, inkColor, mutedInk)
          "dormitorio" -> drawDormitorio(valores, inkColor, mutedInk)
          "graderia" -> drawGraderia(valores, inkColor, mutedInk)
          "vestuario" -> drawVestuario(valores, inkColor, mutedInk)
          "piscina" -> drawPiscina(valores, inkColor, mutedInk)
          "aparcamiento" -> drawAparcamiento(valores, inkColor, mutedInk)
          "exhibicion" -> drawExhibicion(valores, inkColor, mutedInk)
          "senalizacion" -> drawSenalizacion(valores, inkColor, mutedInk)
          "espectaculos" -> drawEspectaculos(valores, inkColor, mutedInk)
          "mostrador" -> drawMostrador(valores, inkColor, mutedInk)
        }
      }
    }
  }
}

private fun DrawScope.drawBlueprintGrid(gridColor: Color) {
  val step = size.width / 16f
  var x = 0f
  while (x <= size.width) {
    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.7f)
    x += step
  }
  var y = 0f
  while (y <= size.height) {
    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7f)
    y += step
  }
}

private fun DrawScope.drawLabel(
  text: String,
  x: Float,
  y: Float,
  color: Color,
  sizeSp: Float = 26f,
  bold: Boolean = false,
  align: Paint.Align = Paint.Align.CENTER,
) {
  drawContext.canvas.nativeCanvas.drawText(
    text,
    x,
    y,
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      this.color = color.toArgb()
      textSize = sizeSp
      textAlign = align
      if (bold) typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    },
  )
}

private fun DrawScope.drawWheelchairIcon(
  cx: Float,
  cy: Float,
  scale: Float,
  color: Color,
) {
  drawCircle(color, radius = 5f * scale, center = Offset(cx + 2f * scale, cy - 16f * scale))
  drawLine(
    color = color,
    start = Offset(cx + 2f * scale, cy - 10f * scale),
    end = Offset(cx + 2f * scale, cy),
    strokeWidth = 3f * scale,
  )
  drawLine(
    color = color,
    start = Offset(cx + 2f * scale, cy),
    end = Offset(cx + 12f * scale, cy),
    strokeWidth = 3f * scale,
  )
  drawLine(
    color = color,
    start = Offset(cx + 12f * scale, cy),
    end = Offset(cx + 15f * scale, cy + 10f * scale),
    strokeWidth = 2.5f * scale,
  )
  drawCircle(
    color = color,
    radius = 8f * scale,
    center = Offset(cx, cy + 4f * scale),
    style = Stroke(width = 2.5f * scale),
  )
}

private fun DrawScope.drawRampa(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val ratio = valores["pendiente"]?.toFloatOrNull() ?: 12f
  val ancho = valores["ancho"]?.toFloatOrNull() ?: 120f
  val pasamanos = valores["pasamanos"] ?: "doble"
  val color =
    when {
      ratio >= 12f -> VerdeStroke
      ratio >= 10f -> AmarilloStroke
      else -> RojoStroke
    }

  val baseY = size.height * 0.80f
  val startX = size.width * 0.10f
  val rise = size.height * 0.30f
  val maxRun = size.width * 0.78f
  val run = min(maxRun, (ratio / 20f) * maxRun + size.width * 0.14f)

  // Ground line
  drawLine(muted, Offset(size.width * 0.04f, baseY), Offset(size.width * 0.96f, baseY), 3f)

  // Ramp wedge
  val rampPath =
    Path().apply {
      moveTo(startX, baseY)
      lineTo(startX + run, baseY - rise)
      lineTo(startX + run, baseY)
      close()
    }
  drawPath(rampPath, color = color.copy(alpha = 0.25f))
  drawPath(rampPath, color = color, style = Stroke(width = 4f))

  // Handrails
  if (pasamanos != "ninguno") {
    val railOffset = size.height * 0.14f
    drawLine(
      ink,
      Offset(startX, baseY - railOffset),
      Offset(startX + run, baseY - rise - railOffset),
      strokeWidth = 4f,
    )
    if (pasamanos == "doble") {
      val lowRailOffset = size.height * 0.08f
      drawLine(
        ink,
        Offset(startX, baseY - lowRailOffset),
        Offset(startX + run, baseY - rise - lowRailOffset),
        strokeWidth = 2.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)),
      )
    }
  }

  drawWheelchairIcon(startX + run - 36f, baseY - rise - 22f, scale = 1.2f, color = ink)
  drawLabel(
    "Pendiente 1:${ratio.toInt()}  ·  Ancho ${ancho.toInt()} cm",
    size.width / 2f,
    size.height * 0.14f,
    ink,
    sizeSp = 30f,
    bold = true,
  )
}

private fun DrawScope.drawPuerta(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val ancho = valores["ancho_libre"]?.toFloatOrNull() ?: 90f
  val maniobra = valores["maniobra"]?.toFloatOrNull() ?: 60f
  val manija = valores["manija"] ?: "palanca"
  val color =
    when {
      ancho >= 90f -> VerdeStroke
      ancho >= 80f -> AmarilloStroke
      else -> RojoStroke
    }

  val wallX = size.width * 0.34f
  val topY = size.height * 0.18f
  val leafLen = min(size.height * 0.65f, (ancho / 150f) * size.height * 0.72f)
  val maniobraW = min(size.width * 0.22f, (maniobra / 80f) * size.width * 0.20f)

  // Maneuver zone
  drawRect(
    color = CobaltBright.copy(alpha = 0.14f),
    topLeft = Offset(wallX - maniobraW - 14f, topY),
    size = Size(maniobraW, size.height * 0.70f),
  )
  drawLabel(
    "${maniobra.toInt()} cm",
    wallX - maniobraW / 2f - 14f,
    size.height * 0.54f,
    muted,
    sizeSp = 22f,
  )

  // Wall jamb
  drawRect(muted, topLeft = Offset(wallX - 14f, topY), size = Size(14f, size.height * 0.70f))

  // Door leaf open 90 deg
  drawRect(color, topLeft = Offset(wallX, topY), size = Size(leafLen, 10f))
  drawRect(ink, topLeft = Offset(wallX, topY), size = Size(leafLen, 10f), style = Stroke(2f))

  // Swing arc
  drawArc(
    color = color,
    startAngle = 0f,
    sweepAngle = 90f,
    useCenter = false,
    topLeft = Offset(wallX - leafLen, topY - leafLen + 10f),
    size = Size(leafLen * 2f, leafLen * 2f),
    style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
  )

  // Handle
  when (manija) {
    "palanca" ->
      drawRect(ink, Offset(wallX + leafLen - 22f, topY + 2f), Size(18f, 6f))
    "pulsador" ->
      drawCircle(VerdeStroke, radius = 8f, center = Offset(wallX + leafLen - 16f, topY + 5f))
    else ->
      drawCircle(RojoStroke, radius = 7f, center = Offset(wallX + leafLen - 14f, topY + 5f))
  }

  drawLabel(
    "Paso libre ${ancho.toInt()} cm · Manija $manija",
    size.width * 0.55f,
    size.height * 0.11f,
    ink,
    sizeSp = 28f,
    bold = true,
  )
}

private fun DrawScope.drawAscensor(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val cabina = valores["cabina"] ?: "110x140"
  val puertaAsc = valores["puerta_asc"]?.toFloatOrNull() ?: 80f
  val (wCm, dCm, color, label) =
    when (cabina) {
      "110x140" -> Quad(110f, 140f, VerdeStroke, "110 × 140 cm · Giro 360°")
      "100x125" -> Quad(100f, 125f, AmarilloStroke, "100 × 125 cm · Limitado")
      else -> Quad(80f, 100f, RojoStroke, "< 100 × 125 cm · Insuficiente")
    }

  val scale = size.height * 0.0044f
  val boxW = wCm * scale
  val boxH = dCm * scale
  val left = (size.width - boxW) / 2f
  val top = size.height * 0.22f

  drawRect(
    color = color.copy(alpha = 0.14f),
    topLeft = Offset(left, top),
    size = Size(boxW, boxH),
  )
  drawRect(
    color = ink,
    topLeft = Offset(left, top),
    size = Size(boxW, boxH),
    style = Stroke(width = 4f),
  )

  // Door opening
  val doorW = min(boxW * 0.85f, puertaAsc * scale)
  drawLine(
    color = color,
    start = Offset(size.width / 2f - doorW / 2f, top + boxH),
    end = Offset(size.width / 2f + doorW / 2f, top + boxH),
    strokeWidth = 8f,
  )

  // 150 cm turning circle reference
  val turnRadius = (75f * scale)
  drawCircle(
    color = CobaltBright,
    radius = turnRadius,
    center = Offset(size.width / 2f, top + boxH / 2f),
    style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))),
  )
  drawLabel("Ø 150 cm", size.width / 2f, top + boxH / 2f + 7f, CobaltBright, sizeSp = 22f, bold = true)
  drawLabel(label, size.width / 2f, size.height * 0.13f, ink, sizeSp = 28f, bold = true)
  drawLabel(
    "Puerta ${puertaAsc.toInt()} cm",
    size.width / 2f,
    top + boxH + 26f,
    muted,
    sizeSp = 22f,
  )
}

private fun DrawScope.drawItinerario(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val ancho = valores["ancho_pasillo"]?.toFloatOrNull() ?: 120f
  val giro = valores["giro"]?.toFloatOrNull() ?: 150f
  val colorAncho =
    when {
      ancho >= 120f -> VerdeStroke
      ancho >= 100f -> AmarilloStroke
      else -> RojoStroke
    }
  val colorGiro =
    when {
      giro >= 150f -> VerdeStroke
      giro >= 120f -> AmarilloStroke
      else -> RojoStroke
    }

  val corridorH = min(size.height * 0.56f, (ancho / 200f) * size.height * 0.62f)
  val topY = (size.height - corridorH) / 2f + 10f

  drawRect(
    color = colorAncho.copy(alpha = 0.15f),
    topLeft = Offset(size.width * 0.08f, topY),
    size = Size(size.width * 0.84f, corridorH),
  )
  drawLine(muted, Offset(size.width * 0.08f, topY), Offset(size.width * 0.92f, topY), 5f)
  drawLine(
    muted,
    Offset(size.width * 0.08f, topY + corridorH),
    Offset(size.width * 0.92f, topY + corridorH),
    5f,
  )

  val turnR = min(corridorH * 0.55f, (giro / 200f) * size.height * 0.32f)
  drawCircle(
    color = colorGiro,
    radius = turnR,
    center = Offset(size.width * 0.56f, topY + corridorH / 2f),
    style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))),
  )
  drawLabel(
    "Ø ${giro.toInt()} cm",
    size.width * 0.56f,
    topY + corridorH / 2f + 7f,
    colorGiro,
    sizeSp = 22f,
    bold = true,
  )
  drawLabel(
    "Pasillo ${ancho.toInt()} cm · Giro ${giro.toInt()} cm",
    size.width / 2f,
    size.height * 0.13f,
    ink,
    sizeSp = 27f,
    bold = true,
  )
}

private fun DrawScope.drawAseo(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val giro = valores["espacio_giro"]?.toFloatOrNull() ?: 150f
  val lateral = valores["inodoro_lateral"]?.toFloatOrNull() ?: 80f
  val colorG =
    when {
      giro >= 150f -> VerdeStroke
      giro >= 120f -> AmarilloStroke
      else -> RojoStroke
    }
  val colorL =
    when {
      lateral >= 80f -> VerdeStroke
      lateral >= 60f -> AmarilloStroke
      else -> RojoStroke
    }

  val left = size.width * 0.10f
  val top = size.height * 0.20f
  val roomW = size.width * 0.80f
  val roomH = size.height * 0.68f

  drawRect(ink, Offset(left, top), Size(roomW, roomH), style = Stroke(4f))

  // Toilet
  val wcW = roomW * 0.14f
  val wcH = roomH * 0.34f
  drawRect(SlateBorder, Offset(left + 16f, top + roomH - wcH - 8f), Size(wcW, wcH))
  drawRect(ink, Offset(left + 16f, top + roomH - wcH - 8f), Size(wcW, wcH), style = Stroke(2f))

  // Lateral transfer zone
  val latW = min(roomW * 0.34f, (lateral / 100f) * roomW * 0.30f)
  drawRect(
    color = colorL.copy(alpha = 0.25f),
    topLeft = Offset(left + 16f + wcW, top + roomH - wcH - 8f),
    size = Size(latW, wcH),
  )
  drawRect(
    color = colorL,
    topLeft = Offset(left + 16f + wcW, top + roomH - wcH - 8f),
    size = Size(latW, wcH),
    style = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
  )
  drawLabel(
    "${lateral.toInt()} cm",
    left + 16f + wcW + latW / 2f,
    top + roomH - wcH / 2f,
    ink,
    sizeSp = 21f,
    bold = true,
  )

  // Turning circle
  val r = min(roomH * 0.42f, (giro / 200f) * roomH * 0.48f)
  drawCircle(
    color = colorG,
    radius = r,
    center = Offset(left + roomW * 0.72f, top + roomH * 0.48f),
    style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))),
  )
  drawLabel(
    "Ø ${giro.toInt()} cm",
    left + roomW * 0.72f,
    top + roomH * 0.48f + 7f,
    colorG,
    sizeSp = 22f,
    bold = true,
  )
  drawLabel(
    "Planta aseo · Transf. ${lateral.toInt()} cm · Giro ${giro.toInt()} cm",
    size.width / 2f,
    size.height * 0.12f,
    ink,
    sizeSp = 25f,
    bold = true,
  )
}

private fun DrawScope.drawCocina(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val encimera = valores["encimera"]?.toFloatOrNull() ?: 85f
  val espacio = valores["espacio"]?.toFloatOrNull() ?: 70f
  val colorE =
    when {
      encimera <= 85f -> VerdeStroke
      encimera <= 90f -> AmarilloStroke
      else -> RojoStroke
    }
  val colorS =
    when {
      espacio >= 70f -> VerdeStroke
      espacio >= 60f -> AmarilloStroke
      else -> RojoStroke
    }

  val floorY = size.height * 0.84f
  drawLine(muted, Offset(size.width * 0.08f, floorY), Offset(size.width * 0.92f, floorY), 3f)

  val cabinetW = size.width * 0.46f
  val cabinetH = min(size.height * 0.60f, (encimera / 100f) * size.height * 0.62f)
  val left = (size.width - cabinetW) / 2f

  drawRect(SlateBorder.copy(alpha = 0.4f), Offset(left, floorY - cabinetH), Size(cabinetW, cabinetH))
  drawRect(ink, Offset(left, floorY - cabinetH), Size(cabinetW, cabinetH), style = Stroke(3f))

  // Countertop
  drawRect(colorE, Offset(left - 8f, floorY - cabinetH - 10f), Size(cabinetW + 16f, 12f))

  // Knee clearance
  val kneeH = min(cabinetH - 14f, (espacio / 100f) * size.height * 0.62f)
  val kneeW = cabinetW * 0.66f
  val kneeLeft = (size.width - kneeW) / 2f
  drawRect(colorS.copy(alpha = 0.28f), Offset(kneeLeft, floorY - kneeH), Size(kneeW, kneeH))
  drawRect(
    colorS,
    Offset(kneeLeft, floorY - kneeH),
    Size(kneeW, kneeH),
    style = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
  )

  drawLabel(
    "Encimera ${encimera.toInt()} cm",
    left + cabinetW + 12f,
    floorY - cabinetH / 2f,
    colorE,
    sizeSp = 22f,
    bold = true,
    align = Paint.Align.LEFT,
  )
  drawLabel(
    "Hueco ${espacio.toInt()} cm",
    size.width / 2f,
    floorY - kneeH / 2f + 6f,
    ink,
    sizeSp = 22f,
    bold = true,
  )
  drawLabel(
    "Cocina adaptable · Alzado frontal",
    size.width / 2f,
    size.height * 0.13f,
    ink,
    sizeSp = 27f,
    bold = true,
  )
}

private fun DrawScope.drawDormitorio(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val cama = valores["espacio_cama"]?.toFloatOrNull() ?: 90f
  val puerta = valores["ancho_puerta"]?.toFloatOrNull() ?: 90f
  val colorC =
    when {
      cama >= 90f -> VerdeStroke
      cama >= 70f -> AmarilloStroke
      else -> RojoStroke
    }
  val left = size.width * 0.15f
  val top = size.height * 0.22f
  val w = size.width * 0.70f
  val h = size.height * 0.65f
  drawRect(ink, Offset(left, top), Size(w, h), style = Stroke(3.5f))
  // Bed
  drawRoundRect(
    SlateBorder,
    Offset(left + 14f, top + 16f),
    Size(w * 0.45f, h * 0.56f),
    CornerRadius(8f, 8f),
  )
  drawLabel("Cama", left + 14f + w * 0.225f, top + 16f + h * 0.30f, ink, sizeSp = 22f)
  // Lateral clearance
  val latW = min(w * 0.42f, (cama / 120f) * w * 0.42f)
  drawRect(
    colorC.copy(alpha = 0.25f),
    Offset(left + 14f + w * 0.45f, top + 16f),
    Size(latW, h * 0.56f),
  )
  drawLabel(
    "${cama.toInt()} cm",
    left + 14f + w * 0.45f + latW / 2f,
    top + 16f + h * 0.30f,
    colorC,
    sizeSp = 22f,
    bold = true,
  )
  drawLabel(
    "Dormitorio · Puerta ${puerta.toInt()} cm · Lateral ${cama.toInt()} cm",
    size.width / 2f,
    size.height * 0.13f,
    ink,
    sizeSp = 25f,
    bold = true,
  )
}

private fun DrawScope.drawGraderia(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val espacio = valores["espacio"] ?: "90x140"
  val (color, label) =
    when (espacio) {
      "90x140" -> VerdeStroke to "90 × 140 cm · Con acompañante"
      "90x90" -> AmarilloStroke to "90 × 90 cm · Solo silla"
      else -> RojoStroke to "Espacio insuficiente"
    }

  // Pitch
  drawRect(
    VerdeStroke.copy(alpha = 0.18f),
    Offset(size.width * 0.06f, size.height * 0.78f),
    Size(size.width * 0.88f, size.height * 0.16f),
  )
  drawLabel("Terreno de juego", size.width / 2f, size.height * 0.88f, VerdeStroke, sizeSp = 22f)

  // Tiers
  for (i in 0..3) {
    val tierY = size.height * (0.64f - i * 0.11f)
    drawRect(
      SlateBorder.copy(alpha = 0.6f),
      Offset(size.width * (0.10f + i * 0.04f), tierY),
      Size(size.width * (0.80f - i * 0.08f), size.height * 0.08f),
    )
  }

  // PMR bay
  val bayW = size.width * 0.26f
  val bayH = size.height * 0.25f
  val bayLeft = (size.width - bayW) / 2f
  val bayTop = size.height * 0.34f
  drawRect(color.copy(alpha = 0.30f), Offset(bayLeft, bayTop), Size(bayW, bayH))
  drawRect(color, Offset(bayLeft, bayTop), Size(bayW, bayH), style = Stroke(3f))
  drawWheelchairIcon(bayLeft + bayW * 0.35f, bayTop + bayH * 0.56f, scale = 1.0f, color = ink)

  if (espacio == "90x140") {
    drawCircle(ink, radius = 8f, center = Offset(bayLeft + bayW * 0.72f, bayTop + bayH * 0.35f))
    drawRect(
      ink,
      Offset(bayLeft + bayW * 0.66f, bayTop + bayH * 0.45f),
      Size(18f, 26f),
    )
  }
  drawLabel(label, size.width / 2f, size.height * 0.14f, ink, sizeSp = 27f, bold = true)
}

private fun DrawScope.drawVestuario(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val banco = valores["banco"]?.toFloatOrNull() ?: 80f
  val taquillas = valores["taquillas"]?.toFloatOrNull() ?: 105f
  val colorB =
    when {
      banco >= 80f -> VerdeStroke
      banco >= 60f -> AmarilloStroke
      else -> RojoStroke
    }
  val floorY = size.height * 0.82f
  drawLine(muted, Offset(size.width * 0.08f, floorY), Offset(size.width * 0.92f, floorY), 3f)

  // Bench
  drawRect(
    SlateBorder,
    Offset(size.width * 0.14f, floorY - size.height * 0.22f),
    Size(size.width * 0.24f, size.height * 0.22f),
  )
  drawLabel("Banco", size.width * 0.26f, floorY - size.height * 0.08f, ink, sizeSp = 21f)

  // Lateral space
  val latW = min(size.width * 0.30f, (banco / 120f) * size.width * 0.30f)
  drawRect(
    colorB.copy(alpha = 0.25f),
    Offset(size.width * 0.38f, floorY - size.height * 0.22f),
    Size(latW, size.height * 0.22f),
  )
  drawLabel(
    "${banco.toInt()} cm",
    size.width * 0.38f + latW / 2f,
    floorY - size.height * 0.08f,
    colorB,
    sizeSp = 21f,
    bold = true,
  )

  // Locker height
  val lockH = min(size.height * 0.56f, (taquillas / 180f) * size.height * 0.56f)
  drawRect(
    CobaltBright.copy(alpha = 0.22f),
    Offset(size.width * 0.72f, floorY - lockH),
    Size(size.width * 0.16f, lockH),
  )
  drawRect(
    ink,
    Offset(size.width * 0.72f, floorY - lockH),
    Size(size.width * 0.16f, lockH),
    style = Stroke(2.5f),
  )
  drawLabel(
    "Vestuario · Banco ${banco.toInt()} cm · Taquilla ${taquillas.toInt()} cm",
    size.width / 2f,
    size.height * 0.14f,
    ink,
    sizeSp = 24f,
    bold = true,
  )
}

private fun DrawScope.drawPiscina(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val acceso = valores["acceso"] ?: "cero"
  val color = if (acceso == "escalera") RojoStroke else VerdeStroke
  // Basin
  drawRect(
    CobaltBright.copy(alpha = 0.20f),
    Offset(size.width * 0.18f, size.height * 0.44f),
    Size(size.width * 0.72f, size.height * 0.40f),
  )
  drawRect(
    ink,
    Offset(size.width * 0.18f, size.height * 0.44f),
    Size(size.width * 0.72f, size.height * 0.40f),
    style = Stroke(3f),
  )
  when (acceso) {
    "cero",
    "rampa" -> {
      val path =
        Path().apply {
          moveTo(size.width * 0.18f, size.height * 0.44f)
          lineTo(size.width * 0.46f, size.height * 0.74f)
          lineTo(size.width * 0.18f, size.height * 0.74f)
          close()
        }
      drawPath(path, color.copy(alpha = 0.35f))
      drawLine(
        color,
        Offset(size.width * 0.18f, size.height * 0.44f),
        Offset(size.width * 0.46f, size.height * 0.74f),
        5f,
      )
    }
    "grua" -> {
      drawLine(
        color,
        Offset(size.width * 0.20f, size.height * 0.44f),
        Offset(size.width * 0.20f, size.height * 0.24f),
        6f,
      )
      drawLine(
        color,
        Offset(size.width * 0.20f, size.height * 0.24f),
        Offset(size.width * 0.36f, size.height * 0.30f),
        5f,
      )
    }
    else -> {
      drawLine(
        RojoStroke,
        Offset(size.width * 0.22f, size.height * 0.36f),
        Offset(size.width * 0.22f, size.height * 0.74f),
        5f,
      )
    }
  }
  drawLabel(
    "Acceso piscina: $acceso",
    size.width / 2f,
    size.height * 0.14f,
    ink,
    sizeSp = 27f,
    bold = true,
  )
}

private fun DrawScope.drawAparcamiento(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val dims = valores["dimensiones"] ?: "350x500"
  val plazas = valores["plazas"]?.toFloatOrNull() ?: 4f
  val color =
    when (dims) {
      "350x500" -> VerdeStroke
      "350x450" -> AmarilloStroke
      else -> RojoStroke
    }
  val left = size.width * 0.22f
  val top = size.height * 0.24f
  val bayW = size.width * 0.34f
  val bayH = size.height * 0.60f
  val stripeW = if (dims == "350x500") size.width * 0.22f else size.width * 0.14f

  drawRect(CobaltBright.copy(alpha = 0.16f), Offset(left, top), Size(bayW, bayH))
  drawRect(ink, Offset(left, top), Size(bayW, bayH), style = Stroke(3f))

  // Transfer hatched zone
  drawRect(color.copy(alpha = 0.25f), Offset(left + bayW, top), Size(stripeW, bayH))
  drawRect(
    color,
    Offset(left + bayW, top),
    Size(stripeW, bayH),
    style = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
  )
  drawWheelchairIcon(left + bayW / 2f, top + bayH / 2f, scale = 1.2f, color = CobaltBright)
  drawLabel(
    "Plaza $dims · ${String.format("%.1f", plazas)}% PMR",
    size.width / 2f,
    size.height * 0.14f,
    ink,
    sizeSp = 27f,
    bold = true,
  )
}

private fun DrawScope.drawExhibicion(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val altura = valores["altura"]?.toFloatOrNull() ?: 110f
  val color =
    when {
      altura <= 120f -> VerdeStroke
      altura <= 135f -> AmarilloStroke
      else -> RojoStroke
    }
  val floorY = size.height * 0.84f
  drawLine(muted, Offset(size.width * 0.08f, floorY), Offset(size.width * 0.92f, floorY), 3f)

  val caseH = min(size.height * 0.64f, (altura / 180f) * size.height * 0.68f)
  val caseW = size.width * 0.26f
  val caseLeft = size.width * 0.52f
  drawRect(SlateBorder.copy(alpha = 0.5f), Offset(caseLeft, floorY - caseH), Size(caseW, caseH))
  drawRect(ink, Offset(caseLeft, floorY - caseH), Size(caseW, caseH), style = Stroke(3f))
  drawCircle(
    color = color.copy(alpha = 0.7f),
    radius = 22f,
    center = Offset(caseLeft + caseW / 2f, floorY - caseH / 2f),
  )

  // 120 cm reference line
  val maxY = floorY - (120f / 180f) * size.height * 0.68f
  drawLine(
    VerdeStroke,
    Offset(size.width * 0.42f, maxY),
    Offset(size.width * 0.88f, maxY),
    strokeWidth = 2.5f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
  )
  drawLabel("120 cm máx", size.width * 0.86f, maxY - 8f, VerdeStroke, sizeSp = 20f, align = Paint.Align.RIGHT)
  drawWheelchairIcon(size.width * 0.28f, floorY - 26f, scale = 1.2f, color = ink)
  drawLabel(
    "Vitrina ${altura.toInt()} cm",
    size.width / 2f,
    size.height * 0.14f,
    ink,
    sizeSp = 28f,
    bold = true,
  )
}

private fun DrawScope.drawSenalizacion(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val mapa = valores["mapa_tactil"] ?: "disponible"
  val bucle = valores["bucle"] ?: "senalizado"
  val c1 = if (mapa == "disponible") VerdeStroke else if (mapa == "no") RojoStroke else AmarilloStroke
  val c2 = if (bucle == "senalizado") VerdeStroke else if (bucle == "no") RojoStroke else AmarilloStroke

  drawRoundRect(
    c1.copy(alpha = 0.18f),
    Offset(size.width * 0.12f, size.height * 0.28f),
    Size(size.width * 0.34f, size.height * 0.48f),
    CornerRadius(12f, 12f),
  )
  drawRoundRect(
    c1,
    Offset(size.width * 0.12f, size.height * 0.28f),
    Size(size.width * 0.34f, size.height * 0.48f),
    CornerRadius(12f, 12f),
    style = Stroke(3f),
  )
  drawLabel("Mapa Táctil", size.width * 0.29f, size.height * 0.50f, ink, sizeSp = 23f, bold = true)
  drawLabel("Braille", size.width * 0.29f, size.height * 0.62f, muted, sizeSp = 20f)

  drawRoundRect(
    c2.copy(alpha = 0.18f),
    Offset(size.width * 0.54f, size.height * 0.28f),
    Size(size.width * 0.34f, size.height * 0.48f),
    CornerRadius(12f, 12f),
  )
  drawRoundRect(
    c2,
    Offset(size.width * 0.54f, size.height * 0.28f),
    Size(size.width * 0.34f, size.height * 0.48f),
    CornerRadius(12f, 12f),
    style = Stroke(3f),
  )
  drawLabel("Bucle", size.width * 0.71f, size.height * 0.50f, ink, sizeSp = 23f, bold = true)
  drawLabel("Magnético", size.width * 0.71f, size.height * 0.62f, muted, sizeSp = 20f)
  drawLabel("Señalización accesible", size.width / 2f, size.height * 0.15f, ink, sizeSp = 27f, bold = true)
}

private fun DrawScope.drawEspectaculos(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val plazas = valores["plazas_espectaculos"]?.toFloatOrNull() ?: 1f
  val color =
    when {
      plazas >= 1f -> VerdeStroke
      plazas >= 0.5f -> AmarilloStroke
      else -> RojoStroke
    }
  // Stage
  drawRect(
    CobaltBright.copy(alpha = 0.22f),
    Offset(size.width * 0.14f, size.height * 0.72f),
    Size(size.width * 0.72f, size.height * 0.18f),
  )
  drawLabel("Escenario / Pantalla", size.width / 2f, size.height * 0.83f, ink, sizeSp = 22f, bold = true)
  // Rows
  for (i in 0..2) {
    val y = size.height * (0.28f + i * 0.13f)
    drawRect(
      SlateBorder,
      Offset(size.width * 0.18f, y),
      Size(size.width * 0.64f, size.height * 0.08f),
    )
  }
  drawCircle(color, radius = 16f, center = Offset(size.width * 0.24f, size.height * 0.58f))
  drawCircle(color, radius = 16f, center = Offset(size.width * 0.76f, size.height * 0.58f))
  drawLabel(
    "Sala espectáculos · ${String.format("%.1f", plazas)}% PMR",
    size.width / 2f,
    size.height * 0.15f,
    ink,
    sizeSp = 27f,
    bold = true,
  )
}

private fun DrawScope.drawMostrador(
  valores: Map<String, String>,
  ink: Color,
  muted: Color,
) {
  val altura = valores["altura_mostrador"]?.toFloatOrNull() ?: 80f
  val doble = valores["doble_altura"] ?: "si"
  val color =
    when {
      altura <= 80f -> VerdeStroke
      altura <= 90f -> AmarilloStroke
      else -> RojoStroke
    }
  val floorY = size.height * 0.84f
  drawLine(muted, Offset(size.width * 0.08f, floorY), Offset(size.width * 0.92f, floorY), 3f)

  val lowH = min(size.height * 0.54f, (altura / 120f) * size.height * 0.58f)
  drawRect(color.copy(alpha = 0.28f), Offset(size.width * 0.24f, floorY - lowH), Size(size.width * 0.26f, lowH))
  drawRect(ink, Offset(size.width * 0.24f, floorY - lowH), Size(size.width * 0.26f, lowH), style = Stroke(3f))
  if (doble == "si" || doble == "solo_alto") {
    val highH = size.height * 0.52f
    drawRect(
      SlateBorder,
      Offset(size.width * 0.50f, floorY - highH),
      Size(size.width * 0.26f, highH),
    )
    drawRect(
      ink,
      Offset(size.width * 0.50f, floorY - highH),
      Size(size.width * 0.26f, highH),
      style = Stroke(3f),
    )
  }
  drawLabel(
    "Mostrador ${altura.toInt()} cm · $doble",
    size.width / 2f,
    size.height * 0.14f,
    ink,
    sizeSp = 27f,
    bold = true,
  )
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
