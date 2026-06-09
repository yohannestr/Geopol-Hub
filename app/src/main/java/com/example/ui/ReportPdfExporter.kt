package com.example.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.data.GeospatialReport
import com.example.data.SecurityAssessment
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportPdfExporter {
    fun exportReport(
        context: Context,
        assessment: SecurityAssessment?,
        reports: List<GeospatialReport>
    ): File? {
        val pdfDocument = PdfDocument()
        
        // A4 page size in points: 595 width x 842 height
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        
        // Create precise paint instances
        val fillPaint = Paint()
        val borderPaint = Paint().apply {
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            isAntiAlias = true
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        
        val margin = 30f
        val w = 595f
        val h = 842f
        val contentWidth = w - (margin * 2)

        // 1. Draw elegant outer double borders for military briefing look
        borderPaint.color = 0xFF0F172A.toInt() // Slate 900
        borderPaint.strokeWidth = 2f
        canvas.drawRect(margin, margin, w - margin, h - margin, borderPaint)
        
        borderPaint.strokeWidth = 0.5f
        borderPaint.color = 0xFF475569.toInt() // Slate 600
        canvas.drawRect(margin + 4f, margin + 4f, w - margin - 4f, h - margin - 4f, borderPaint)

        // 2. High-contrast Black Header Bar
        fillPaint.color = 0xFF0F172A.toInt() // Slate 900
        canvas.drawRect(margin + 6f, margin + 6f, w - margin - 6f, margin + 50f, fillPaint)

        // Header text
        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textPaint.textSize = 12f
        canvas.drawText("TACTICAL INTELLIGENCE BRIEFING // EXPORTED OVERVIEW", margin + 18f, margin + 32f, textPaint)
        
        textPaint.textSize = 8f
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textPaint.color = 0xFF94A3B8.toInt() // Slate 400
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.getDefault())
        val dateStr = sdf.format(Date())
        canvas.drawText("GENERATION DATE: $dateStr", w - margin - 220f, margin + 32f, textPaint)

        var curY = margin + 70f

        // 3. Section I: Threat Assessment
        fillPaint.color = 0xFFF1F5F9.toInt() // Slate 100
        canvas.drawRect(margin + 12f, curY, w - margin - 12f, curY + 22f, fillPaint)
        
        textPaint.color = 0xFF0F172A.toInt()
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textPaint.textSize = 10f
        canvas.drawText("[SECTION I: AI THREAT PREDICTION & RISK INDEX]", margin + 18f, curY + 15f, textPaint)
        
        curY += 38f

        if (assessment != null) {
            // Draw Target Zone & Driver info
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textPaint.textSize = 10f
            textPaint.color = 0xFF1E293B.toInt()
            canvas.drawText("OPERATIONAL THEATER : ${assessment.areaName.uppercase()}", margin + 18f, curY, textPaint)
            curY += 16f
            
            canvas.drawText("PRIMARY THREAT DRIVER: ${assessment.mainRiskFactor.uppercase()}", margin + 18f, curY, textPaint)
            curY += 16f

            // Add clean threat progress bar visualizer
            canvas.drawText("THREAT RISK SCALE   :", margin + 18f, curY, textPaint)
            val barStart = margin + 180f
            val barWidth = 200f
            val barHeight = 10f
            
            // Background track
            fillPaint.color = 0xFFE2E8F0.toInt() // Slate 200
            canvas.drawRect(barStart, curY - 8f, barStart + barWidth, curY - 8f + barHeight, fillPaint)
            
            // Filled progress segment
            val pct = assessment.threatProbability
            fillPaint.color = when {
                pct >= 0.75f -> 0xFFEF4444.toInt() // Red
                pct >= 0.45f -> 0xFFF59E0B.toInt() // Amber
                else -> 0xFF10B981.toInt()         // Emerald
            }
            canvas.drawRect(barStart, curY - 8f, barStart + (barWidth * pct), curY - 8f + barHeight, fillPaint)
            
            // Percentage Label
            textPaint.color = fillPaint.color
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            canvas.drawText("${(pct * 100).toInt()}% RISK DRIVER", barStart + barWidth + 12f, curY, textPaint)
            
            curY += 28f

            // Briefing Overviews
            textPaint.color = 0xFF475569.toInt()
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            canvas.drawText("AI MODEL BRIEFING SUMMARY:", margin + 18f, curY, textPaint)
            curY += 13f
            
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textPaint.textSize = 8.5f
            curY = drawWrappedText(canvas, assessment.assessmentOverview, margin + 18f, curY, contentWidth - 24f, textPaint, 12f)
            
            curY += 8f
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            canvas.drawText("SECURITY TELEMETRY LOGS & VECTORS:", margin + 18f, curY, textPaint)
            curY += 13f
            
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            curY = drawWrappedText(canvas, assessment.aiInsightDetails, margin + 18f, curY, contentWidth - 24f, textPaint, 12f)

        } else {
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.ITALIC)
            textPaint.textSize = 9f
            textPaint.color = 0xFF64748B.toInt()
            canvas.drawText("No active real-time AI predictive modeling records found.", margin + 18f, curY, textPaint)
            curY += 14f
            canvas.drawText("Trigger a projection modeling session in the dashboard to generate live metrics.", margin + 18f, curY, textPaint)
            curY += 20f
        }

        curY += 15f

        // 4. Section II: Map Coordinates & Geospatial Incidents
        fillPaint.color = 0xFFF1F5F9.toInt() // Slate 100
        canvas.drawRect(margin + 12f, curY, w - margin - 12f, curY + 22f, fillPaint)
        
        textPaint.color = 0xFF0F172A.toInt()
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textPaint.textSize = 10f
        canvas.drawText("[SECTION II: GEOSPATIAL MAP INCIDENTS Manifest]", margin + 18f, curY + 15f, textPaint)
        
        curY += 34f

        if (reports.isNotEmpty()) {
            // Draw neat Grid table headers
            textPaint.textSize = 8.5f
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textPaint.color = 0xFF0F172A.toInt()
            
            canvas.drawText("INCIDENT TITLE / AREA", margin + 18f, curY, textPaint)
            canvas.drawText("COORDINATES", margin + 180f, curY, textPaint)
            canvas.drawText("STAGE", margin + 285f, curY, textPaint)
            canvas.drawText("DESCRIPTION EXCERPT", margin + 345f, curY, textPaint)
            
            curY += 6f
            borderPaint.color = 0xFFCBD5E1.toInt() // Slate 300
            borderPaint.strokeWidth = 1f
            canvas.drawLine(margin + 12f, curY, w - margin - 12f, curY, borderPaint)
            
            curY += 13f

            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textPaint.textSize = 8f
            
            // Loop and draw the coordinates, limit to max 12 items to avoid overflow
            val reportSlice = reports.take(13)
            reportSlice.forEach { r ->
                if (curY < h - margin - 40f) {
                    val coordsStr = String.format(Locale.US, "%.4f, %.4f", r.latitude, r.longitude)
                    val titleTrimState = if (r.title.length > 22) r.title.take(19) + "..." else r.title
                    val descTrimState = if (r.description.length > 31) r.description.take(28) + "..." else r.description

                    // Draw alert indicators color coded
                    val alertColor = when (r.threatLevel.uppercase()) {
                        "CRITICAL" -> 0xFFEF4444.toInt() // Red
                        "HIGH" -> 0xFFF97316.toInt()    // Orange
                        "MEDIUM" -> 0xFFEAB308.toInt()  // Yellow
                        else -> 0xFF10B981.toInt()      // Green
                    }
                    
                    fillPaint.color = alertColor
                    canvas.drawCircle(margin + 18f, curY - 3f, 3.5f, fillPaint)
                    
                    textPaint.color = 0xFF1E293B.toInt()
                    canvas.drawText(titleTrimState, margin + 27f, curY, textPaint)
                    canvas.drawText(coordsStr, margin + 180f, curY, textPaint)
                    
                    textPaint.color = alertColor
                    textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    canvas.drawText(r.threatLevel.uppercase(), margin + 285f, curY, textPaint)
                    
                    textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                    textPaint.color = 0xFF475569.toInt()
                    canvas.drawText(descTrimState, margin + 345f, curY, textPaint)

                    curY += 15f
                }
            }
            
            if (reports.size > 13) {
                textPaint.color = 0xFF64748B.toInt()
                textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.ITALIC)
                canvas.drawText("[+ ${reports.size - 13} additional coordinates omitted from briefing printout]", margin + 18f, curY, textPaint)
            }
        } else {
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.ITALIC)
            textPaint.color = 0xFF64748B.toInt()
            canvas.drawText("No active geospatial coordinates mapped in the database.", margin + 18f, curY, textPaint)
            curY += 14f
            canvas.drawText("Place grid beacons in the live heat map to seed target tracking items.", margin + 18f, curY, textPaint)
        }

        // 5. Classified Briefing Footer Signoff
        val footerY = h - margin - 22f
        borderPaint.color = 0xFF94A3B8.toInt()
        borderPaint.strokeWidth = 0.8f
        canvas.drawLine(margin + 12f, footerY, w - margin - 12f, footerY, borderPaint)

        textPaint.color = 0xFF64748B.toInt()
        textPaint.textSize = 7f
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        canvas.drawText("CLASSIFICATION: TACTICAL CONFIDENTIAL // DISSEMINATION RESTRICTED TO SYSTEM OPERATORS", margin + 18f, footerY + 14f, textPaint)
        canvas.drawText("PAGE 1 OF 1", w - margin - 75f, footerY + 14f, textPaint)

        pdfDocument.finishPage(page)
        
        // Output directories setup
        val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        if (directory != null && !directory.exists()) {
            directory.mkdirs()
        }
        
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Tactical_Intel_Report_$ts.pdf"
        val file = File(directory, fileName)
        
        return try {
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            fos.close()
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var curY = y
        val words = text.split(Regex("\\s+"))
        var currentLine = ""
        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            val measure = paint.measureText(testLine)
            if (measure > maxWidth) {
                canvas.drawText(currentLine, x, curY, paint)
                curY += lineHeight
                currentLine = word
            } else {
                currentLine = testLine
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, curY, paint)
            curY += lineHeight
        }
        return curY
    }
}
