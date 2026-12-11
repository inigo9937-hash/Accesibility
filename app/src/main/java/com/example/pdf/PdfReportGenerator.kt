package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.domain.model.EstadoConformidad
import com.example.domain.model.EvaluacionParametro
import com.example.domain.model.IndiceAccesibilidad
import com.example.domain.model.RegionCCAA
import com.example.domain.model.Tipologia
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

  fun generateAndShare(
    context: Context,
    tipologia: Tipologia,
    region: RegionCCAA,
    indice: IndiceAccesibilidad,
    evaluaciones: List<EvaluacionParametro>,
  ): Result<File> {
    return runCatching {
      val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
      val fileName =
        "BarrerasZero_${tipologia.id}_${System.currentTimeMillis()}.pdf"
      val outFile = File(reportsDir, fileName)

      val document = PdfDocument()
      val pageWidth = 595
      val pageHeight = 842
      val margin = 40f

      var pageNumber = 1
      var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
      var canvas: Canvas = page.canvas
      var y = margin + 10f

      val titlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#1E40AF")
          textSize = 20f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      val h2Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#1E40AF")
          textSize = 14f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      val bodyPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#0F172A")
          textSize = 10f
        }
      val boldBodyPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#0F172A")
          textSize = 10f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      val mutedPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#64748B")
          textSize = 8.5f
        }
      val linePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#1E40AF")
          strokeWidth = 2f
        }
      val borderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#CBD5E1")
          strokeWidth = 0.8f
          style = Paint.Style.STROKE
        }

      fun nextPageIfNeeded(neededHeight: Float) {
        if (y + neededHeight > pageHeight - margin - 30f) {
          document.finishPage(page)
          pageNumber++
          page =
            document.startPage(
              PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            )
          canvas = page.canvas
          y = margin + 10f
        }
      }

      // Header
      canvas.drawText("Informe de Accesibilidad Universal", margin, y, titlePaint)
      y += 10f
      canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
      y += 20f

      val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "ES")).format(Date())
      canvas.drawText("Tipología: ${tipologia.label}   ·   Fecha: $fecha", margin, y, bodyPaint)
      y += 16f
      canvas.drawText("Ámbito: ${region.nombre}   ·   Normativa: ${region.normativa}", margin, y, bodyPaint)
      y += 22f

      // Score summary card
      val statusColorHex =
        when (indice.estadoGeneral) {
          EstadoConformidad.VERDE -> "#16A34A"
          EstadoConformidad.AMARILLO -> "#D97706"
          else -> "#DC2626"
        }
      val cardBg =
        Paint().apply {
          color = Color.parseColor("#F8FAFC")
          style = Paint.Style.FILL
        }
      val accentBar =
        Paint().apply {
          color = Color.parseColor(statusColorHex)
          style = Paint.Style.FILL
        }
      canvas.drawRect(margin, y, pageWidth - margin, y + 66f, cardBg)
      canvas.drawRect(margin, y, margin + 6f, y + 66f, accentBar)

      val scorePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor(statusColorHex)
          textSize = 26f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      canvas.drawText("${indice.puntuacion}/100", margin + 18f, y + 30f, scorePaint)
      canvas.drawText(indice.nivel, margin + 18f, y + 48f, boldBodyPaint)
      val critText =
        "${indice.total} parámetros evaluados (${indice.verdes} conformes, ${indice.amarillos} avisos, ${indice.rojos} no conformes)" +
          if (indice.hayBarreraCritica) " · BARRERA CRÍTICA" else ""
      canvas.drawText(critText, margin + 18f, y + 61f, mutedPaint)
      y += 86f

      // Table Header
      canvas.drawText("Detalle de Evaluaciones", margin, y, h2Paint)
      y += 12f
      val tableHeaderPaint =
        Paint().apply {
          color = Color.parseColor("#1E40AF")
          style = Paint.Style.FILL
        }
      val whiteText =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.WHITE
          textSize = 9.5f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      canvas.drawRect(margin, y, pageWidth - margin, y + 20f, tableHeaderPaint)
      canvas.drawText("Elemento", margin + 6f, y + 14f, whiteText)
      canvas.drawText("Parámetro", margin + 125f, y + 14f, whiteText)
      canvas.drawText("Valor", margin + 305f, y + 14f, whiteText)
      canvas.drawText("Estado", margin + 445f, y + 14f, whiteText)
      y += 20f

      for (eval in evaluaciones) {
        nextPageIfNeeded(22f)
        canvas.drawRect(margin, y, pageWidth - margin, y + 20f, borderPaint)
        canvas.drawText(eval.elementoNombre.take(18), margin + 6f, y + 13f, bodyPaint)
        canvas.drawText(eval.parametroLabel.take(28), margin + 125f, y + 13f, bodyPaint)
        canvas.drawText(eval.valorDisplay.take(22), margin + 305f, y + 13f, bodyPaint)

        val stPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color =
              when (eval.estado) {
                EstadoConformidad.VERDE -> Color.parseColor("#15803D")
                EstadoConformidad.AMARILLO -> Color.parseColor("#A16207")
                else -> Color.parseColor("#B91C1C")
              }
          }
        canvas.drawText(eval.estado.label.uppercase(), margin + 445f, y + 13f, stPaint)
        y += 20f
      }

      y += 18f
      nextPageIfNeeded(50f)
      canvas.drawText("Acciones Prioritarias", margin, y, h2Paint)
      y += 16f
      val criticas = evaluaciones.filter { it.estado == EstadoConformidad.ROJO }
      if (criticas.isEmpty()) {
        canvas.drawText("Sin barreras críticas detectadas en la configuración actual.", margin, y, bodyPaint)
        y += 16f
      } else {
        criticas.forEachIndexed { index, item ->
          nextPageIfNeeded(18f)
          canvas.drawText(
            "${index + 1}. ${item.elementoNombre}: ${item.parametroLabel} (${item.valorDisplay})",
            margin,
            y,
            bodyPaint,
          )
          y += 15f
        }
      }

      y += 20f
      nextPageIfNeeded(45f)
      canvas.drawLine(margin, y, pageWidth - margin, y, borderPaint)
      y += 12f
      canvas.drawText(
        "AVISO LEGAL: Simulación orientativa basada en ${region.normativa}. No sustituye la verificación",
        margin,
        y,
        mutedPaint,
      )
      y += 11f
      canvas.drawText(
        "profesional ni la normativa autonómica aplicable. Consulte a un técnico competente para informes oficiales.",
        margin,
        y,
        mutedPaint,
      )

      document.finishPage(page)
      FileOutputStream(outFile).use { document.writeTo(it) }
      document.close()

      val uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
      val shareIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "application/pdf"
          putExtra(Intent.EXTRA_STREAM, uri)
          putExtra(Intent.EXTRA_SUBJECT, "Informe Barreras Zero - ${tipologia.label}")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      val chooser =
        Intent.createChooser(shareIntent, "Exportar informe PDF oficial").apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(chooser)
      outFile
    }
  }
}
