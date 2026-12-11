package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.DoorFront
import androidx.compose.material.icons.outlined.Elevator
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Pool
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.Stadium
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Wc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.repository.SavedProject
import com.example.domain.model.EslabonCadena
import com.example.domain.model.EstadoConformidad
import com.example.domain.model.EvaluacionParametro
import com.example.domain.model.IndiceAccesibilidad
import com.example.domain.model.RegionCCAA
import com.example.ui.theme.AmarilloBg
import com.example.ui.theme.AmarilloStroke
import com.example.ui.theme.AmarilloText
import com.example.ui.theme.RojoBg
import com.example.ui.theme.RojoStroke
import com.example.ui.theme.RojoText
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.VerdeBg
import com.example.ui.theme.VerdeStroke
import com.example.ui.theme.VerdeText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AuditSummaryPanel(
  indice: IndiceAccesibilidad,
  evaluaciones: List<EvaluacionParametro>,
  onExportPdf: () -> Unit,
  onOpenSaveDialog: () -> Unit,
  onOpenProjectsDialog: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val animatedSweep by
    animateFloatAsState(
      targetValue = (indice.puntuacion / 100f) * 360f,
      animationSpec = tween(durationMillis = 500),
      label = "gauge_sweep",
    )

  val scoreColor =
    when {
      indice.puntuacion >= 70 -> VerdeStroke
      indice.puntuacion >= 50 -> AmarilloStroke
      else -> RojoStroke
    }

  val criticas = evaluaciones.filter { it.estado == EstadoConformidad.ROJO }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "Índice de Accesibilidad",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(14.dp))

        Box(
          modifier = Modifier.size(136.dp),
          contentAlignment = Alignment.Center,
        ) {
          val trackColor = MaterialTheme.colorScheme.outlineVariant
          Canvas(modifier = Modifier.size(136.dp)) {
            val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
              color = trackColor,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              style = stroke,
            )
            drawArc(
              color = scoreColor,
              startAngle = -90f,
              sweepAngle = animatedSweep,
              useCenter = false,
              style = stroke,
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${indice.puntuacion}",
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = scoreColor,
            )
            Text(
              text = "/ 100",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = indice.nivel,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = scoreColor,
          textAlign = TextAlign.Center,
        )
        Text(
          text =
            "${indice.total} parámetros evaluados" +
              if (indice.hayBarreraCritica) " · Barrera crítica" else "",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatPill(
            count = indice.verdes,
            label = "Conforme",
            bg = VerdeBg,
            textColor = VerdeText,
            modifier = Modifier.weight(1f),
          )
          StatPill(
            count = indice.amarillos,
            label = "Aviso",
            bg = AmarilloBg,
            textColor = AmarilloText,
            modifier = Modifier.weight(1f),
          )
          StatPill(
            count = indice.rojos,
            label = "No conf.",
            bg = RojoBg,
            textColor = RojoText,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
          text = "Acciones prioritarias",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (criticas.isEmpty()) {
          Text(
            text = "Sin barreras críticas detectadas en la configuración actual.",
            style = MaterialTheme.typography.bodyMedium,
            color = VerdeText,
          )
        } else {
          criticas.take(6).forEach { item ->
            Row(
              modifier = Modifier.padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = RojoStroke,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "${item.elementoNombre}: ${item.parametroLabel} (${item.valorDisplay})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Button(
        onClick = onExportPdf,
        modifier = Modifier.weight(1f).testTag("export_pdf_button"),
      ) {
        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("PDF Oficial")
      }
      OutlinedButton(
        onClick = onOpenSaveDialog,
        modifier = Modifier.weight(1f).testTag("save_project_button"),
      ) {
        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Guardar")
      }
    }

    OutlinedButton(
      onClick = onOpenProjectsDialog,
      modifier = Modifier.fillMaxWidth().testTag("load_projects_button"),
    ) {
      Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text("Mis proyectos guardados")
    }
  }
}

@Composable
private fun StatPill(
  count: Int,
  label: String,
  bg: androidx.compose.ui.graphics.Color,
  textColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.clip(RoundedCornerShape(10.dp)).background(bg).padding(vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = count.toString(),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = textColor,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
    )
  }
}

@Composable
fun AccessibilityChainCard(
  cadena: List<EslabonCadena>,
  region: RegionCCAA,
  onClickEslabon: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
          text = "Cadena de Accesibilidad",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Si un eslabón falla, todo el itinerario se rompe. Pulsa un eslabón evaluable para ajustarlo.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
        )

        cadena.forEachIndexed { idx, eslabon ->
          val (bg, border, textColor) =
            when (eslabon.estado) {
              EstadoConformidad.VERDE -> Triple(VerdeBg, VerdeStroke, VerdeText)
              EstadoConformidad.AMARILLO -> Triple(AmarilloBg, AmarilloStroke, AmarilloText)
              EstadoConformidad.ROJO -> Triple(RojoBg, RojoStroke, RojoText)
              EstadoConformidad.PENDIENTE ->
                Triple(
                  MaterialTheme.colorScheme.surfaceVariant,
                  MaterialTheme.colorScheme.outline,
                  SlateMuted,
                )
            }

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(bg)
                .border(1.5.dp, border, RoundedCornerShape(12.dp))
                .clickable { onClickEslabon(eslabon.id) }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("cadena_${eslabon.id}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = iconForEslabon(eslabon.id),
              contentDescription = eslabon.label,
              tint = textColor,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = eslabon.label,
                style = MaterialTheme.typography.titleSmall,
                color = textColor,
              )
              if (eslabon.critico) {
                Text(
                  text = "Eslabón crítico",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (eslabon.estado == EstadoConformidad.ROJO) RojoText else textColor,
                )
              }
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = border.copy(alpha = 0.16f),
            ) {
              Text(
                text = eslabon.estado.label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
          if (idx < cadena.lastIndex) {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }
    }

    // Normativa card
    Card(
      shape = MaterialTheme.shapes.medium,
      colors =
        CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          imageVector = Icons.Outlined.Info,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "Normativa aplicable · ${region.nombre}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text = region.normativa,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp),
          )
          Text(
            text = region.descripcion,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
      }
    }

    Text(
      text =
        "Aviso legal: Simulación orientativa basada en el CTE DB-SUA, RD 505/2007 y UNE 170001:2023. No sustituye la verificación técnica oficial.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
  }
}

private fun iconForEslabon(id: String): ImageVector =
  when (id) {
    "acera" -> Icons.Outlined.DirectionsWalk
    "entrada",
    "acceso" -> Icons.Outlined.DoorFront
    "ascensor" -> Icons.Outlined.Elevator
    "pasillo",
    "itinerario" -> Icons.Outlined.AccessibilityNew
    "vivienda" -> Icons.Outlined.Home
    "transporte" -> Icons.Outlined.DirectionsBus
    "parking" -> Icons.Outlined.LocalParking
    "taquilla" -> Icons.Outlined.SupportAgent
    "graderia" -> Icons.Outlined.Stadium
    "vestuario" -> Icons.Outlined.Pool
    "entorno" -> Icons.Outlined.LocationCity
    "senalizacion" -> Icons.Outlined.Speaker
    "servicios" -> Icons.Outlined.Wc
    else -> Icons.Outlined.Apartment
  }

@Composable
fun SaveProjectDialog(
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var nombre by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Guardar proyecto") },
    text = {
      Column {
        Text(
          text = "Guarda la configuración actual en tu dispositivo para recuperarla cuando quieras.",
          style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = nombre,
          onValueChange = { nombre = it },
          label = { Text("Nombre del proyecto") },
          placeholder = { Text("Ej. Centro Cultural Municipal") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("project_name_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onConfirm(nombre)
          onDismiss()
        },
        enabled = nombre.isNotBlank(),
        modifier = Modifier.testTag("confirm_save_project_button"),
      ) {
        Text("Guardar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}

@Composable
fun SavedProjectsDialog(
  projects: List<SavedProject>,
  onDismiss: () -> Unit,
  onLoad: (SavedProject) -> Unit,
  onDelete: (Long) -> Unit,
) {
  val fmt = remember { SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES")) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Mis proyectos guardados") },
    text = {
      if (projects.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Outlined.FolderOpen,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(36.dp),
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "No hay proyectos guardados todavía.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(280.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(projects, key = { it.id }) { proj ->
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = proj.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${proj.tipologia.label} · ${proj.puntuacion}/100 · ${fmt.format(Date(proj.createdAtMillis))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                TextButton(
                  onClick = {
                    onLoad(proj)
                    onDismiss()
                  },
                  modifier = Modifier.testTag("load_project_${proj.id}"),
                ) {
                  Text("Cargar")
                }
                IconButton(
                  onClick = { onDelete(proj.id) },
                  modifier = Modifier.testTag("delete_project_${proj.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Eliminar ${proj.nombre}",
                    tint = RojoStroke,
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Cerrar") }
    },
  )
}
