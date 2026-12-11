package com.example.domain.model

enum class Tipologia(val id: String, val label: String) {
  RESIDENCIAL("residencial", "Residencial"),
  DEPORTIVO("deportivo", "Deportivo"),
  CULTURAL("cultural", "Cultural"),
}

enum class EstadoConformidad(val label: String) {
  VERDE("Conforme"),
  AMARILLO("Aviso"),
  ROJO("No conforme"),
  PENDIENTE("Pendiente"),
}

data class RangoRegla(
  val min: Float,
  val max: Float,
  val min2: Float? = null,
  val max2: Float? = null,
) {
  fun contains(value: Float): Boolean {
    val inPrimary = value in min..max
    val inSecondary = min2 != null && max2 != null && value in min2..max2
    return inPrimary || inSecondary
  }
}

data class ReglasParametro(
  val verde: RangoRegla,
  val amarillo: RangoRegla,
  val rojo: RangoRegla,
)

data class OpcionParametro(
  val valor: String,
  val label: String,
  val estado: EstadoConformidad,
)

sealed class ParametroDef {
  abstract val id: String
  abstract val label: String
  abstract val nota: String
  abstract val articulo: String

  data class Slider(
    override val id: String,
    override val label: String,
    val unidad: String,
    val min: Float,
    val max: Float,
    val step: Float,
    val defaultValue: Float,
    override val nota: String,
    override val articulo: String,
    val reglas: ReglasParametro,
  ) : ParametroDef()

  data class Select(
    override val id: String,
    override val label: String,
    val opciones: List<OpcionParametro>,
    override val nota: String,
    override val articulo: String,
  ) : ParametroDef()
}

data class ElementoDef(
  val id: String,
  val nombre: String,
  val esComun: Boolean,
  val parametros: List<ParametroDef>,
)

data class ModificacionParametro(
  val reglas: ReglasParametro? = null,
  val nota: String? = null,
  val articulo: String? = null,
)

data class RegionCCAA(
  val id: String,
  val nombre: String,
  val grupo: String,
  val normativa: String,
  val descripcion: String,
  val cambios: Map<String, ModificacionParametro> = emptyMap(),
)

data class EslabonCadena(
  val id: String,
  val label: String,
  val critico: Boolean,
  val estado: EstadoConformidad = EstadoConformidad.PENDIENTE,
)

data class EvaluacionParametro(
  val elementoId: String,
  val elementoNombre: String,
  val parametroId: String,
  val parametroLabel: String,
  val valorDisplay: String,
  val estado: EstadoConformidad,
  val mensaje: String,
  val articulo: String,
)

data class IndiceAccesibilidad(
  val puntuacion: Int,
  val nivel: String,
  val estadoGeneral: EstadoConformidad,
  val verdes: Int,
  val amarillos: Int,
  val rojos: Int,
  val total: Int,
  val hayBarreraCritica: Boolean,
)
