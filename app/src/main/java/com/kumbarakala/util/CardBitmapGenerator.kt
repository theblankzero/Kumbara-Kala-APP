package com.kumbarakala.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.provider.MediaStore

/**
 * Canvas-based bitmap generator for premium Instagram-style story cards.
 * Generates HD quality cards (1080x1920) with gradient overlays, health benefits,
 * artisan info, and decorative clay-inspired borders.
 *
 * V2: Improved design with larger, more readable health benefits, refined typography,
 * sophisticated card sections, and better visual hierarchy.
 */
object CardBitmapGenerator {

    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1920

    // Colors matching the earthy palette
    private val TERRACOTTA = Color.parseColor("#B85C38")
    private val CLAY_ORANGE = Color.parseColor("#C97B63")
    private val EARTH_BROWN = Color.parseColor("#6B4226")
    private val SAND_BEIGE = Color.parseColor("#F5E6D3")
    private val CREAM_WHITE = Color.parseColor("#FFF8F0")
    private val DARK_CHARCOAL = Color.parseColor("#2E2E2E")
    private val WARM_AMBER = Color.parseColor("#D4A574")
    private val GOLD = Color.parseColor("#DAA520")
    private val HERITAGE_TEAL = Color.parseColor("#3D7A7A")
    private val DEEP_CLAY = Color.parseColor("#8B4513")
    private val SOFT_GOLD = Color.parseColor("#C9A96E")

    fun generateStoryCard(
        context: Context,
        category: String,
        title: String,
        benefits: List<String>,
        artisanName: String,
        village: String,
        phone: String,
        description: String = "",
        imageUri: Uri? = null
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Draw background
        drawBackground(canvas, imageUri, context)

        // 2. Draw gradient overlay — stronger for better readability
        drawGradientOverlay(canvas)

        // 3. Draw decorative frame
        drawDecorativeFrame(canvas)

        // 4. Draw category badge
        drawCategoryBadge(canvas, category)

        // 5. Draw title
        val titleEndY = drawTitle(canvas, title)

        // 6. Draw description if provided
        var currentY = titleEndY + 30f
        if (description.isNotEmpty()) {
            currentY = drawDescription(canvas, description, currentY)
        }

        // 7. Draw decorative separator
        drawOrnamentalSeparator(canvas, currentY + 20f)
        currentY += 60f

        // 8. Draw benefits section — IMPROVED: larger text, better layout
        currentY = drawBenefitsSection(canvas, benefits, currentY)

        // 9. Draw decorative separator
        drawOrnamentalSeparator(canvas, currentY + 15f)
        currentY += 55f

        // 10. Draw artisan section
        drawArtisanSection(canvas, artisanName, village, phone, currentY)

        // 11. Draw decorative bottom pattern
        drawDecorativeBottomBorder(canvas)

        // 12. Draw branding
        drawBranding(canvas)

        return bitmap
    }

    private fun drawBackground(canvas: Canvas, imageUri: Uri?, context: Context) {
        if (imageUri != null) {
            try {
                @Suppress("DEPRECATION")
                val imageBitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
                val scaled = Bitmap.createScaledBitmap(imageBitmap, CARD_WIDTH, CARD_HEIGHT, true)
                canvas.drawBitmap(scaled, 0f, 0f, null)
                imageBitmap.recycle()
                scaled.recycle()
                return
            } catch (_: Exception) { }
        }

        // Default sophisticated gradient background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(),
                intArrayOf(
                    Color.parseColor("#3D2B1F"),  // Deep brown
                    EARTH_BROWN,
                    TERRACOTTA,
                    CLAY_ORANGE,
                    Color.parseColor("#4A3628")   // Dark warm brown
                ),
                floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        // Add subtle texture dots
        val texturePaint = Paint().apply {
            color = Color.argb(12, 255, 255, 255)
            style = Paint.Style.FILL
        }
        for (i in 0..80) {
            val x = (Math.random() * CARD_WIDTH).toFloat()
            val y = (Math.random() * CARD_HEIGHT).toFloat()
            canvas.drawCircle(x, y, (Math.random() * 4 + 1).toFloat(), texturePaint)
        }
    }

    private fun drawGradientOverlay(canvas: Canvas) {
        // Top gradient for readability
        val topGradient = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, 500f,
                Color.argb(150, 0, 0, 0),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), 500f, topGradient)

        // Bottom gradient — stronger for text readability
        val bottomGradient = Paint().apply {
            shader = LinearGradient(
                0f, CARD_HEIGHT * 0.35f, 0f, CARD_HEIGHT.toFloat(),
                Color.TRANSPARENT,
                Color.argb(240, 25, 18, 12),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, CARD_HEIGHT * 0.35f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bottomGradient)
    }

    private fun drawDecorativeFrame(canvas: Canvas) {
        // Outer gold border
        val outerBorder = Paint().apply {
            color = GOLD
            strokeWidth = 3f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(24f, 24f, CARD_WIDTH - 24f, CARD_HEIGHT - 24f), 28f, 28f, outerBorder)

        // Inner subtle border
        val innerBorder = Paint().apply {
            color = Color.argb(60, 218, 165, 32)
            strokeWidth = 1.5f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(34f, 34f, CARD_WIDTH - 34f, CARD_HEIGHT - 34f), 24f, 24f, innerBorder)

        // Corner ornaments — larger diamonds
        val cornerPaint = Paint().apply {
            color = GOLD
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val corners = listOf(
            44f to 44f, (CARD_WIDTH - 44f) to 44f,
            44f to (CARD_HEIGHT - 44f), (CARD_WIDTH - 44f) to (CARD_HEIGHT - 44f)
        )
        corners.forEach { (cx, cy) ->
            val diamond = Path().apply {
                moveTo(cx, cy - 10f)
                lineTo(cx + 10f, cy)
                lineTo(cx, cy + 10f)
                lineTo(cx - 10f, cy)
                close()
            }
            canvas.drawPath(diamond, cornerPaint)
        }

        // Midpoint ornaments on top and bottom
        val midX = CARD_WIDTH / 2f
        listOf(28f, CARD_HEIGHT - 28f).forEach { y ->
            val diamond = Path().apply {
                moveTo(midX, y - 8f)
                lineTo(midX + 8f, y)
                lineTo(midX, y + 8f)
                lineTo(midX - 8f, y)
                close()
            }
            canvas.drawPath(diamond, cornerPaint)
        }
    }

    private fun drawCategoryBadge(canvas: Canvas, category: String) {
        val badgePaint = Paint().apply {
            shader = LinearGradient(
                0f, 80f, 0f, 135f,
                Color.argb(200, 184, 92, 56),
                Color.argb(200, 139, 69, 19),
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = CREAM_WHITE
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            letterSpacing = 0.2f
        }
        val textWidth = textPaint.measureText(category.uppercase())
        val badgeLeft = (CARD_WIDTH - textWidth) / 2 - 36f
        val badgeRight = (CARD_WIDTH + textWidth) / 2 + 36f
        canvas.drawRoundRect(RectF(badgeLeft, 80f, badgeRight, 128f), 24f, 24f, badgePaint)

        // Badge border
        val borderPaint = Paint().apply {
            color = Color.argb(80, 218, 165, 32)
            strokeWidth = 1.5f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(badgeLeft, 80f, badgeRight, 128f), 24f, 24f, borderPaint)

        canvas.drawText(
            category.uppercase(),
            (CARD_WIDTH - textWidth) / 2,
            113f,
            textPaint
        )
    }

    private fun drawTitle(canvas: Canvas, title: String): Float {
        val titlePaint = Paint().apply {
            color = CREAM_WHITE
            textSize = 66f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
            setShadowLayer(10f, 3f, 3f, Color.argb(120, 0, 0, 0))
        }

        val maxWidth = CARD_WIDTH - 140f
        val lines = wrapText(title, titlePaint, maxWidth)
        var y = 900f
        lines.forEach { line ->
            val lineWidth = titlePaint.measureText(line)
            canvas.drawText(line, (CARD_WIDTH - lineWidth) / 2, y, titlePaint)
            y += 80f
        }
        return y
    }

    private fun drawDescription(canvas: Canvas, description: String, startY: Float): Float {
        val descPaint = Paint().apply {
            color = Color.argb(200, 255, 248, 240)
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            isAntiAlias = true
        }
        val lines = wrapText(description, descPaint, CARD_WIDTH - 160f)
        var y = startY
        lines.take(3).forEach { line ->
            canvas.drawText(line, 80f, y, descPaint)
            y += 44f
        }
        return y
    }

    private fun drawOrnamentalSeparator(canvas: Canvas, y: Float) {
        val linePaint = Paint().apply {
            color = SOFT_GOLD
            strokeWidth = 1.5f
            isAntiAlias = true
        }
        val cx = CARD_WIDTH / 2f

        // Left line
        val leftGradient = Paint().apply {
            shader = LinearGradient(
                80f, y, cx - 50f, y,
                Color.TRANSPARENT, GOLD,
                Shader.TileMode.CLAMP
            )
            strokeWidth = 1.5f
        }
        canvas.drawLine(80f, y, cx - 50f, y, leftGradient)

        // Right line
        val rightGradient = Paint().apply {
            shader = LinearGradient(
                cx + 50f, y, CARD_WIDTH - 80f, y,
                GOLD, Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
            strokeWidth = 1.5f
        }
        canvas.drawLine(cx + 50f, y, CARD_WIDTH - 80f, y, rightGradient)

        // Center ornament — triple diamonds
        val diamondPaint = Paint().apply {
            color = GOLD
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        listOf(-20f, 0f, 20f).forEach { offset ->
            val size = if (offset == 0f) 8f else 5f
            val diamond = Path().apply {
                moveTo(cx + offset, y - size)
                lineTo(cx + offset + size, y)
                lineTo(cx + offset, y + size)
                lineTo(cx + offset - size, y)
                close()
            }
            canvas.drawPath(diamond, diamondPaint)
        }
    }

    private fun drawBenefitsSection(canvas: Canvas, benefits: List<String>, startY: Float): Float {
        if (benefits.isEmpty()) return startY

        // Section header — larger and more prominent
        val headerPaint = Paint().apply {
            color = GOLD
            textSize = 36f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
            letterSpacing = 0.15f
        }
        val headerText = "✦  HEALTH BENEFITS  ✦"
        val headerWidth = headerPaint.measureText(headerText)
        canvas.drawText(headerText, (CARD_WIDTH - headerWidth) / 2, startY, headerPaint)

        // Subtle underline
        val underlinePaint = Paint().apply {
            shader = LinearGradient(
                (CARD_WIDTH - headerWidth) / 2, startY + 10f,
                (CARD_WIDTH + headerWidth) / 2, startY + 10f,
                Color.TRANSPARENT, GOLD,
                Shader.TileMode.MIRROR
            )
            strokeWidth = 1.5f
        }
        canvas.drawLine(
            (CARD_WIDTH - headerWidth) / 2, startY + 12f,
            (CARD_WIDTH + headerWidth) / 2, startY + 12f,
            underlinePaint
        )

        var y = startY + 55f

        // Benefit text — LARGER SIZE (40sp instead of 34) for readability
        val benefitPaint = Paint().apply {
            color = CREAM_WHITE
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        // Benefit number circle paint
        val numberBgPaint = Paint().apply {
            color = Color.argb(50, 218, 165, 32)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val numberTextPaint = Paint().apply {
            color = GOLD
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val numberBorderPaint = Paint().apply {
            color = Color.argb(80, 218, 165, 32)
            strokeWidth = 1.5f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }

        // Semi-transparent background for benefits section
        val bgPaint = Paint().apply {
            color = Color.argb(30, 0, 0, 0)
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        benefits.take(4).forEachIndexed { index, benefit ->
            // Background rounded rect for each benefit row
            val lines = wrapText(benefit, benefitPaint, CARD_WIDTH - 210f)
            val rowHeight = lines.size * 48f + 20f

            canvas.drawRoundRect(
                RectF(60f, y - 30f, CARD_WIDTH - 60f, y - 30f + rowHeight),
                16f, 16f, bgPaint
            )

            // Number circle
            canvas.drawCircle(100f, y - 10f + rowHeight / 2, 22f, numberBgPaint)
            canvas.drawCircle(100f, y - 10f + rowHeight / 2, 22f, numberBorderPaint)
            canvas.drawText("${index + 1}", 100f, y - 10f + rowHeight / 2 + 10f, numberTextPaint)

            // Benefit text
            var textY = y
            lines.forEach { line ->
                canvas.drawText(line, 140f, textY, benefitPaint)
                textY += 48f
            }
            y = textY + 16f
        }

        return y
    }

    private fun drawArtisanSection(canvas: Canvas, name: String, village: String, phone: String, startY: Float) {
        // Semi-transparent background card
        val bgPaint = Paint().apply {
            color = Color.argb(35, 0, 0, 0)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(
            RectF(60f, startY - 20f, CARD_WIDTH - 60f, startY + 160f),
            20f, 20f, bgPaint
        )

        // Border
        val borderPaint = Paint().apply {
            color = Color.argb(40, 218, 165, 32)
            strokeWidth = 1f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        canvas.drawRoundRect(
            RectF(60f, startY - 20f, CARD_WIDTH - 60f, startY + 160f),
            20f, 20f, borderPaint
        )

        // Artisan label
        val labelPaint = Paint().apply {
            color = SOFT_GOLD
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            letterSpacing = 0.35f
        }
        canvas.drawText("CRAFTED BY", 90f, startY + 15f, labelPaint)

        // Artisan name — larger, serif
        val namePaint = Paint().apply {
            color = CREAM_WHITE
            textSize = 46f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
            setShadowLayer(4f, 1f, 1f, Color.argb(60, 0, 0, 0))
        }
        canvas.drawText(name, 90f, startY + 68f, namePaint)

        // Village and phone — improved with icons
        val infoPaint = Paint().apply {
            color = Color.argb(200, 212, 165, 116)
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }
        if (village.isNotEmpty()) {
            canvas.drawText("📍 $village", 90f, startY + 110f, infoPaint)
        }
        if (phone.isNotEmpty()) {
            canvas.drawText("📞 $phone", 90f, startY + 145f, infoPaint)
        }
    }

    private fun drawDecorativeBottomBorder(canvas: Canvas) {
        val borderPaint = Paint().apply {
            color = GOLD
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        // Bottom decorative pattern — alternating diamonds
        val patternY = CARD_HEIGHT - 55f
        val spacing = 36f
        val count = (CARD_WIDTH / spacing).toInt()
        for (i in 0..count) {
            val x = i * spacing + 18f
            val size = if (i % 2 == 0) 5f else 3.5f
            val alpha = if (i % 2 == 0) 255 else 150
            borderPaint.color = Color.argb(alpha, 218, 165, 32)
            val diamond = Path().apply {
                moveTo(x, patternY - size)
                lineTo(x + size, patternY)
                lineTo(x, patternY + size)
                lineTo(x - size, patternY)
                close()
            }
            canvas.drawPath(diamond, borderPaint)
        }
    }

    private fun drawBranding(canvas: Canvas) {
        val brandPaint = Paint().apply {
            color = Color.argb(140, 218, 165, 32)
            textSize = 28f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Kumbara-Kala • Reviving Tradition",
            CARD_WIDTH / 2f,
            CARD_HEIGHT - 80f,
            brandPaint
        )
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""

        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine = testLine
            } else {
                if (currentLine.isNotEmpty()) lines.add(currentLine)
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) lines.add(currentLine)
        return lines
    }
}
