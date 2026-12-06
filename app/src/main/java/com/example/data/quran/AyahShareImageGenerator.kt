package com.example.data.quran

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
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object AyahShareImageGenerator {
    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1350

    fun renderAyahCardBitmap(
        context: Context,
        ayah: Ayah,
        language: AppLanguage
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep emerald-midnight spiritual gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(),
                intArrayOf(
                    Color.rgb(12, 34, 29),
                    Color.rgb(16, 52, 43),
                    Color.rgb(10, 26, 24)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        // Subtle radial glow behind Arabic text
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(36, 212, 168, 79)
        }
        canvas.drawCircle(CARD_WIDTH / 2f, CARD_HEIGHT * 0.45f, 380f, glowPaint)

        // Double Islamic geometric frame
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = Color.argb(210, 212, 168, 79)
        }
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(120, 240, 212, 144)
        }
        canvas.drawRoundRect(RectF(42f, 42f, CARD_WIDTH - 42f, CARD_HEIGHT - 42f), 42f, 42f, outerBorderPaint)
        canvas.drawRoundRect(RectF(60f, 60f, CARD_WIDTH - 60f, CARD_HEIGHT - 60f), 32f, 32f, innerBorderPaint)

        // Decorative corner diamond accents
        val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 212, 168, 79)
            style = Paint.Style.FILL
        }
        listOf(
            74f to 74f,
            (CARD_WIDTH - 74f) to 74f,
            74f to (CARD_HEIGHT - 74f),
            (CARD_WIDTH - 74f) to (CARD_HEIGHT - 74f)
        ).forEach { (cx, cy) ->
            canvas.save()
            canvas.rotate(45f, cx, cy)
            canvas.drawRect(cx - 8f, cy - 8f, cx + 8f, cy + 8f, diamondPaint)
            canvas.restore()
        }

        val amiriTypeface = try {
            ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
        } catch (_: Exception) {
            Typeface.SERIF
        }

        // Surah + Ayah header badge
        val surahName = when (language) {
            AppLanguage.ARABIC -> "سورة ${ayah.surahArabicName} • الآية ${ayah.ayahNumber}"
            AppLanguage.ENGLISH -> "Surah ${ayah.surahEnglishName} • ${ayah.surahNumber}:${ayah.ayahNumber}"
            AppLanguage.FRENCH -> "Sourate ${ayah.surahFrenchName} • ${ayah.surahNumber}:${ayah.ayahNumber}"
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, 212, 168, 79)
        }
        val badgeRect = RectF(220f, 118f, CARD_WIDTH - 220f, 194f)
        canvas.drawRoundRect(badgeRect, 38f, 38f, badgePaint)
        canvas.drawRoundRect(badgeRect, 38f, 38f, innerBorderPaint)

        val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 206, 120)
            textSize = 36f
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(surahName, CARD_WIDTH / 2f, 169f, badgeTextPaint)

        val maxTextWidth = CARD_WIDTH - 192
        val arabicSize = when {
            ayah.arabicText.length > 260 -> 46f
            ayah.arabicText.length > 160 -> 54f
            ayah.arabicText.length > 90 -> 62f
            else -> 72f
        }
        val arabicTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(252, 249, 242)
            textSize = arabicSize
            typeface = amiriTypeface
        }
        val arabicContent = "${ayah.arabicText} ﴿${ayah.ayahNumber}﴾"
        val arabicLayout = StaticLayout.Builder
            .obtain(arabicContent, 0, arabicContent.length, arabicTextPaint, maxTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.32f)
            .build()

        val contentAreaTop = 235f
        val contentAreaBottom = CARD_HEIGHT - 175f
        val totalBlockHeight = arabicLayout.height
        val startY = (contentAreaTop + ((contentAreaBottom - contentAreaTop - totalBlockHeight) / 2f))
            .coerceAtLeast(contentAreaTop)

        canvas.save()
        canvas.translate(96f, startY)
        arabicLayout.draw(canvas)
        canvas.restore()

        // Footer branding
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(210, 212, 168, 79)
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val footerLabel = StringKey.APP_NAME.resolve(language)
        val footerY = CARD_HEIGHT - 96f
        val labelHalfWidth = footerPaint.measureText(footerLabel) / 2f
        val lineY = footerY - 10f
        canvas.drawLine(CARD_WIDTH / 2f - labelHalfWidth - 76f, lineY, CARD_WIDTH / 2f - labelHalfWidth - 18f, lineY, innerBorderPaint)
        canvas.drawLine(CARD_WIDTH / 2f + labelHalfWidth + 18f, lineY, CARD_WIDTH / 2f + labelHalfWidth + 76f, lineY, innerBorderPaint)
        canvas.drawText(footerLabel, CARD_WIDTH / 2f, footerY, footerPaint)

        return bitmap
    }

    fun generatePngFile(
        context: Context,
        ayah: Ayah,
        language: AppLanguage
    ): File {
        val dir = File(context.cacheDir, "shared_ayahs").apply {
            if (!exists()) mkdirs()
        }
        val file = File(dir, "ayah_${ayah.surahNumber}_${ayah.ayahNumber}_${language.code}.png")
        val bitmap = renderAyahCardBitmap(context, ayah, language)
        try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
        } finally {
            bitmap.recycle()
        }
        return file
    }

    suspend fun generatePngFileAsync(
        context: Context,
        ayah: Ayah,
        language: AppLanguage
    ): File {
        val appCtx = context.applicationContext
        val bitmap = withContext(Dispatchers.Default) {
            renderAyahCardBitmap(appCtx, ayah, language)
        }
        return withContext(Dispatchers.IO) {
            val dir = File(appCtx.cacheDir, "shared_ayahs").apply {
                if (!exists()) mkdirs()
            }
            val file = File(dir, "ayah_${ayah.surahNumber}_${ayah.ayahNumber}_${language.code}.png")
            try {
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                }
            } finally {
                bitmap.recycle()
            }
            file
        }
    }

    fun shareAyahAsImage(
        context: Context,
        ayah: Ayah,
        language: AppLanguage
    ): Boolean {
        return try {
            val pngFile = generatePngFile(context, ayah, language)
            launchShareIntent(context, pngFile, ayah, language)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun shareAyahAsImageAsync(
        context: Context,
        ayah: Ayah,
        language: AppLanguage
    ): Boolean {
        return try {
            val pngFile = generatePngFileAsync(context, ayah, language)
            withContext(Dispatchers.Main) {
                launchShareIntent(context, pngFile, ayah, language)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun launchShareIntent(
        context: Context,
        pngFile: File,
        ayah: Ayah,
        language: AppLanguage
    ): Boolean {
        return try {
            val authority = "${context.applicationContext.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, pngFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "${ayah.arabicText} (${ayah.surahArabicName}: ${ayah.ayahNumber})"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, StringKey.SHARE_AS_IMAGE.resolve(language)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }
}
