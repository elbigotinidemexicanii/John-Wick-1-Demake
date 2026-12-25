package com.example.game.render

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Low-resolution integer pixel rasterizer for crisp retro pixel art
 * matching the bold-outlined chibi gameplay sprites and detailed
 * waist-up RPG conversation portraits.
 */
class PixelBuffer(val width: Int, val height: Int) {
    val pixels = IntArray(width * height)

    fun clear() {
        pixels.fill(0)
    }

    fun set(x: Int, y: Int, color: Int) {
        if (x in 0 until width && y in 0 until height) {
            pixels[y * width + x] = color
        }
    }

    fun get(x: Int, y: Int): Int {
        return if (x in 0 until width && y in 0 until height) pixels[y * width + x] else 0
    }

    fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) {
        for (py in y until y + h) {
            for (px in x until x + w) {
                set(px, py, color)
            }
        }
    }

    fun rectDither(x: Int, y: Int, w: Int, h: Int, color: Int, phase: Int = 0) {
        for (py in y until y + h) {
            for (px in x until x + w) {
                if ((px + py + phase) % 2 == 0) set(px, py, color)
            }
        }
    }

    fun hline(x0: Int, x1: Int, y: Int, color: Int) {
        val a = minOf(x0, x1)
        val b = maxOf(x0, x1)
        for (x in a..b) set(x, y, color)
    }

    fun vline(x: Int, y0: Int, y1: Int, color: Int) {
        val a = minOf(y0, y1)
        val b = maxOf(y0, y1)
        for (y in a..b) set(x, y, color)
    }

    fun line(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) {
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val dy = -abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        while (true) {
            set(cx, cy, color)
            if (cx == x1 && cy == y1) break
            val e2 = 2 * err
            if (e2 >= dy) {
                err += dy
                cx += sx
            }
            if (e2 <= dx) {
                err += dx
                cy += sy
            }
        }
    }

    fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float, color: Int) {
        val x0 = (cx - rx - 1).roundToInt()
        val x1 = (cx + rx + 1).roundToInt()
        val y0 = (cy - ry - 1).roundToInt()
        val y1 = (cy + ry + 1).roundToInt()
        for (y in y0..y1) {
            for (x in x0..x1) {
                val nx = (x - cx) / rx
                val ny = (y - cy) / ry
                if (nx * nx + ny * ny <= 1.0f) {
                    set(x, y, color)
                }
            }
        }
    }

    fun roundRect(x: Int, y: Int, w: Int, h: Int, r: Int, color: Int) {
        for (py in y until y + h) {
            for (px in x until x + w) {
                val dx = when {
                    px < x + r -> (x + r) - px
                    px > x + w - 1 - r -> px - (x + w - 1 - r)
                    else -> 0
                }
                val dy = when {
                    py < y + r -> (y + r) - py
                    py > y + h - 1 - r -> py - (y + h - 1 - r)
                    else -> 0
                }
                if (dx * dx + dy * dy <= r * r + 1) {
                    set(px, py, color)
                }
            }
        }
    }

    fun polygon(points: List<Pair<Int, Int>>, color: Int) {
        if (points.size < 3) return
        val minY = points.minOf { it.second }.coerceAtLeast(0)
        val maxY = points.maxOf { it.second }.coerceAtMost(height - 1)
        val nodes = mutableListOf<Int>()
        for (y in minY..maxY) {
            nodes.clear()
            var j = points.lastIndex
            for (i in points.indices) {
                val yi = points[i].second
                val yj = points[j].second
                val xi = points[i].first
                val xj = points[j].first
                if ((yi < y && yj >= y) || (yj < y && yi >= y)) {
                    val x = xi + ((y - yi).toFloat() / (yj - yi).toFloat() * (xj - xi)).roundToInt()
                    nodes.add(x)
                }
                j = i
            }
            nodes.sort()
            var i = 0
            while (i + 1 < nodes.size) {
                hline(nodes[i], nodes[i + 1], y, color)
                i += 2
            }
        }
    }

    fun circleRing(cx: Float, cy: Float, radius: Float, thickness: Float, color: Int) {
        val x0 = (cx - radius - thickness).roundToInt()
        val x1 = (cx + radius + thickness).roundToInt()
        val y0 = (cy - radius - thickness).roundToInt()
        val y1 = (cy + radius + thickness).roundToInt()
        for (y in y0..y1) {
            for (x in x0..x1) {
                val d = sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy))
                if (d >= radius - thickness * 0.5f && d <= radius + thickness * 0.5f) {
                    set(x, y, color)
                }
            }
        }
    }

    /**
     * Adds crisp 1px dark retro outline around opaque pixels (4-neighborhood).
     * Mirrors the exact visual pop of both reference images!
     */
    fun applyOutline(outlineColor: Int) {
        val copy = pixels.copyOf()
        for (y in 0 until height) {
            for (x in 0 until width) {
                if ((copy[y * width + x] ushr 24) == 0) {
                    val hasNeighbor =
                        (x > 0 && (copy[y * width + (x - 1)] ushr 24) != 0) ||
                        (x < width - 1 && (copy[y * width + (x + 1)] ushr 24) != 0) ||
                        (y > 0 && (copy[(y - 1) * width + x] ushr 24) != 0) ||
                        (y < height - 1 && (copy[(y + 1) * width + x] ushr 24) != 0)
                    if (hasNeighbor) {
                        pixels[y * width + x] = outlineColor
                    }
                }
            }
        }
    }

    fun toImageBitmap(): ImageBitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, width, 0, 0, width, height)
        return bmp.asImageBitmap()
    }
}

fun argb(hex: Long): Int = hex.toInt()
