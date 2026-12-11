package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.data.AccessibilityCatalog
import com.example.domain.engine.AccessibilityEvaluator
import com.example.domain.model.EstadoConformidad
import com.example.pdf.PdfReportGenerator
import com.example.ui.components.AccessibilityChainCard
import com.example.ui.components.AuditSummaryPanel
import com.example.ui.components.ElementoStripSelector
import com.example.ui.components.ParameterControlCard
import com.example.ui.components.SaveProjectDialog
import com.example.ui.components.SavedProjectsDialog
import com.example.ui.components.TechnicalDiagramView
import com.example.ui.components.TipologiaSelector
import com.example.ui.theme.AmarilloStroke
import com.example.ui.theme.RojoStroke
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.VerdeStroke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarrerasZeroApp(viewModel: MainViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  var showSaveDialog by remember { mutableStateOf(false) }
  var showProjectsDialog by remember { mutableStateOf(false) }
  var regionMenuExpanded by remember { mutableStateOf(false) }

  LaunchedEffect(state.statusMessage) {
    val msg = state.statusMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessage()
    }
  }

  val exportPdfAction = {
    val result =
      PdfReportGenerator.generateAndShare(
        context = context,
        tipologia = state.tipologia,
        region = state.region,
        indice = state.indice,
        evaluaciones = state.evaluaciones,
      )
    result.onFailure {
      viewModel.showMessage("No se pudo generar el PDF: ${it.localizedMessage ?: "error"}")
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 840.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = SlateNavy,
              titleContentColor = Color.White,
              actionIconContentColor = Color.White,
            ),
          title = {
            Column {
              Text(
                text = "Barreras Zero",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
              )
              Text(
                text = "${state.region.nombre} · ${state.indice.puntuacion}/100",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
              )
            }
          },
          actions = {
            // CCAA selector
            Box {
              Surface(
                onClick = { regionMenuExpanded = true },
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF334155),
                modifier = Modifier.testTag("ccaa_selector_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = "Comunidad Autónoma",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = state.region.nombre.take(10),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                  )
                }
              }
              DropdownMenu(
                expanded = regionMenuExpanded,
                onDismissRequest = { regionMenuExpanded = false },
              ) {
                AccessibilityCatalog.regionesCCAA.forEach { region ->
                  DropdownMenuItem(
                    text = {
                      Column {
                        Text(region.nombre, fontWeight = FontWeight.SemiBold)
                        Text(
                          text = region.grupo,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    },
                    onClick = {
                      viewModel.selectRegion(region.id)
                      regionMenuExpanded = false
                    },
                    modifier = Modifier.testTag("ccaa_${region.id}"),
                  )
                }
              }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Modo Técnico toggle
            FilterChip(
              selected = state.modoTecnico,
              onClick = { viewModel.toggleModoTecnico(!state.modoTecnico) },
              label = { Text("Técnico", style = MaterialTheme.typography.labelSmall) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.Science,
                  contentDescription = "Modo Técnico",
                  modifier = Modifier.size(16.dp),
                )
              },
              modifier = Modifier.testTag("modo_tecnico_chip"),
              colors =
                FilterChipDefaults.filterChipColors(
                  containerColor = Color(0xFF334155),
                  labelColor = Color.White,
                  iconColor = Color.White,
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = Color.White,
                  selectedLeadingIconColor = Color.White,
                ),
              border = null,
            )

            IconButton(
              onClick = { viewModel.resetValores() },
              modifier = Modifier.testTag("reset_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = "Restablecer valores",
                tint = Color.White,
              )
            }
          },
        )
      },
      bottomBar = {
        if (!isExpanded) {
          NavigationBar(windowInsets = WindowInsets.navigationBars) {
            NavigationBarItem(
              selected = state.selectedTab == AppTab.SIMULADOR,
              onClick = { viewModel.selectTab(AppTab.SIMULADOR) },
              icon = { Icon(Icons.Outlined.Tune, contentDescription = "Simulador") },
              label = { Text("Simulador") },
              modifier = Modifier.testTag("nav_simulador"),
            )
            NavigationBarItem(
              selected = state.selectedTab == AppTab.CADENA,
              onClick = { viewModel.selectTab(AppTab.CADENA) },
              icon = { Icon(Icons.Outlined.Link, contentDescription = "Cadena") },
              label = { Text("Cadena") },
              modifier = Modifier.testTag("nav_cadena"),
            )
            NavigationBarItem(
              selected = state.selectedTab == AppTab.AUDITORIA,
              onClick = { viewModel.selectTab(AppTab.AUDITORIA) },
              icon = { Icon(Icons.Outlined.Assessment, contentDescription = "Auditoría") },
              label = { Text("Auditoría (${state.indice.puntuacion})") },
              modifier = Modifier.testTag("nav_auditoria"),
            )
          }
        }
      },
    ) { innerPadding ->
      if (isExpanded) {
        // Tablet / Expanded 2-pane layout
        Row(
          modifier =
            Modifier.fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .padding(innerPadding)
              .padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          SimulatorColumn(
            state = state,
            viewModel = viewModel,
            modifier = Modifier.weight(1.4f),
          )
          LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            item {
              AuditSummaryPanel(
                indice = state.indice,
                evaluaciones = state.evaluaciones,
                onExportPdf = { exportPdfAction() },
                onOpenSaveDialog = { showSaveDialog = true },
                onOpenProjectsDialog = { showProjectsDialog = true },
              )
            }
            item {
              AccessibilityChainCard(
                cadena = state.cadena,
                region = state.region,
                onClickEslabon = { viewModel.jumpToElementoFromChain(it) },
              )
            }
          }
        }
      } else {
        // Mobile compact layout
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .padding(innerPadding)
        ) {
          when (state.selectedTab) {
            AppTab.SIMULADOR ->
              SimulatorColumn(
                state = state,
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
              )
            AppTab.CADENA ->
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                item {
                  TipologiaSelector(
                    selected = state.tipologia,
                    onSelect = { viewModel.selectTipologia(it) },
                  )
                }
                item {
                  AccessibilityChainCard(
                    cadena = state.cadena,
                    region = state.region,
                    onClickEslabon = { viewModel.jumpToElementoFromChain(it) },
                  )
                }
              }
            AppTab.AUDITORIA ->
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                item {
                  AuditSummaryPanel(
                    indice = state.indice,
                    evaluaciones = state.evaluaciones,
                    onExportPdf = { exportPdfAction() },
                    onOpenSaveDialog = { showSaveDialog = true },
                    onOpenProjectsDialog = { showProjectsDialog = true },
                  )
                }
              }
          }
        }
      }
    }
  }

  if (showSaveDialog) {
    SaveProjectDialog(
      onDismiss = { showSaveDialog = false },
      onConfirm = { viewModel.saveProject(it) },
    )
  }

  if (showProjectsDialog) {
    SavedProjectsDialog(
      projects = state.savedProjects,
      onDismiss = { showProjectsDialog = false },
      onLoad = { viewModel.loadProject(it) },
      onDelete = { viewModel.deleteProject(it) },
    )
  }
}

@Composable
private fun SimulatorColumn(
  state: SimulatorUiState,
  viewModel: MainViewModel,
  modifier: Modifier = Modifier,
) {
  val activeElement = state.elementoActivo
  val elementEvals = state.evaluaciones.filter { it.elementoId == activeElement.id }
  val overallEstado =
    when {
      elementEvals.any { it.estado == EstadoConformidad.ROJO } -> EstadoConformidad.ROJO
      elementEvals.any { it.estado == EstadoConformidad.AMARILLO } -> EstadoConformidad.AMARILLO
      else -> EstadoConformidad.VERDE
    }

  val scoreBadgeColor =
    when {
      state.indice.puntuacion >= 70 -> VerdeStroke
      state.indice.puntuacion >= 50 -> AmarilloStroke
      else -> RojoStroke
    }

  LazyColumn(
    modifier = modifier,
    contentPadding = PaddingValues(vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        TipologiaSelector(
          selected = state.tipologia,
          onSelect = { viewModel.selectTipologia(it) },
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          onClick = { viewModel.selectTab(AppTab.AUDITORIA) },
          shape = RoundedCornerShape(10.dp),
          color = scoreBadgeColor.copy(alpha = 0.14f),
        ) {
          Text(
            text = "${state.indice.puntuacion}/100",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = scoreBadgeColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    }

    item {
      ElementoStripSelector(
        elementos = state.elementos,
        selectedId = activeElement.id,
        evaluaciones = state.evaluaciones,
        onSelect = { viewModel.selectElemento(it) },
      )
    }

    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      ) {
        TechnicalDiagramView(
          elementoId = activeElement.id,
          elementoNombre = activeElement.nombre,
          valores = state.valores,
          overallEstado = overallEstado,
          modifier = Modifier.padding(14.dp),
        )
      }
    }

    items(activeElement.parametros, key = { "${activeElement.id}_${it.id}" }) { param ->
      val valorActual = AccessibilityEvaluator.valorActual(param, state.valores)
      val evaluacion =
        AccessibilityEvaluator.evaluarParametro(
          tipologia = state.tipologia,
          elemento = activeElement,
          parametro = param,
          region = state.region,
          valores = state.valores,
        )
      ParameterControlCard(
        parametro = param,
        valorActual = valorActual,
        evaluacion = evaluacion,
        modoTecnico = state.modoTecnico,
        onValorChange = { newVal -> viewModel.updateValor(param.id, newVal) },
      )
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}
