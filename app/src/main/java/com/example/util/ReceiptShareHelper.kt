package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ReceiptShareHelper {

    fun shareTransferReceipt(
        context: Context,
        recipientName: String,
        recipientHandle: String,
        amount: Long,
        note: String,
        sticker: String,
        refId: String,
        timestampMillis: Long,
    ) {
        val width = 1080
        val height = 1480
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Cream background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        bgPaint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(Color.parseColor("#F5F0FF"), Color.parseColor("#FAF7F2"), Color.parseColor("#F0FFDA")),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Card container
        val cardRect = RectF(72f, 110f, width - 72f, height - 150f)
        val cardShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#186B47F5") }
        canvas.drawRoundRect(RectF(80f, 130f, width - 64f, height - 134f), 64f, 64f, cardShadow)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(cardRect, 64f, 64f, cardPaint)

        // Header purple banner
        val bannerRect = RectF(72f, 110f, width - 72f, 440f)
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                72f, 110f, width - 72f, 440f,
                Color.parseColor("#7048FF"), Color.parseColor("#9B77FF"), Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRoundRect(bannerRect, 64f, 64f, bannerPaint)
        canvas.drawRect(72f, 340f, width - 72f, 440f, bannerPaint)

        // Cute mini Poko coin on receipt
        val coinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFDC73") }
        canvas.drawCircle(width / 2f, 235f, 62f, coinPaint)
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E59F1C")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawCircle(width / 2f, 235f, 52f, rimPaint)
        val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2F205C") }
        canvas.drawCircle(width / 2f - 20f, 228f, 7f, eyePaint)
        canvas.drawCircle(width / 2f + 20f, 228f, 7f, eyePaint)
        val smilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2F205C")
            style = Paint.Style.STROKE
            strokeWidth = 6f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(RectF(width / 2f - 18f, 235f, width / 2f + 18f, 260f), 10f, 160f, false, smilePaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 46f
        }
        canvas.drawText("Transfer Berhasil! $sticker", width / 2f, 375f, textPaint)

        // Brand tag
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C5F84F") }
        canvas.drawRoundRect(RectF(width / 2f - 140f, 480f, width / 2f + 140f, 540f), 30f, 30f, badgePaint)
        textPaint.color = Color.parseColor("#1E1A2E")
        textPaint.textSize = 30f
        canvas.drawText("POKO DEMO", width / 2f, 520f, textPaint)

        // Amount
        textPaint.color = Color.parseColor("#5D5675")
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 34f
        canvas.drawText("Nominal Transfer", width / 2f, 625f, textPaint)

        textPaint.color = Color.parseColor("#1E1A2E")
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 78f
        canvas.drawText(formatRupiahSpaced(amount), width / 2f, 720f, textPaint)

        // Divider dashed line
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E0D9EE")
            strokeWidth = 4f
        }
        canvas.drawLine(140f, 785f, width - 140f, 785f, linePaint)

        // Details rows
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5D5675")
            textSize = 34f
            textAlign = Paint.Align.LEFT
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1A2E")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val rows = listOf(
            "Penerima" to recipientName,
            "Rekening" to recipientHandle,
            "Waktu" to formatFullDateTime(timestampMillis),
            "Biaya Admin" to "Gratis!",
            "ID Transaksi" to refId,
            "Catatan" to (note.ifBlank { "-" }),
        )
        var y = 870f
        rows.forEach { (label, value) ->
            canvas.drawText(label, 140f, y, labelPaint)
            val safeValue = if (value.length > 26) value.take(25) + "…" else value
            canvas.drawText(safeValue, width - 140f, y, valuePaint)
            y += 72f
        }

        // Footer disclaimer
        textPaint.color = Color.parseColor("#5D5675")
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 26f
        canvas.drawText(
            "Bukti simulasi aplikasi demo Poko • Tidak bernilai uang asli",
            width / 2f, height - 80f, textPaint,
        )

        val cacheDir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(cacheDir, "poko_receipt_$refId.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Yeay, transfer ${formatRupiahSpaced(amount)} ke $recipientName lewat Poko Demo! $sticker")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Bukti Transfer"))
    }
}
