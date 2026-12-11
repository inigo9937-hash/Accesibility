package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.repository.ProjectRepository
import com.example.data.repository.SavedProject
import com.example.domain.data.AccessibilityCatalog
import com.example.domain.engine.AccessibilityEvaluator
import com.example.domain.model.ElementoDef
import com.example.domain.model.EslabonCadena
import com.example.domain.model.EvaluacionParametro
import com.example.domain.model.IndiceAccesibilidad
import com.example.domain.model.RegionCCAA
import com.example.domain.model.Tipologia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
  SIMULADOR("Simulador"),
  CADENA("Cadena"),
  AUDITORIA("Auditoría"),
}

data class SimulatorUiState(
  val tipologia: Tipologia = Tipologia.RESIDENCIAL,
  val elementoActivoId: String = "rampa",
  val ccaaId: String = "estatal",
  val modoTecnico: Boolean = false,
  val valores: Map<String, String> = emptyMap(),
  val selectedTab: AppTab = AppTab.SIMULADOR,
  val savedProjects: List<SavedProject> = emptyList(),
  val statusMessage: String? = null,
) {
  val region: RegionCCAA
    get() = AccessibilityCatalog.getRegion(ccaaId)

  val elementos: List<ElementoDef>
    get() = AccessibilityCatalog.getElementos(tipologia)

  val elementoActivo: ElementoDef
    get() = elementos.find { it.id == elementoActivoId } ?: elementos.first()

  val evaluaciones: List<EvaluacionParametro>
    get() = AccessibilityEvaluator.evaluarTodo(tipologia, region, valores)

  val indice: IndiceAccesibilidad
    get() = AccessibilityEvaluator.calcularIndice(evaluaciones)

  val cadena: List<EslabonCadena>
    get() = AccessibilityEvaluator.calcularCadena(tipologia, evaluaciones)
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val repository =
    ProjectRepository(AppDatabase.getInstance(application).savedProjectDao())

  private val _state = MutableStateFlow(SimulatorUiState())

  val uiState: StateFlow<SimulatorUiState> =
    combine(_state, repository.projects) { state, projects ->
        state.copy(savedProjects = projects)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SimulatorUiState(),
      )

  fun selectTab(tab: AppTab) {
    _state.update { it.copy(selectedTab = tab) }
  }

  fun selectTipologia(tipologia: Tipologia) {
    val firstElemento = AccessibilityCatalog.getElementos(tipologia).first().id
    _state.update {
      it.copy(
        tipologia = tipologia,
        elementoActivoId = firstElemento,
        valores = emptyMap(),
      )
    }
  }

  fun selectElemento(elementoId: String) {
    _state.update { it.copy(elementoActivoId = elementoId) }
  }

  fun jumpToElementoFromChain(eslabonId: String) {
    val targetId =
      when (eslabonId) {
        "entrada",
        "acceso" -> "puerta"
        "ascensor" -> "ascensor"
        "pasillo",
        "itinerario" -> "itinerario"
        "graderia" -> "graderia"
        "vestuario" -> "vestuario"
        "senalizacion" -> "senalizacion"
        "parking" -> "aparcamiento"
        "taquilla",
        "servicios" -> "mostrador"
        "vivienda" -> "aseo"
        else -> null
      }
    if (targetId != null) {
      _state.update {
        it.copy(
          elementoActivoId = targetId,
          selectedTab = AppTab.SIMULADOR,
        )
      }
    }
  }

  fun selectRegion(ccaaId: String) {
    _state.update { it.copy(ccaaId = ccaaId) }
  }

  fun toggleModoTecnico(enabled: Boolean) {
    _state.update { it.copy(modoTecnico = enabled) }
  }

  fun updateValor(paramId: String, valor: String) {
    _state.update { current ->
      current.copy(valores = current.valores + (paramId to valor))
    }
  }

  fun resetValores() {
    _state.update { it.copy(valores = emptyMap(), statusMessage = "Valores restablecidos") }
  }

  fun saveProject(nombre: String) {
    val cleanName = nombre.trim()
    if (cleanName.isEmpty()) return
    val current = uiState.value
    viewModelScope.launch {
      repository.saveProject(
        nombre = cleanName,
        tipologia = current.tipologia,
        elementoActivoId = current.elementoActivoId,
        ccaaId = current.ccaaId,
        modoTecnico = current.modoTecnico,
        valores = current.valores,
        puntuacion = current.indice.puntuacion,
      )
      _state.update { it.copy(statusMessage = "Proyecto \"$cleanName\" guardado") }
    }
  }

  fun loadProject(project: SavedProject) {
    _state.update {
      it.copy(
        tipologia = project.tipologia,
        elementoActivoId = project.elementoActivoId,
        ccaaId = project.ccaaId,
        modoTecnico = project.modoTecnico,
        valores = project.valores,
        selectedTab = AppTab.SIMULADOR,
        statusMessage = "Proyecto \"${project.nombre}\" cargado",
      )
    }
  }

  fun deleteProject(id: Long) {
    viewModelScope.launch {
      repository.deleteProject(id)
      _state.update { it.copy(statusMessage = "Proyecto eliminado") }
    }
  }

  fun showMessage(msg: String) {
    _state.update { it.copy(statusMessage = msg) }
  }

  fun clearMessage() {
    _state.update { it.copy(statusMessage = null) }
  }
}
