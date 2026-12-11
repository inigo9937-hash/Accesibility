package com.example.domain.engine

import com.example.domain.data.AccessibilityCatalog
import com.example.domain.model.ElementoDef
import com.example.domain.model.EslabonCadena
import com.example.domain.model.EstadoConformidad
import com.example.domain.model.EvaluacionParametro
import com.example.domain.model.IndiceAccesibilidad
import com.example.domain.model.ParametroDef
import com.example.domain.model.RegionCCAA
import com.example.domain.model.Tipologia
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

object AccessibilityEvaluator {

  fun valorActual(parametro: ParametroDef, valores: Map<String, String>): String {
    val key = parametro.id
    val stored = valores[key]
    if (stored != null) return stored
    return when (parametro) {
      is ParametroDef.Slider -> formatNumber(parametro.defaultValue)
      is ParametroDef.Select -> parametro.opciones.first().valor
    }
  }

  fun formatNumber(value: Float): String {
    return if (value % 1f == 0f) {
      value.toInt().toString()
    } else {
      String.format(Locale.US, "%.1f", value)
    }
  }

  fun evaluarParametro(
    tipologia: Tipologia,
    elemento: ElementoDef,
    parametro: ParametroDef,
    region: RegionCCAA,
    valores: Map<String, String>,
  ): EvaluacionParametro {
    val rawValor = valorActual(parametro, valores)
    val claveComun = "comun.${elemento.id}.${parametro.id}"
    val claveTipologia = "${tipologia.id}.${elemento.id}.${parametro.id}"
    val mod = region.cambios[claveComun] ?: region.cambios[claveTipologia]

    val nota = mod?.nota ?: parametro.nota
    val articulo = mod?.articulo ?: parametro.articulo

    return when (parametro) {
      is ParametroDef.Select -> {
        val opcion = parametro.opciones.find { it.valor == rawValor } ?: parametro.opciones.first()
        EvaluacionParametro(
          elementoId = elemento.id,
          elementoNombre = elemento.nombre,
          parametroId = parametro.id,
          parametroLabel = parametro.label,
          valorDisplay = opcion.label,
          estado = opcion.estado,
          mensaje = nota,
          articulo = articulo,
        )
      }
      is ParametroDef.Slider -> {
        val numeric = rawValor.toFloatOrNull() ?: parametro.defaultValue
        val reglas = mod?.reglas ?: parametro.reglas
        val estado =
          when {
            reglas.verde.contains(numeric) -> EstadoConformidad.VERDE
            reglas.amarillo.contains(numeric) -> EstadoConformidad.AMARILLO
            else -> EstadoConformidad.ROJO
          }
        val display =
          if (parametro.unidad == "1:X") {
            "1:${formatNumber(numeric)}"
          } else {
            "${formatNumber(numeric)} ${parametro.unidad}"
          }
        EvaluacionParametro(
          elementoId = elemento.id,
          elementoNombre = elemento.nombre,
          parametroId = parametro.id,
          parametroLabel = parametro.label,
          valorDisplay = display,
          estado = estado,
          mensaje = nota,
          articulo = articulo,
        )
      }
    }
  }

  fun evaluarTodo(
    tipologia: Tipologia,
    region: RegionCCAA,
    valores: Map<String, String>,
  ): List<EvaluacionParametro> {
    val elementos = AccessibilityCatalog.getElementos(tipologia)
    return elementos.flatMap { elemento ->
      elemento.parametros.map { param ->
        evaluarParametro(tipologia, elemento, param, region, valores)
      }
    }
  }

  fun calcularIndice(evaluaciones: List<EvaluacionParametro>): IndiceAccesibilidad {
    val verdes = evaluaciones.count { it.estado == EstadoConformidad.VERDE }
    val amarillos = evaluaciones.count { it.estado == EstadoConformidad.AMARILLO }
    val rojos = evaluaciones.count { it.estado == EstadoConformidad.ROJO }
    val total = evaluaciones.size

    val puntos = verdes * 100f + amarillos * 50f
    val puntuacionBase = if (total > 0) (puntos / total).roundToInt() else 0

    val hayBarreraCritica =
      evaluaciones.any {
        it.estado == EstadoConformidad.ROJO &&
          it.elementoId in setOf("rampa", "puerta", "ascensor", "entrada", "acceso")
      }
    val puntuacionFinal = if (hayBarreraCritica) min(puntuacionBase, 49) else puntuacionBase

    val (nivel, estadoGeneral) =
      when {
        puntuacionFinal >= 90 -> "Excelente · Accesible" to EstadoConformidad.VERDE
        puntuacionFinal >= 70 -> "Bueno · Ajustes menores" to EstadoConformidad.VERDE
        puntuacionFinal >= 50 -> "Aceptable · Requiere mejoras" to EstadoConformidad.AMARILLO
        puntuacionFinal >= 30 -> "Deficiente · Barreras críticas" to EstadoConformidad.ROJO
        else -> "Inaccesible · Reforma urgente" to EstadoConformidad.ROJO
      }

    return IndiceAccesibilidad(
      puntuacion = puntuacionFinal,
      nivel = nivel,
      estadoGeneral = estadoGeneral,
      verdes = verdes,
      amarillos = amarillos,
      rojos = rojos,
      total = total,
      hayBarreraCritica = hayBarreraCritica,
    )
  }

  fun calcularCadena(
    tipologia: Tipologia,
    evaluaciones: List<EvaluacionParametro>,
  ): List<EslabonCadena> {
    val base = AccessibilityCatalog.getCadenaBase(tipologia)
    return base.map { eslabon ->
      val relacionadas =
        evaluaciones.filter { eval ->
          when (eslabon.id) {
            "entrada",
            "acceso" -> eval.elementoId == "puerta"
            "ascensor" -> eval.elementoId == "ascensor"
            "pasillo",
            "itinerario" -> eval.elementoId == "itinerario"
            "graderia" -> eval.elementoId == "graderia"
            "vestuario" -> eval.elementoId == "vestuario"
            "senalizacion" -> eval.elementoId == "senalizacion"
            "parking" -> eval.elementoId == "aparcamiento"
            "taquilla" -> eval.elementoId == "mostrador"
            "vivienda" -> eval.elementoId in setOf("aseo", "cocina", "dormitorio")
            "servicios" -> eval.elementoId == "mostrador"
            else -> false
          }
        }

      val estado =
        when {
          relacionadas.isEmpty() -> EstadoConformidad.PENDIENTE
          relacionadas.any { it.estado == EstadoConformidad.ROJO } -> EstadoConformidad.ROJO
          relacionadas.any { it.estado == EstadoConformidad.AMARILLO } ->
            EstadoConformidad.AMARILLO
          else -> EstadoConformidad.VERDE
        }

      eslabon.copy(estado = estado)
    }
  }
}
