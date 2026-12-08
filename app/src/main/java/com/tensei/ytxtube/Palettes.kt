package com.tensei.ytxtube

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * Expressive Material 3 palettes generated from a single seed colour.
 * Tonal palettes are built in CIELAB (L* is used as the M3 "tone"), with a higher chroma than
 * the baseline TonalSpot scheme so surfaces, tabs and headers visibly pick up the palette.
 */
object Palettes {
    private const val XN = 0.95047
    private const val YN = 1.0
    private const val ZN = 1.08883

    private fun lin(c: Double) = if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    private fun gam(c: Double) = if (c <= 0.0031308) c * 12.92 else 1.055 * c.pow(1 / 2.4) - 0.055
    private fun fInv(t: Double) = if (t * t * t > 0.008856) t * t * t else (t - 16.0 / 116.0) / 7.787

    private fun toLch(argb: Int): Triple<Double, Double, Double> {
        val r = lin(((argb shr 16) and 0xFF) / 255.0)
        val g = lin(((argb shr 8) and 0xFF) / 255.0)
        val b = lin((argb and 0xFF) / 255.0)
        val x = (0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / XN
        val y = (0.2126729 * r + 0.7151522 * g + 0.0721750 * b) / YN
        val z = (0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / ZN
        fun f(t: Double) = if (t > 0.008856) cbrt(t) else 7.787 * t + 16.0 / 116.0
        val fx = f(x); val fy = f(y); val fz = f(z)
        val l = 116 * fy - 16
        val a = 500 * (fx - fy)
        val bb = 200 * (fy - fz)
        var h = Math.toDegrees(atan2(bb, a))
        if (h < 0) h += 360.0
        return Triple(l, hypot(a, bb), h)
    }

    /** Returns the sRGB colour for L/C/h, or null when it is outside the sRGB gamut. */
    private fun tryRgb(l: Double, c: Double, h: Double): Int? {
        val hr = Math.toRadians(h)
        val a = c * cos(hr)
        val b = c * sin(hr)
        val fy = (l + 16) / 116
        val fx = fy + a / 500
        val fz = fy - b / 200
        val x = fInv(fx) * XN
        val y = (if (l > 8) fy * fy * fy else l / 903.3) * YN
        val z = fInv(fz) * ZN
        val r = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z
        val g = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z
        val bl = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z
        val eps = 0.001
        if (r < -eps || r > 1 + eps || g < -eps || g > 1 + eps || bl < -eps || bl > 1 + eps) return null
        fun e(v: Double) = (gam(v.coerceIn(0.0, 1.0)) * 255).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (e(r) shl 16) or (e(g) shl 8) or e(bl)
    }

    private fun tone(h: Double, chroma: Double, l: Double): Color {
        if (l >= 99.5) return Color.White
        if (l <= 0.5) return Color.Black
        var c = chroma
        while (c > 0) {
            tryRgb(l, c, h)?.let { return Color(it) }
            c -= 1.0
        }
        return tryRgb(l, 0.0, h)?.let { Color(it) } ?: Color.Gray
    }

    private class Pal(val h: Double, val c: Double) {
        operator fun get(t: Int) = tone(h, c, t.toDouble())
    }

    private val cache = HashMap<String, ColorScheme>()

    fun scheme(seedHex: String, dark: Boolean): ColorScheme {
        val key = "$seedHex/$dark"
        cache[key]?.let { return it }
        val argb = android.graphics.Color.parseColor(seedHex)
        val (_, seedC, seedH) = toLch(argb)
        val p = Pal(seedH, seedC.coerceIn(52.0, 90.0))
        val s = Pal(seedH + 12, 26.0)
        val t = Pal(seedH + 62, 40.0)
        val n = Pal(seedH, 6.0)
        val nv = Pal(seedH, 11.0)
        val built = if (dark) {
            darkColorScheme(
                primary = p[80], onPrimary = p[20], primaryContainer = p[30], onPrimaryContainer = p[90],
                secondary = s[80], onSecondary = s[20], secondaryContainer = s[30], onSecondaryContainer = s[90],
                tertiary = t[80], onTertiary = t[20], tertiaryContainer = t[30], onTertiaryContainer = t[90],
                error = Color(0xFFF2B8B5), onError = Color(0xFF601410),
                errorContainer = Color(0xFF8C1D18), onErrorContainer = Color(0xFFF9DEDC),
                background = n[6], onBackground = n[90], surface = n[6], onSurface = n[90],
                surfaceVariant = nv[30], onSurfaceVariant = nv[80],
                outline = nv[60], outlineVariant = nv[30], scrim = Color.Black,
                inverseSurface = n[90], inverseOnSurface = n[20], inversePrimary = p[40],
                surfaceTint = p[80], surfaceDim = n[6], surfaceBright = n[24],
                surfaceContainerLowest = n[4], surfaceContainerLow = n[10], surfaceContainer = n[12],
                surfaceContainerHigh = n[17], surfaceContainerHighest = n[22],
            )
        } else {
            lightColorScheme(
                primary = p[40], onPrimary = Color.White, primaryContainer = p[90], onPrimaryContainer = p[10],
                secondary = s[40], onSecondary = Color.White, secondaryContainer = s[90], onSecondaryContainer = s[10],
                tertiary = t[40], onTertiary = Color.White, tertiaryContainer = t[90], onTertiaryContainer = t[10],
                error = Color(0xFFB3261E), onError = Color.White,
                errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF410E0B),
                background = n[98], onBackground = n[10], surface = n[98], onSurface = n[10],
                surfaceVariant = nv[90], onSurfaceVariant = nv[30],
                outline = nv[50], outlineVariant = nv[80], scrim = Color.Black,
                inverseSurface = n[20], inverseOnSurface = n[95], inversePrimary = p[80],
                surfaceTint = p[40], surfaceDim = n[87], surfaceBright = n[98],
                surfaceContainerLowest = Color.White, surfaceContainerLow = n[96], surfaceContainer = n[94],
                surfaceContainerHigh = n[92], surfaceContainerHighest = n[90],
            )
        }
        cache[key] = built
        return built
    }
}
