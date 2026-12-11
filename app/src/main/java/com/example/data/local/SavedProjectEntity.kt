package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_projects")
data class SavedProjectEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val nombre: String,
  val tipologiaId: String,
  val elementoActivoId: String,
  val ccaaId: String,
  val modoTecnico: Boolean,
  val valoresJson: String,
  val puntuacion: Int,
  val createdAtMillis: Long = System.currentTimeMillis(),
)
