package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.engine.AccessibilityEvaluator
import com.example.domain.model.ElementoDef
import com.example.domain.model.EstadoConformidad
import com.example.domain.model.EvaluacionParametro
import com.example.domain.model.ParametroDef
import com.example.domain.model.Tipologia
import com.example.ui.theme.AmarilloBg
import com.example.ui.theme.AmarilloStroke
import com.example.ui.theme.AmarilloText
import com.example.ui.theme.RojoBg
import com.example.ui.theme.RojoStroke
import com.example.ui.theme.RojoText
import com.example.ui.theme.VerdeBg
import com.example.ui.theme.VerdeStroke
import com.example.ui.theme.VerdeText
import kotlin.math.roundToInt

@Composable
fun TipologiaSelector(
  selected: Tipologia,
  onSelect: (Tipologia) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Tipologia.entries.forEach { tipo ->
      val isSelected = tipo == selected
      FilterChip(
        selected = isSelected,
        onClick = { onSelect(tipo) },
        label = {
          Text(
            text = tipo.label,
            style = MaterialTheme.typography.labelLarge,
          )
        },
        modifier = Modifier.testTag("tipologia_${tipo.id}"),
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.secondary,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
          ),
      )
    }
  }
}

@Composable
fun ElementoStripSelector(
  elementos: List<ElementoDef>,
  selectedId: String,
  evaluaciones: List<EvaluacionParametro>,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    elementos.forEach { elem ->
      val isSelected = elem.id == selectedId
      val elemEvals = evaluaciones.filter { it.elementoId == elem.id }
      val elemEstado =
        when {
          elemEvals.any { it.estado == EstadoConformidad.ROJO } -> EstadoConformidad.ROJO
          elemEvals.any { it.estado == EstadoConformidad.AMARILLO } -> EstadoConformidad.AMARILLO
          else -> EstadoConformidad.VERDE
        }
      val dotColor =
        when (elemEstado) {
          EstadoConformidad.VERDE -> VerdeStroke
          EstadoConformidad.AMARILLO -> AmarilloStroke
          EstadoConformidad.ROJO -> RojoStroke
          EstadoConformidad.PENDIENTE -> MaterialTheme.colorScheme.outline
        }

      Surface(
        onClick = { onSelect(elem.id) },
        shape = RoundedCornerShape(12.dp),
        color =
          if (isSelected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.surface,
        border =
          androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
          ),
        modifier = Modifier.testTag("elemento_${elem.id}"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier.size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else dotColor)
          )
          Text(
            text = elem.nombre,
            style = MaterialTheme.typography.titleSmall,
            color =
              if (isSelected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
fun ParameterControlCard(
  parametro: ParametroDef,
  valorActual: String,
  evaluacion: EvaluacionParametro,
  modoTecnico: Boolean,
  onValorChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = parametro.label,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = evaluacion.valorDisplay,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      when (parametro) {
        is ParametroDef.Slider -> {
          val numericVal = valorActual.toFloatOrNull() ?: parametro.defaultValue
          val stepsCount =
            ((parametro.max - parametro.min) / parametro.step).roundToInt() - 1
          Slider(
            value = numericVal.coerceIn(parametro.min, parametro.max),
            onValueChange = { raw ->
              val snapped =
                ((raw - parametro.min) / parametro.step).roundToInt() * parametro.step +
                  parametro.min
              val clamped = snapped.coerceIn(parametro.min, parametro.max)
              onValorChange(AccessibilityEvaluator.formatNumber(clamped))
            },
            valueRange = parametro.min..parametro.max,
            steps = if (stepsCount > 0) stepsCount else 0,
            modifier = Modifier.fillMaxWidth().testTag("slider_${parametro.id}"),
            colors =
              SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
              ),
          )
        }
        is ParametroDef.Select -> {
          var expanded by remember { mutableStateOf(false) }
          val selectedOption =
            parametro.opciones.find { it.valor == valorActual } ?: parametro.opciones.first()

          Box(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.small)
                  .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                  .clickable { expanded = true }
                  .padding(horizontal = 12.dp, vertical = 12.dp)
                  .testTag("select_${parametro.id}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = selectedOption.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = "Seleccionar ${parametro.label}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            DropdownMenu(
              expanded = expanded,
              onDismissRequest = { expanded = false },
            ) {
              parametro.opciones.forEach { opcion ->
                DropdownMenuItem(
                  text = { Text(opcion.label, style = MaterialTheme.typography.bodyMedium) },
                  onClick = {
                    onValorChange(opcion.valor)
                    expanded = false
                  },
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Traffic-light compliance note
      val (bg, border, textColor, icon) =
        when (evaluacion.estado) {
          EstadoConformidad.VERDE ->
            QuadBanner(VerdeBg, VerdeStroke, VerdeText, Icons.Outlined.CheckCircle)
          EstadoConformidad.AMARILLO ->
            QuadBanner(AmarilloBg, AmarilloStroke, AmarilloText, Icons.Outlined.WarningAmber)
          else -> QuadBanner(RojoBg, RojoStroke, RojoText, Icons.Outlined.ErrorOutline)
        }

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = evaluacion.estado.label,
          tint = border,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = evaluacion.mensaje,
          style = MaterialTheme.typography.bodySmall,
          color = textColor,
        )
      }

      AnimatedVisibility(visible = modoTecnico && evaluacion.articulo.isNotBlank()) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(top = 8.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Outlined.Gavel,
            contentDescription = "Artículo técnico",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = evaluacion.articulo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

private data class QuadBanner(
  val bg: androidx.compose.ui.graphics.Color,
  val border: androidx.compose.ui.graphics.Color,
  val text: androidx.compose.ui.graphics.Color,
  val icon: androidx.compose.ui.graphics.vector.ImageVector,
)
