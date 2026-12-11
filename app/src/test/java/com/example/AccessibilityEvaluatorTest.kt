package com.example

import com.example.domain.data.AccessibilityCatalog
import com.example.domain.engine.AccessibilityEvaluator
import com.example.domain.model.EstadoConformidad
import com.example.domain.model.Tipologia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityEvaluatorTest {

  @Test
  fun defaultResidencialValuesScore100OnEstatal() {
    val region = AccessibilityCatalog.getRegion("estatal")
    val evals = AccessibilityEvaluator.evaluarTodo(Tipologia.RESIDENCIAL, region, emptyMap())
    val index = AccessibilityEvaluator.calcularIndice(evals)
    assertEquals(100, index.puntuacion)
    assertEquals(0, index.rojos)
  }

  @Test
  fun criticalBarrierCapsScoreAt49() {
    val region = AccessibilityCatalog.getRegion("estatal")
    val evals =
      AccessibilityEvaluator.evaluarTodo(
        Tipologia.RESIDENCIAL,
        region,
        mapOf("ancho_libre" to "70"),
      )
    val index = AccessibilityEvaluator.calcularIndice(evals)
    assertTrue(index.hayBarreraCritica)
    assertTrue(index.puntuacion <= 49)
  }

  @Test
  fun paisVascoOverrideMarks120cmRampaAsRojo() {
    val paisVasco = AccessibilityCatalog.getRegion("paisvasco")
    val rampa = AccessibilityCatalog.elementosComunes.first { it.id == "rampa" }
    val anchoParam = rampa.parametros.first { it.id == "ancho" }
    val eval =
      AccessibilityEvaluator.evaluarParametro(
        tipologia = Tipologia.RESIDENCIAL,
        elemento = rampa,
        parametro = anchoParam,
        region = paisVasco,
        valores = mapOf("ancho" to "120"),
      )
    assertEquals(EstadoConformidad.ROJO, eval.estado)
  }
}
