package fr.antoinehory.divination.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.zip.CRC32
import java.util.zip.Deflater
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure-Kotlin JVM generator for Oraknium's Google Play Store assets (512x512 icon and 1024x500 feature graphic).
 *
 * Guarded by `Assume.assumeTrue(System.getProperty("generateStoreAssets") == "true")` so standard
 * `./gradlew :app:testDebugUnitTest` runs remain completely side-effect free.
 * Run `./gradlew :app:testDebugUnitTest -PgenerateStoreAssets=true` to regenerate `docs/play_store_assets/`.
 */
class PlayStoreAssetsGeneratorTest {

    private val deepVoid = 0xFF140328.toInt()
    private val mysticPurple = 0xFF2B0757.toInt()
    private val richViolet = 0xFF471288.toInt()
    private val arcaneIndigo = 0xFF1F0A3D.toInt()
    private val gold = 0xFFFFBF2A.toInt()
    private val warmAmber = 0xFFE59400.toInt()
    private val cream = 0xFFF9F5FF.toInt()
    private val softLavender = 0xFFD9C7FF.toInt()
    private val obsidian = 0xFF18161C.toInt()
    private val darkGlass = 0xFF2A292E.toInt()

    @Test
    fun generatePlayStoreAssetsWhenExplicitlyRequested() {
        Assume.assumeTrue(System.getProperty("generateStoreAssets") == "true")

        val projectRoot = resolveProjectRoot()
        val storeDir = File(projectRoot, "docs/play_store_assets").apply { mkdirs() }

        val iconCanvas = renderStoreIcon512()
        val featureCanvas = renderFeatureGraphic1024x500()

        val storeIconFile = File(storeDir, "play_store_icon_512x512.png")
        val featureGraphicFile = File(storeDir, "play_store_feature_graphic_1024x500.png")

        storeIconFile.writeBytes(iconCanvas.encodePng())
        featureGraphicFile.writeBytes(featureCanvas.encodePng())

        assertEquals(512, iconCanvas.width)
        assertEquals(512, iconCanvas.height)
        assertEquals(1024, featureCanvas.width)
        assertEquals(500, featureCanvas.height)
        assertTrue(storeIconFile.exists() && storeIconFile.length() > 1024)
        assertTrue(featureGraphicFile.exists() && featureGraphicFile.length() > 2048)
    }

    private fun resolveProjectRoot(): File {
        var dir = File(System.getProperty("user.dir") ?: ".").canonicalFile
        repeat(4) {
            if (File(dir, "settings.gradle.kts").exists() || File(dir, "docs").exists()) {
                return dir
            }
            dir = dir.parentFile ?: return dir
        }
        return File(".").canonicalFile
    }

    private fun renderStoreIcon512(): PixelCanvas {
        val c = PixelCanvas(512, 512)
        c.fillVerticalGradient(deepVoid, mysticPurple)
        c.fillRadialGlow(256f, 200f, 240f, 0x3C7C3AED)
        c.fillRadialGlow(256f, 210f, 165f, 0x2AFFBF2A)
        drawStarfield(c, seed = 1983, count = 45, maxY = 380)

        // Outer arcane gold & lavender frames
        c.strokeRoundedRect(12, 12, 488, 488, 72, 10, gold)
        c.strokeRoundedRect(26, 26, 460, 460, 60, 3, 0x80D9C7FF.toInt())

        // Sacred geometry rings behind the Magic 8-Ball
        c.strokeCircle(256f, 212f, 178f, 3f, 0x55FFBF2A)
        c.strokeCircle(256f, 212f, 154f, 2f, 0x45D9C7FF)
        drawSparkle(c, 92f, 120f, 16f, gold)
        drawSparkle(c, 420f, 120f, 16f, gold)
        drawSparkle(c, 108f, 304f, 12f, softLavender)
        drawSparkle(c, 404f, 304f, 12f, softLavender)

        // Flanking mini-emblems: Golden Coin on left, Golden Die on right
        drawGoldCoin(c, 86f, 214f, 40f)
        drawGoldenDie(c, 390, 180, 68)

        // Central Mystic 8-Ball
        drawMagicEightBall(c, 256f, 206f, 118f)

        // Bottom nameplate cartridge
        c.fillRoundedRect(46, 362, 420, 108, 24, 0xEB15032C.toInt())
        c.strokeRoundedRect(46, 362, 420, 108, 24, 4, gold)
        c.strokeRoundedRect(54, 370, 404, 92, 18, 2, 0x60D9C7FF)
        c.drawShadowedCenteredRetroText("ORAKNIUM", 256, 384, 7, gold, 0xFF000000.toInt(), 3)
        c.drawCenteredRetroText("POCKET DIVINATION", 256, 440, 2, cream)

        return c
    }

    private fun renderFeatureGraphic1024x500(): PixelCanvas {
        val c = PixelCanvas(1024, 500)
        c.fillDiagonalGradient(deepVoid, richViolet)
        c.fillRadialGlow(270f, 220f, 340f, 0x26FFBF2A)
        c.fillRadialGlow(790f, 250f, 320f, 0x368C6EFF)
        drawStarfield(c, seed = 2026, count = 85, maxY = 480)

        // Subtle scan-sheen lines
        for (y in 0 until 500 step 5) {
            c.fillRect(0, y, 1024, 1, 0x0B000000)
        }

        // === LEFT COLUMN: HERO BRANDING ===
        c.fillRoundedRect(42, 44, 340, 38, 14, 0xCC1B0638.toInt())
        c.strokeRoundedRect(42, 44, 340, 38, 14, 2, gold)
        c.drawCenteredRetroText("MYSTIC POCKET ORACLE", 212, 55, 2, gold)

        c.drawShadowedRetroText("ORAKNIUM", 42, 114, 10, gold, 0xFF090114.toInt(), 5)
        c.drawThickLine(44f, 206f, 508f, 206f, 4f, 0x99FFBF2A.toInt())

        c.drawShadowedRetroText("DECIDEZ PAR LE HASARD", 44, 228, 3, cream, 0xAA000000.toInt(), 2)
        c.drawShadowedRetroText("SANS PUB  100% HORS LIGNE", 44, 266, 2, softLavender, 0xAA000000.toInt(), 2)

        // Feature pills matching the 4 core games
        drawTagPill(c, 42, 314, 106, 36, arcaneIndigo, gold, "8-BALL")
        drawTagPill(c, 160, 314, 106, 36, arcaneIndigo, softLavender, "PIECE")
        drawTagPill(c, 278, 314, 100, 36, arcaneIndigo, gold, "PFC")
        drawTagPill(c, 390, 314, 106, 36, arcaneIndigo, softLavender, "DES")

        // Bottom banner
        c.fillRoundedRect(42, 380, 454, 68, 20, 0xDD1A0536.toInt())
        c.strokeRoundedRect(42, 380, 454, 68, 20, 3, gold)
        c.drawShadowedCenteredRetroText("SETS DE DES & STATS", 269, 404, 3, cream, 0xAA000000.toInt(), 2)

        // === RIGHT COLUMN: ARCANE SHOWCASE PANEL ===
        val px = 540
        val py = 44
        val pw = 442
        val ph = 412
        c.fillRoundedRect(px, py, pw, ph, 28, 0xCE170530.toInt())
        c.strokeRoundedRect(px, py, pw, ph, 28, 4, gold)
        c.strokeRoundedRect(px + 10, py + 10, pw - 20, ph - 20, 22, 2, 0x55D9C7FF)

        // Sacred rings inside panel
        val centerX = (px + pw / 2).toFloat()
        val centerY = (py + ph / 2).toFloat()
        c.strokeCircle(centerX, centerY, 168f, 2f, 0x40FFBF2A)
        c.strokeCircle(centerX, centerY, 134f, 2f, 0x35D9C7FF)

        // Centerpiece Magic 8-Ball
        drawMagicEightBall(c, centerX, centerY - 12f, 98f)

        // Surrounding 3 emblems: Coin (top-left), D6 (top-right), D20 hexagon (bottom-right), RPS shield (bottom-left)
        drawGoldCoin(c, px + 88f, py + 92f, 44f)
        drawGoldenDie(c, px + pw - 128, py + 52, 78)
        drawD20Emblem(c, px + pw - 90f, py + ph - 86f, 46f)
        drawRpsCard(c, px + 44, py + ph - 128, 92, 88)

        drawSparkle(c, px + 220f, py + 40f, 12f, gold)
        drawSparkle(c, px + 220f, py + ph - 40f, 12f, softLavender)

        // Outer border for the whole feature graphic
        c.strokeRoundedRect(8, 8, 1008, 484, 24, 4, 0x70FFBF2A)

        return c
    }

    private fun drawMagicEightBall(c: PixelCanvas, cx: Float, cy: Float, radius: Float) {
        c.fillCircle(cx + radius * 0.06f, cy + radius * 0.10f, radius * 1.03f, 0x80000000.toInt())
        c.fillShadedBall(cx, cy, radius, darkGlass, obsidian)
        c.strokeCircle(cx, cy, radius, max(3f, radius * 0.045f), gold)

        // Glossy specular crescent at top-left
        c.fillRadialGlow(cx - radius * 0.34f, cy - radius * 0.34f, radius * 0.48f, 0x42FFFFFF)

        // Inner mystic window
        c.fillCircle(cx, cy, radius * 0.50f, 0xFF1B0938.toInt())
        c.strokeCircle(cx, cy, radius * 0.50f, max(2f, radius * 0.03f), 0xAAFFBF2A.toInt())

        // Golden inverted triangle inside window
        val triR = radius * 0.38f
        c.fillTriangle(
            cx - triR * 0.86f, cy - triR * 0.45f,
            cx + triR * 0.86f, cy - triR * 0.45f,
            cx, cy + triR * 0.92f,
            0xFF3E1873.toInt()
        )
        c.drawThickLine(
            cx - triR * 0.86f, cy - triR * 0.45f,
            cx + triR * 0.86f, cy - triR * 0.45f,
            max(2f, radius * 0.03f), gold
        )
        c.drawThickLine(
            cx + triR * 0.86f, cy - triR * 0.45f,
            cx, cy + triR * 0.92f,
            max(2f, radius * 0.03f), gold
        )
        c.drawThickLine(
            cx, cy + triR * 0.92f,
            cx - triR * 0.86f, cy - triR * 0.45f,
            max(2f, radius * 0.03f), gold
        )

        val textScale = max(2, (radius / 22f).toInt())
        c.drawCenteredRetroText("8", cx.toInt(), (cy - textScale * 3.5f).toInt(), textScale, cream)
    }

    private fun drawGoldCoin(c: PixelCanvas, cx: Float, cy: Float, radius: Float) {
        c.fillCircle(cx + 3f, cy + 5f, radius, 0x60000000)
        c.fillShadedBall(cx, cy, radius, gold, warmAmber)
        c.strokeCircle(cx, cy, radius, 3f, cream)
        c.strokeCircle(cx, cy, radius * 0.76f, 2f, 0xFF7A4B00.toInt())
        drawSparkle(c, cx, cy, radius * 0.38f, 0xFF4A2800.toInt())
    }

    private fun drawGoldenDie(c: PixelCanvas, x: Int, y: Int, size: Int) {
        c.fillRoundedRect(x + 4, y + 6, size, size, 16, 0x60000000)
        c.fillRoundedRect(x, y, size, size, 16, darkGlass)
        c.strokeRoundedRect(x, y, size, size, 16, 4, gold)
        val q1 = x + size * 0.28f
        val q2 = x + size * 0.50f
        val q3 = x + size * 0.72f
        val r1 = y + size * 0.28f
        val r2 = y + size * 0.50f
        val r3 = y + size * 0.72f
        val pipR = size * 0.085f
        c.fillCircle(q1, r1, pipR, gold)
        c.fillCircle(q3, r1, pipR, gold)
        c.fillCircle(q2, r2, pipR, cream)
        c.fillCircle(q1, r3, pipR, gold)
        c.fillCircle(q3, r3, pipR, gold)
    }

    private fun drawD20Emblem(c: PixelCanvas, cx: Float, cy: Float, radius: Float) {
        val xs = FloatArray(6)
        val ys = FloatArray(6)
        for (i in 0 until 6) {
            val rad = Math.toRadians((i * 60f - 90f).toDouble())
            xs[i] = cx + radius * cos(rad).toFloat()
            ys[i] = cy + radius * sin(rad).toFloat()
        }
        for (i in 0 until 6) {
            val next = (i + 1) % 6
            c.fillTriangle(cx, cy, xs[i], ys[i], xs[next], ys[next], arcaneIndigo)
        }
        for (i in 0 until 6) {
            val next = (i + 1) % 6
            c.drawThickLine(xs[i], ys[i], xs[next], ys[next], 3f, gold)
            c.drawThickLine(cx, cy, xs[i], ys[i], 1.5f, 0x70D9C7FF)
        }
        c.drawCenteredRetroText("20", cx.toInt(), (cy - 10f).toInt(), 3, cream)
    }

    private fun drawRpsCard(c: PixelCanvas, x: Int, y: Int, w: Int, h: Int) {
        c.fillRoundedRect(x + 4, y + 6, w, h, 14, 0x60000000)
        c.fillRoundedRect(x, y, w, h, 14, arcaneIndigo)
        c.strokeRoundedRect(x, y, w, h, 14, 3, softLavender)
        c.drawCenteredRetroText("P F C", x + w / 2, y + 14, 2, gold)
        c.drawThickLine((x + 18).toFloat(), (y + 40).toFloat(), (x + w - 18).toFloat(), (y + 40).toFloat(), 2f, 0x55FFBF2A)
        c.fillCircle((x + 28).toFloat(), (y + 64).toFloat(), 8f, gold)
        c.fillRoundedRect(x + 42, y + 55, 16, 18, 3, cream)
        c.drawThickLine((x + 68).toFloat(), (y + 56).toFloat(), (x + 78).toFloat(), (y + 72).toFloat(), 3f, softLavender)
        c.drawThickLine((x + 78).toFloat(), (y + 56).toFloat(), (x + 68).toFloat(), (y + 72).toFloat(), 3f, softLavender)
    }

    private fun drawSparkle(c: PixelCanvas, cx: Float, cy: Float, size: Float, argb: Int) {
        c.drawThickLine(cx - size, cy, cx + size, cy, max(2f, size * 0.22f), argb)
        c.drawThickLine(cx, cy - size, cx, cy + size, max(2f, size * 0.22f), argb)
        val diag = size * 0.55f
        c.drawThickLine(cx - diag, cy - diag, cx + diag, cy + diag, max(1.5f, size * 0.14f), argb)
        c.drawThickLine(cx - diag, cy + diag, cx + diag, cy - diag, max(1.5f, size * 0.14f), argb)
    }

    private fun drawStarfield(c: PixelCanvas, seed: Int, count: Int, maxY: Int) {
        val rng = Random(seed)
        repeat(count) {
            val sx = rng.nextInt(16, c.width - 16).toFloat()
            val sy = rng.nextInt(16, maxY).toFloat()
            val sr = rng.nextFloat() * 1.8f + 0.8f
            val col = if (it % 3 == 0) 0x99FFBF2A.toInt() else 0x88F9F5FF.toInt()
            c.fillCircle(sx, sy, sr, col)
        }
    }

    private fun drawTagPill(
        c: PixelCanvas,
        x: Int,
        y: Int,
        w: Int,
        h: Int,
        fill: Int,
        border: Int,
        label: String
    ) {
        c.fillRoundedRect(x, y, w, h, 14, fill)
        c.strokeRoundedRect(x, y, w, h, 14, 2, border)
        c.drawCenteredRetroText(label, x + w / 2, y + (h - 14) / 2, 2, border)
    }

    private class PixelCanvas(val width: Int, val height: Int) {
        private val pixels = IntArray(width * height)

        fun fillVerticalGradient(topArgb: Int, bottomArgb: Int) {
            for (y in 0 until height) {
                val t = y.toFloat() / (height - 1).coerceAtLeast(1)
                val col = lerpColor(topArgb, bottomArgb, t)
                val rowStart = y * width
                for (x in 0 until width) pixels[rowStart + x] = col
            }
        }

        fun fillDiagonalGradient(topLeft: Int, bottomRight: Int) {
            val maxDist = (width + height).toFloat()
            for (y in 0 until height) {
                val rowStart = y * width
                for (x in 0 until width) {
                    val t = (x + y) / maxDist
                    pixels[rowStart + x] = lerpColor(topLeft, bottomRight, t)
                }
            }
        }

        fun fillRadialGlow(cx: Float, cy: Float, radius: Float, argb: Int) {
            val x0 = max(0, (cx - radius).toInt())
            val y0 = max(0, (cy - radius).toInt())
            val x1 = min(width - 1, (cx + radius).toInt())
            val y1 = min(height - 1, (cy + radius).toInt())
            for (y in y0..y1) {
                for (x in x0..x1) {
                    val d = hypot(x - cx, y - cy)
                    if (d < radius) {
                        val falloff = 1f - d / radius
                        blendPixelWithAlpha(x, y, argb, falloff * falloff)
                    }
                }
            }
        }

        fun fillShadedBall(cx: Float, cy: Float, radius: Float, lightCol: Int, shadeCol: Int) {
            val hlX = cx - radius * 0.30f
            val hlY = cy - radius * 0.30f
            val x0 = max(0, (cx - radius - 1).toInt())
            val y0 = max(0, (cy - radius - 1).toInt())
            val x1 = min(width - 1, (cx + radius + 1).toInt())
            val y1 = min(height - 1, (cy + radius + 1).toInt())
            for (y in y0..y1) {
                for (x in x0..x1) {
                    val dist = hypot(x - cx, y - cy)
                    val cov = (radius + 0.5f - dist).coerceIn(0f, 1f)
                    if (cov > 0f) {
                        val shadeT = (hypot(x - hlX, y - hlY) / (radius * 1.45f)).coerceIn(0f, 1f)
                        val col = lerpColor(lightCol, shadeCol, shadeT)
                        blendPixelWithAlpha(x, y, col, cov)
                    }
                }
            }
        }

        fun fillTriangle(
            x1: Float, y1: Float,
            x2: Float, y2: Float,
            x3: Float, y3: Float,
            argb: Int
        ) {
            val minX = max(0, min(x1, min(x2, x3)).toInt() - 1)
            val maxX = min(width - 1, max(x1, max(x2, x3)).toInt() + 1)
            val minY = max(0, min(y1, min(y2, y3)).toInt() - 1)
            val maxY = min(height - 1, max(y1, max(y2, y3)).toInt() + 1)
            val area = (x2 - x1) * (y3 - y1) - (y2 - y1) * (x3 - x1)
            if (abs(area) < 0.001f) return
            val sign = if (area > 0f) 1f else -1f
            for (y in minY..maxY) {
                for (x in minX..maxX) {
                    val px = x + 0.5f
                    val py = y + 0.5f
                    val e1 = ((x2 - x1) * (py - y1) - (y2 - y1) * (px - x1)) * sign
                    val e2 = ((x3 - x2) * (py - y2) - (y3 - y2) * (px - x2)) * sign
                    val e3 = ((x1 - x3) * (py - y3) - (y1 - y3) * (px - x3)) * sign
                    if (e1 >= 0f && e2 >= 0f && e3 >= 0f) {
                        blendPixel(x, y, argb)
                    }
                }
            }
        }

        fun fillRect(rx: Int, ry: Int, rw: Int, rh: Int, argb: Int) {
            val x0 = max(0, rx)
            val y0 = max(0, ry)
            val x1 = min(width, rx + rw)
            val y1 = min(height, ry + rh)
            for (y in y0 until y1) {
                for (x in x0 until x1) blendPixel(x, y, argb)
            }
        }

        fun fillRoundedRect(rx: Int, ry: Int, rw: Int, rh: Int, r: Int, argb: Int) {
            val x0 = max(0, rx)
            val y0 = max(0, ry)
            val x1 = min(width, rx + rw)
            val y1 = min(height, ry + rh)
            for (y in y0 until y1) {
                for (x in x0 until x1) {
                    if (isInsideRoundedRect(x - rx, y - ry, rw, rh, r)) {
                        blendPixel(x, y, argb)
                    }
                }
            }
        }

        fun strokeRoundedRect(rx: Int, ry: Int, rw: Int, rh: Int, r: Int, thickness: Int, argb: Int) {
            val x0 = max(0, rx)
            val y0 = max(0, ry)
            val x1 = min(width, rx + rw)
            val y1 = min(height, ry + rh)
            for (y in y0 until y1) {
                for (x in x0 until x1) {
                    val lx = x - rx
                    val ly = y - ry
                    val outer = isInsideRoundedRect(lx, ly, rw, rh, r)
                    val inner = isInsideRoundedRect(
                        lx - thickness,
                        ly - thickness,
                        rw - thickness * 2,
                        rh - thickness * 2,
                        max(0, r - thickness)
                    )
                    if (outer && !inner) blendPixel(x, y, argb)
                }
            }
        }

        private fun isInsideRoundedRect(lx: Int, ly: Int, rw: Int, rh: Int, r: Int): Boolean {
            if (lx < 0 || ly < 0 || lx >= rw || ly >= rh) return false
            if (r <= 0) return true
            val cx = when {
                lx < r -> r
                lx >= rw - r -> rw - r - 1
                else -> return true
            }
            val cy = when {
                ly < r -> r
                ly >= rh - r -> rh - r - 1
                else -> return true
            }
            val dx = lx - cx
            val dy = ly - cy
            return dx * dx + dy * dy <= r * r
        }

        fun fillCircle(cx: Float, cy: Float, radius: Float, argb: Int) {
            val x0 = max(0, (cx - radius - 1).toInt())
            val y0 = max(0, (cy - radius - 1).toInt())
            val x1 = min(width - 1, (cx + radius + 1).toInt())
            val y1 = min(height - 1, (cy + radius + 1).toInt())
            for (y in y0..y1) {
                for (x in x0..x1) {
                    val dist = hypot(x - cx, y - cy)
                    val coverage = (radius + 0.5f - dist).coerceIn(0f, 1f)
                    if (coverage > 0f) blendPixelWithAlpha(x, y, argb, coverage)
                }
            }
        }

        fun strokeCircle(cx: Float, cy: Float, radius: Float, thickness: Float, argb: Int) {
            val halfT = thickness / 2f
            val x0 = max(0, (cx - radius - halfT - 1).toInt())
            val y0 = max(0, (cy - radius - halfT - 1).toInt())
            val x1 = min(width - 1, (cx + radius + halfT + 1).toInt())
            val y1 = min(height - 1, (cy + radius + halfT + 1).toInt())
            for (y in y0..y1) {
                for (x in x0..x1) {
                    val dist = abs(hypot(x - cx, y - cy) - radius)
                    val coverage = (halfT + 0.5f - dist).coerceIn(0f, 1f)
                    if (coverage > 0f) blendPixelWithAlpha(x, y, argb, coverage)
                }
            }
        }

        fun drawThickLine(x1: Float, y1: Float, x2: Float, y2: Float, thickness: Float, argb: Int) {
            val r = thickness / 2f
            val minX = max(0, (min(x1, x2) - r - 1).toInt())
            val maxX = min(width - 1, (max(x1, x2) + r + 1).toInt())
            val minY = max(0, (min(y1, y2) - r - 1).toInt())
            val maxY = min(height - 1, (max(y1, y2) + r + 1).toInt())
            val dx = x2 - x1
            val dy = y2 - y1
            val lenSq = dx * dx + dy * dy
            for (y in minY..maxY) {
                for (x in minX..maxX) {
                    val t = if (lenSq == 0f) 0f else (((x - x1) * dx + (y - y1) * dy) / lenSq).coerceIn(0f, 1f)
                    val px = x1 + t * dx
                    val py = y1 + t * dy
                    val d = hypot(x - px, y - py)
                    val cov = (r + 0.5f - d).coerceIn(0f, 1f)
                    if (cov > 0f) blendPixelWithAlpha(x, y, argb, cov)
                }
            }
        }

        fun drawShadowedCenteredRetroText(
            text: String,
            cx: Int,
            topY: Int,
            scale: Int,
            argb: Int,
            shadowArgb: Int,
            shadowOffset: Int
        ) {
            val totalW = text.length * 6 * scale - scale
            drawShadowedRetroText(text, cx - totalW / 2, topY, scale, argb, shadowArgb, shadowOffset)
        }

        fun drawShadowedRetroText(
            text: String,
            startX: Int,
            startY: Int,
            scale: Int,
            argb: Int,
            shadowArgb: Int,
            shadowOffset: Int
        ) {
            drawRetroText(text, startX + shadowOffset, startY + shadowOffset, scale, shadowArgb)
            drawRetroText(text, startX, startY, scale, argb)
        }

        fun drawCenteredRetroText(text: String, cx: Int, topY: Int, scale: Int, argb: Int) {
            val totalW = text.length * 6 * scale - scale
            drawRetroText(text, cx - totalW / 2, topY, scale, argb)
        }

        fun drawRetroText(text: String, startX: Int, startY: Int, scale: Int, argb: Int) {
            var cursorX = startX
            for (ch in text.uppercase()) {
                val glyph = FONT_5X7[ch] ?: FONT_5X7[' ']!!
                for (row in 0 until 7) {
                    val bits = glyph[row]
                    for (col in 0 until 5) {
                        if ((bits shr (4 - col)) and 1 == 1) {
                            fillRect(cursorX + col * scale, startY + row * scale, scale, scale, argb)
                        }
                    }
                }
                cursorX += 6 * scale
            }
        }

        private fun blendPixel(x: Int, y: Int, src: Int) {
            blendPixelWithAlpha(x, y, src, 1f)
        }

        private fun blendPixelWithAlpha(x: Int, y: Int, src: Int, factor: Float) {
            val idx = y * width + x
            val sa = (((src ushr 24) and 0xFF) / 255f) * factor
            if (sa <= 0f) return
            val dst = pixels[idx]
            val inv = 1f - sa
            val r = (((src ushr 16) and 0xFF) * sa + ((dst ushr 16) and 0xFF) * inv).toInt().coerceIn(0, 255)
            val g = (((src ushr 8) and 0xFF) * sa + ((dst ushr 8) and 0xFF) * inv).toInt().coerceIn(0, 255)
            val b = ((src and 0xFF) * sa + (dst and 0xFF) * inv).toInt().coerceIn(0, 255)
            pixels[idx] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }

        private fun lerpColor(c0: Int, c1: Int, t: Float): Int {
            val k = t.coerceIn(0f, 1f)
            val r = (((c0 ushr 16) and 0xFF) * (1f - k) + ((c1 ushr 16) and 0xFF) * k).toInt()
            val g = (((c0 ushr 8) and 0xFF) * (1f - k) + ((c1 ushr 8) and 0xFF) * k).toInt()
            val b = ((c0 and 0xFF) * (1f - k) + (c1 and 0xFF) * k).toInt()
            return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }

        fun encodePng(): ByteArray {
            val raw = ByteArray(height * (1 + width * 4))
            var pos = 0
            for (y in 0 until height) {
                raw[pos++] = 0
                val rowStart = y * width
                for (x in 0 until width) {
                    val p = pixels[rowStart + x]
                    raw[pos++] = ((p ushr 16) and 0xFF).toByte()
                    raw[pos++] = ((p ushr 8) and 0xFF).toByte()
                    raw[pos++] = (p and 0xFF).toByte()
                    raw[pos++] = ((p ushr 24) and 0xFF).toByte()
                }
            }

            val compressed = ByteArrayOutputStream()
            val deflater = Deflater(Deflater.DEFAULT_COMPRESSION)
            deflater.setInput(raw)
            deflater.finish()
            val buf = ByteArray(16384)
            while (!deflater.finished()) {
                val count = deflater.deflate(buf)
                compressed.write(buf, 0, count)
            }
            deflater.end()

            val out = ByteArrayOutputStream()
            val dos = DataOutputStream(out)
            dos.write(byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10))

            fun writeChunk(type: String, data: ByteArray) {
                dos.writeInt(data.size)
                val typeBytes = type.toByteArray(StandardCharsets.US_ASCII)
                dos.write(typeBytes)
                dos.write(data)
                val crc = CRC32()
                crc.update(typeBytes)
                crc.update(data)
                dos.writeInt(crc.value.toInt())
            }

            val ihdr = ByteArrayOutputStream()
            DataOutputStream(ihdr).apply {
                writeInt(width)
                writeInt(height)
                writeByte(8)
                writeByte(6)
                writeByte(0)
                writeByte(0)
                writeByte(0)
            }
            writeChunk("IHDR", ihdr.toByteArray())
            writeChunk("IDAT", compressed.toByteArray())
            writeChunk("IEND", ByteArray(0))
            dos.flush()
            return out.toByteArray()
        }
    }

    private companion object {
        val FONT_5X7: Map<Char, IntArray> = mapOf(
            ' ' to intArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
            '-' to intArrayOf(0x00, 0x00, 0x00, 0x1F, 0x00, 0x00, 0x00),
            '%' to intArrayOf(0x18, 0x19, 0x02, 0x04, 0x08, 0x13, 0x03),
            '&' to intArrayOf(0x0C, 0x12, 0x14, 0x08, 0x15, 0x12, 0x0D),
            '0' to intArrayOf(0x0E, 0x11, 0x13, 0x15, 0x19, 0x11, 0x0E),
            '1' to intArrayOf(0x04, 0x0C, 0x04, 0x04, 0x04, 0x04, 0x0E),
            '2' to intArrayOf(0x0E, 0x11, 0x01, 0x02, 0x04, 0x08, 0x1F),
            '8' to intArrayOf(0x0E, 0x11, 0x11, 0x0E, 0x11, 0x11, 0x0E),
            'A' to intArrayOf(0x0E, 0x11, 0x11, 0x1F, 0x11, 0x11, 0x11),
            'B' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x11, 0x11, 0x1E),
            'C' to intArrayOf(0x0E, 0x11, 0x10, 0x10, 0x10, 0x11, 0x0E),
            'D' to intArrayOf(0x1C, 0x12, 0x11, 0x11, 0x11, 0x12, 0x1C),
            'E' to intArrayOf(0x1F, 0x10, 0x10, 0x1E, 0x10, 0x10, 0x1F),
            'F' to intArrayOf(0x1F, 0x10, 0x10, 0x1E, 0x10, 0x10, 0x10),
            'G' to intArrayOf(0x0E, 0x11, 0x10, 0x17, 0x11, 0x11, 0x0F),
            'H' to intArrayOf(0x11, 0x11, 0x11, 0x1F, 0x11, 0x11, 0x11),
            'I' to intArrayOf(0x0E, 0x04, 0x04, 0x04, 0x04, 0x04, 0x0E),
            'K' to intArrayOf(0x11, 0x12, 0x14, 0x18, 0x14, 0x12, 0x11),
            'L' to intArrayOf(0x10, 0x10, 0x10, 0x10, 0x10, 0x10, 0x1F),
            'M' to intArrayOf(0x11, 0x1B, 0x15, 0x15, 0x11, 0x11, 0x11),
            'N' to intArrayOf(0x11, 0x19, 0x15, 0x13, 0x11, 0x11, 0x11),
            'O' to intArrayOf(0x0E, 0x11, 0x11, 0x11, 0x11, 0x11, 0x0E),
            'P' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x10, 0x10, 0x10),
            'R' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x14, 0x12, 0x11),
            'S' to intArrayOf(0x0F, 0x10, 0x10, 0x0E, 0x01, 0x01, 0x1E),
            'T' to intArrayOf(0x1F, 0x04, 0x04, 0x04, 0x04, 0x04, 0x04),
            'U' to intArrayOf(0x11, 0x11, 0x11, 0x11, 0x11, 0x11, 0x0E),
            'V' to intArrayOf(0x11, 0x11, 0x11, 0x11, 0x11, 0x0A, 0x04),
            'Y' to intArrayOf(0x11, 0x11, 0x0A, 0x04, 0x04, 0x04, 0x04),
            'Z' to intArrayOf(0x1F, 0x01, 0x02, 0x04, 0x08, 0x10, 0x1F)
        )
    }
}
