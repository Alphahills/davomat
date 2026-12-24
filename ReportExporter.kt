package com.example.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.GradeColor
import com.example.data.model.ReportGroup
import com.example.data.model.SkillType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

data class ExportResult(
    val fileName: String,
    val shareUri: Uri,
    val savedToGallery: Boolean,
)

object ReportExporter {
    private val COL_W = floatArrayOf(78f, 48f, 240f, 118f, 118f, 118f, 118f, 95f)
    private const val PAD = 24f
    private const val DATE_H = 32f
    private const val HEADER_H = 54f
    private const val ROW_H = 30f
    private const val BOTTOM_GAP = 24f
    private const val LEGEND_ROW_H = 26f
    private const val HEADER_BG = 0xFFBDD7EE.toInt()

    private fun computeSheetSize(group: ReportGroup): Pair<Float, Float> {
        val tableW = COL_W.sum()
        val studentCount = max(group.students.size, 1)
        val studentsH = studentCount * ROW_H
        val legendH = 5f * LEGEND_ROW_H
        val totalW = tableW + PAD * 2f
        val totalH = PAD + DATE_H + HEADER_H + studentsH + BOTTOM_GAP + legendH + PAD
        return totalW to totalH
    }

    private fun sanitizeFileName(raw: String): String {
        val cleaned = raw.replace(Regex("[^0-9a-zA-Z_-]+"), "_")
        return cleaned.ifBlank { "Guruh" }
    }

    private fun buildFileName(group: ReportGroup, ext: String): String {
        val safeGroup = sanitizeFileName(group.name)
        val safeDate = group.displayDate.replace("/", "-")
        return "Hisobot_${safeGroup}_${safeDate}.$ext"
    }

    /**
     * Draws the exact Excel-style report sheet matching the HTML Canvas 2D renderer.
     */
    fun drawReportSheet(canvas: Canvas, group: ReportGroup) {
        val tableW = COL_W.sum()
        val (totalW, totalH) = computeSheetSize(group)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, totalW, totalH, bgPaint)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1.1f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
        }

        val regularTf = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val boldTf = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

        fun drawCell(
            x: Float,
            y: Float,
            w: Float,
            h: Float,
            bgColor: Int,
            text: String,
            bold: Boolean = false,
            textSize: Float = 14.5f,
            alignLeft: Boolean = false,
        ) {
            fillPaint.color = bgColor
            canvas.drawRect(x, y, x + w, y + h, fillPaint)
            canvas.drawRect(x, y, x + w, y + h, strokePaint)

            if (text.isEmpty()) return

            textPaint.typeface = if (bold) boldTf else regularTf
            textPaint.color = Color.BLACK
            textPaint.textSize = textSize

            val lines = text.split("\n")
            val maxTextW = w - if (alignLeft) 14f else 10f

            // Auto-scale text size down slightly if any line overflows cell width
            val widest = lines.maxOfOrNull { textPaint.measureText(it) } ?: 0f
            if (widest > maxTextW && maxTextW > 10f) {
                val factor = (maxTextW / widest).coerceIn(0.62f, 1f)
                textPaint.textSize = textSize * factor
            }

            val lineHeight = textPaint.textSize * 1.2f
            val fm = textPaint.fontMetrics
            val baselineOffset = -(fm.ascent + fm.descent) / 2f
            val blockCenterY = y + h / 2f
            val firstCenterY = blockCenterY - ((lines.size - 1) * lineHeight) / 2f

            textPaint.textAlign = if (alignLeft) Paint.Align.LEFT else Paint.Align.CENTER
            val drawX = if (alignLeft) x + 8f else x + w / 2f

            lines.forEachIndexed { idx, line ->
                canvas.drawText(line, drawX, firstCenterY + idx * lineHeight + baselineOffset, textPaint)
            }
        }

        var curY = PAD

        // 1. Date header row
        drawCell(
            x = PAD + COL_W[0],
            y = curY,
            w = tableW - COL_W[0],
            h = DATE_H,
            bgColor = Color.WHITE,
            text = group.displayDate,
            bold = true,
            textSize = 16f,
        )
        curY += DATE_H

        // 2. Column headers row
        val headers = listOf(
            "Teacher /\nUstoz",
            "#",
            "Students / O'quvchilar",
            "Performance",
            "vocabulary",
            "Listening",
            "Writing",
            "Group /\nguruh",
        )
        var curX = PAD
        headers.forEachIndexed { idx, label ->
            drawCell(
                x = curX,
                y = curY,
                w = COL_W[idx],
                h = HEADER_H,
                bgColor = HEADER_BG,
                text = label,
                bold = true,
                textSize = 14.5f,
            )
            curX += COL_W[idx]
        }
        curY += HEADER_H

        // 3. Teacher vertical merged cell
        val studentCount = max(group.students.size, 1)
        val studentsH = studentCount * ROW_H
        val teacherY = curY

        fillPaint.color = Color.WHITE
        canvas.drawRect(PAD, teacherY, PAD + COL_W[0], teacherY + studentsH, fillPaint)
        canvas.drawRect(PAD, teacherY, PAD + COL_W[0], teacherY + studentsH, strokePaint)

        canvas.save()
        canvas.translate(PAD + COL_W[0] / 2f, teacherY + studentsH / 2f)
        canvas.rotate(-90f)
        textPaint.typeface = boldTf
        textPaint.color = Color.BLACK
        textPaint.textSize = 23f
        textPaint.textAlign = Paint.Align.CENTER
        val maxTeacherW = (studentsH - 16f).coerceAtLeast(30f)
        val measuredTeacher = textPaint.measureText(group.teacherName)
        if (measuredTeacher > maxTeacherW) {
            textPaint.textSize = (23f * maxTeacherW / measuredTeacher).coerceAtLeast(9f)
        }
        val tfm = textPaint.fontMetrics
        canvas.drawText(group.teacherName, 0f, -(tfm.ascent + tfm.descent) / 2f, textPaint)
        canvas.restore()

        // 4. Student rows
        if (group.students.isEmpty()) {
            drawCell(
                x = PAD + COL_W[0],
                y = curY,
                w = tableW - COL_W[0],
                h = ROW_H,
                bgColor = Color.WHITE,
                text = "O'quvchilar yo'q",
                textSize = 14f,
            )
        } else {
            group.students.forEachIndexed { idx, st ->
                val y = curY + idx * ROW_H
                var x = PAD + COL_W[0]

                drawCell(x, y, COL_W[1], ROW_H, Color.WHITE, (idx + 1).toString())
                x += COL_W[1]

                val nameBg = when (st.absenceGrade) {
                    GradeColor.BLUE -> GradeColor.BLUE.colorInt
                    GradeColor.ORANGE -> GradeColor.ORANGE.colorInt
                    else -> Color.WHITE
                }
                drawCell(x, y, COL_W[2], ROW_H, nameBg, st.name, alignLeft = true)
                x += COL_W[2]

                val skillsTotalW = COL_W[3] + COL_W[4] + COL_W[5] + COL_W[6]
                val absence = st.absenceGrade
                if (absence != null) {
                    drawCell(x, y, skillsTotalW, ROW_H, absence.colorInt, absence.cellText)
                    x += skillsTotalW
                } else {
                    SkillType.entries.forEachIndexed { sIdx, skill ->
                        val grade = st.skillValue(skill)
                        drawCell(x, y, COL_W[3 + sIdx], ROW_H, grade.colorInt, grade.cellText)
                        x += COL_W[3 + sIdx]
                    }
                }

                drawCell(x, y, COL_W[7], ROW_H, Color.WHITE, group.name)
            }
        }

        // 5. Bottom section: Legend & Contact
        val bottomY = curY + studentsH + BOTTOM_GAP
        val legendX = PAD + COL_W[0]
        val legendStarW = COL_W[1]
        val legendLabelW = COL_W[2] + 35f

        val legendItems = listOf(
            GradeColor.BLUE.colorInt to "Darsga sababsiz kelmagan",
            GradeColor.ORANGE.colorInt to "Darsda yo'q, lekin ogohlantirgan",
            GradeColor.GREEN.colorInt to "A'lo",
            GradeColor.YELLOW.colorInt to "O'rtacha",
            GradeColor.RED.colorInt to "Qoniqarsiz / dars qilmagan",
        )
        legendItems.forEachIndexed { i, (bg, desc) ->
            val ly = bottomY + i * LEGEND_ROW_H
            drawCell(legendX, ly, legendStarW, LEGEND_ROW_H, bg, "*", bold = true, textSize = 15f)
            drawCell(legendX + legendStarW, ly, legendLabelW, LEGEND_ROW_H, Color.WHITE, desc, alignLeft = true, textSize = 14f)
        }

        val contactX = PAD + COL_W[0] + COL_W[1] + COL_W[2] + COL_W[3]
        val contactW = COL_W[4] + COL_W[5] + COL_W[6]
        drawCell(contactX, bottomY, contactW, LEGEND_ROW_H, Color.WHITE, group.contactTitle, bold = true, textSize = 14.5f)
        drawCell(contactX, bottomY + LEGEND_ROW_H, contactW, LEGEND_ROW_H, Color.WHITE, group.contactPhone, bold = true, alignLeft = true, textSize = 14f)
        drawCell(contactX, bottomY + LEGEND_ROW_H * 2f, contactW, LEGEND_ROW_H, Color.WHITE, group.contactOrg, bold = true, alignLeft = true, textSize = 14.5f)
        drawCell(contactX, bottomY + LEGEND_ROW_H * 4f, contactW, LEGEND_ROW_H, Color.WHITE, group.lessonTime, bold = true, alignLeft = true, textSize = 14.5f)
    }

    /**
     * Generates a 2x Retina PNG bitmap, saves to MediaStore Pictures on Android 10+,
     * and saves a FileProvider-backed cache file for immediate sharing.
     */
    suspend fun exportPng(context: Context, group: ReportGroup): ExportResult = withContext(Dispatchers.IO) {
        val scale = 2f
        val (totalW, totalH) = computeSheetSize(group)
        val bitmap = Bitmap.createBitmap(
            (totalW * scale).toInt(),
            (totalH * scale).toInt(),
            Bitmap.Config.ARGB_8888,
        )
        val canvas = Canvas(bitmap)
        canvas.scale(scale, scale)
        drawReportSheet(canvas, group)

        val fileName = buildFileName(group, "png")
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val cacheFile = File(reportsDir, fileName)
        FileOutputStream(cacheFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        var savedToGallery = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/HisobotJadvali")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    savedToGallery = true
                }
            }
        }

        bitmap.recycle()

        val shareUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile,
        )
        ExportResult(fileName = fileName, shareUri = shareUri, savedToGallery = savedToGallery)
    }

    /**
     * Opens the native Android Print / Save as PDF dialog using a crisp vector-like PdfDocument.
     */
    fun printOrSavePdf(context: Context, group: ReportGroup) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = buildFileName(group, "pdf").removeSuffix(".pdf")

        val adapter = object : PrintDocumentAdapter() {
            private var lastAttrs: PrintAttributes? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?,
            ) {
                lastAttrs = newAttributes
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback,
            ) {
                val (sheetW, sheetH) = computeSheetSize(group)
                // A4 landscape dimensions in PostScript points (1/72 inch)
                val pageW = 842
                val pageH = 595
                val doc = PdfDocument()
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, 1).create()
                    val page = doc.startPage(pageInfo)
                    val canvas = page.canvas

                    val margin = 16f
                    val availW = pageW - margin * 2f
                    val availH = pageH - margin * 2f
                    val scale = min(availW / sheetW, availH / sheetH)
                    val offsetX = (pageW - sheetW * scale) / 2f
                    val offsetY = (pageH - sheetH * scale) / 2f

                    canvas.save()
                    canvas.translate(offsetX, offsetY)
                    canvas.scale(scale, scale)
                    drawReportSheet(canvas, group)
                    canvas.restore()

                    doc.finishPage(page)

                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    doc.close()
                }
            }
        }

        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()

        printManager.print(jobName, adapter, attrs)
    }

    fun shareImage(context: Context, uri: Uri, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
