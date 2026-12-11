package com.example.data.repository

import com.example.data.local.SavedProjectDao
import com.example.data.local.SavedProjectEntity
import com.example.domain.model.Tipologia
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

data class SavedProject(
  val id: Long,
  val nombre: String,
  val tipologia: Tipologia,
  val elementoActivoId: String,
  val ccaaId: String,
  val modoTecnico: Boolean,
  val valores: Map<String, String>,
  val puntuacion: Int,
  val createdAtMillis: Long,
)

class ProjectRepository(private val dao: SavedProjectDao) {

  val projects: Flow<List<SavedProject>> =
    dao.getAllProjects().map { entities -> entities.map { it.toDomain() } }

  suspend fun saveProject(
    nombre: String,
    tipologia: Tipologia,
    elementoActivoId: String,
    ccaaId: String,
    modoTecnico: Boolean,
    valores: Map<String, String>,
    puntuacion: Int,
  ) {
    val json = JSONObject()
    valores.forEach { (k, v) -> json.put(k, v) }
    dao.insertProject(
      SavedProjectEntity(
        nombre = nombre.trim(),
        tipologiaId = tipologia.id,
        elementoActivoId = elementoActivoId,
        ccaaId = ccaaId,
        modoTecnico = modoTecnico,
        valoresJson = json.toString(),
        puntuacion = puntuacion,
      )
    )
  }

  suspend fun deleteProject(id: Long) {
    dao.deleteProjectById(id)
  }

  private fun SavedProjectEntity.toDomain(): SavedProject {
    val map = mutableMapOf<String, String>()
    runCatching {
      val obj = JSONObject(valoresJson)
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        map[k] = obj.optString(k, "")
      }
    }
    val tip = Tipologia.entries.find { it.id == tipologiaId } ?: Tipologia.RESIDENCIAL
    return SavedProject(
      id = id,
      nombre = nombre,
      tipologia = tip,
      elementoActivoId = elementoActivoId,
      ccaaId = ccaaId,
      modoTecnico = modoTecnico,
      valores = map,
      puntuacion = puntuacion,
      createdAtMillis = createdAtMillis,
    )
  }
}
