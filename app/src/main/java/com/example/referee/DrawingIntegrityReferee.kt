package com.example.referee

import com.example.viewmodel.DrawStroke
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class DrawingVerdict(
    val isValid: Boolean,
    val strokeCount: Int,
    val inkUsedRatio: Float,
    val warningMessage: String? = null,
    val isBlocked: Boolean = false
)

/**
 * 100% offline Drawing Integrity Referee for Telestrations & Draw/Sketch variants:
 * - Detects blank / near-empty canvases
 * - Detects likely letter/number writing (many small horizontally-aligned glyph strokes)
 * - Enforces optional stroke/ink budget
 */
object DrawingIntegrityReferee {

    fun evaluate(
        strokes: List<DrawStroke>,
        maxStrokes: Int = 60,
        minPathLength: Float = 0.08f
    ): DrawingVerdict {
        if (strokes.isEmpty()) {
            return DrawingVerdict(
                isValid = false,
                strokeCount = 0,
                inkUsedRatio = 0f,
                warningMessage = "Canvas is blank — draw a picture before submitting!",
                isBlocked = true
            )
        }

        var totalLength = 0f
        var minX = 1f
        var maxX = 0f
        var minY = 1f
        var maxY = 0f

        data class StrokeBox(val w: Float, val h: Float, val cy: Float)
        val boxes = mutableListOf<StrokeBox>()

        for (st in strokes) {
            if (st.points.isEmpty()) continue
            var sMinX = 1f
            var sMaxX = 0f
            var sMinY = 1f
            var sMaxY = 0f
            for (i in st.points.indices) {
                val (x, y) = st.points[i]
                sMinX = min(sMinX, x)
                sMaxX = max(sMaxX, x)
                sMinY = min(sMinY, y)
                sMaxY = max(sMaxY, y)
                if (i > 0) {
                    val (px, py) = st.points[i - 1]
                    totalLength += hypot(x - px, y - py)
                }
            }
            minX = min(minX, sMinX)
            maxX = max(maxX, sMaxX)
            minY = min(minY, sMinY)
            maxY = max(maxY, sMaxY)
            boxes.add(StrokeBox(w = sMaxX - sMinX, h = sMaxY - sMinY, cy = (sMinY + sMaxY) * 0.5f))
        }

        val inkRatio = (strokes.size.toFloat() / maxStrokes.toFloat()).coerceIn(0f, 1f)
        val spanArea = (maxX - minX) * (maxY - minY)

        if (totalLength < minPathLength || spanArea < 0.006f) {
            return DrawingVerdict(
                isValid = false,
                strokeCount = strokes.size,
                inkUsedRatio = inkRatio,
                warningMessage = "Drawing is too tiny — add more detail!",
                isBlocked = true
            )
        }

        // Heuristic for handwritten letters/numbers: >= 5 small glyph-sized strokes aligned in a narrow band
        if (boxes.size >= 5) {
            val smallGlyphs = boxes.filter { it.w in 0.015f..0.14f && it.h in 0.025f..0.18f }
            if (smallGlyphs.size >= 5) {
                val avgCy = smallGlyphs.map { it.cy }.average().toFloat()
                val alignedCount = smallGlyphs.count { kotlin.math.abs(it.cy - avgCy) < 0.12f }
                if (alignedCount >= 5) {
                    return DrawingVerdict(
                        isValid = true,
                        strokeCount = strokes.size,
                        inkUsedRatio = inkRatio,
                        warningMessage = "Referee warning: looks like text/letters — draw pictures only!",
                        isBlocked = false
                    )
                }
            }
        }

        if (strokes.size > maxStrokes) {
            return DrawingVerdict(
                isValid = true,
                strokeCount = strokes.size,
                inkUsedRatio = 1f,
                warningMessage = "Ink budget reached ($maxStrokes strokes max).",
                isBlocked = false
            )
        }

        return DrawingVerdict(
            isValid = true,
            strokeCount = strokes.size,
            inkUsedRatio = inkRatio,
            warningMessage = null,
            isBlocked = false
        )
    }
}
