package com.tensei.ytxtube

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.graphics.drawable.ColorDrawable
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)





val AppRoundedHeavy = FontFamily(
    Font(DeviceFontFamilyName("sans-serif-rounded"), weight = FontWeight.ExtraBold),
    Font(DeviceFontFamilyName("sans-serif-rounded"), weight = FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.ExtraBold),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Bold),
)

val RoundedHeavy: FontFamily
    get() = if (ThemeSettings.useSystemFont) FontFamily.Default else AppRoundedHeavy






data class ThemeChoice(val name: String, val hex: String, val isNew: Boolean = false)

/** Material 3 baseline seed (the reference purple from the M3 spec). */
const val SEED_M3 = "#6750A4"

/** Stored in preferences when the user picks the wallpaper-based (Material You) colours. */
private const val SEED_DYNAMIC_KEY = "dynamic"

/** Static Material 3 theme. The wallpaper-based option is added by the pickers as `null`. */
val THEME_CHOICES = listOf(
    ThemeChoice("Material 3 Ungu", SEED_M3, isNew = true),
    ThemeChoice("Biru Laut", "#0B57D0", isNew = true),
    ThemeChoice("Langit", "#0288D1", isNew = true),
    ThemeChoice("Tosca", "#00897B", isNew = true),
    ThemeChoice("Hijau Daun", "#2E7D32", isNew = true),
    ThemeChoice("Zaitun", "#6B7F2A", isNew = true),
    ThemeChoice("Kuning Madu", "#F9A825", isNew = true),
    ThemeChoice("Jingga", "#EF6C00", isNew = true),
    ThemeChoice("Merah Cabai", "#D32F2F", isNew = true),
    ThemeChoice("Mawar", "#C2185B", isNew = true),
    ThemeChoice("Magenta", "#AB47BC", isNew = true),
    ThemeChoice("Indigo", "#3F51B5", isNew = true),
    ThemeChoice("Sakura", "#E57AA6", isNew = true),
    ThemeChoice("Cokelat", "#795548", isNew = true),
    ThemeChoice("Slate", "#546E7A", isNew = true),
)

private val M3Light = lightColorScheme(
    primary = Color(0xFF6750A4), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF), onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8), onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E4), onTertiaryContainer = Color(0xFF31111D),
    error = Color(0xFFB3261E), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFFEF7FF), onBackground = Color(0xFF1D1B20),
    surface = Color(0xFFFEF7FF), onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE7E0EC), onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E), outlineVariant = Color(0xFFCAC4D0),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF322F35), inverseOnSurface = Color(0xFFF5EFF7),
    inversePrimary = Color(0xFFD0BCFF), surfaceTint = Color(0xFF6750A4),
    surfaceDim = Color(0xFFDED8E1), surfaceBright = Color(0xFFFEF7FF),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF3EDF7), surfaceContainerHigh = Color(0xFFECE6F0),
    surfaceContainerHighest = Color(0xFFE6E0E9),
)

private val M3Dark = darkColorScheme(
    primary = Color(0xFFD0BCFF), onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B), onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC), onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458), onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8), onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48), onTertiaryContainer = Color(0xFFFFD8E4),
    error = Color(0xFFF2B8B5), onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18), onErrorContainer = Color(0xFFF9DEDC),
    background = Color(0xFF141218), onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF141218), onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F), onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99), outlineVariant = Color(0xFF49454F),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE6E0E9), inverseOnSurface = Color(0xFF322F35),
    inversePrimary = Color(0xFF6750A4), surfaceTint = Color(0xFFD0BCFF),
    surfaceDim = Color(0xFF141218), surfaceBright = Color(0xFF3B383E),
    surfaceContainerLowest = Color(0xFF0F0D13), surfaceContainerLow = Color(0xFF1D1B20),
    surfaceContainer = Color(0xFF211F26), surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
)

object ThemeSettings {
    private var prefs: SharedPreferences? = null
    val wallpaperAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** `null` means wallpaper-based Material You colours; otherwise the static Material 3 theme. */
    var seed by mutableStateOf<String?>(null)
        private set

    var mode by mutableStateOf("dark")
        private set
    var useSystemFont by mutableStateOf(false)
        private set

    fun init(context: Context) {
        val p = context.getSharedPreferences("appearance", Context.MODE_PRIVATE).also { prefs = it }
        val stored = p.getString("seed", null)
        seed = when {
            stored == SEED_DYNAMIC_KEY -> if (wallpaperAvailable) null else SEED_M3
            stored != null && THEME_CHOICES.any { it.hex == stored } -> stored
            // Old palettes (YouTube, Cream Rose, Erica...) were removed: everything else maps to Material 3.
            stored != null -> SEED_M3
            else -> if (wallpaperAvailable) null else SEED_M3
        }
        // System and Light were removed: any old value falls back to Dark.
        mode = p.getString("mode", "dark")?.takeIf { it == "amoled" } ?: "dark"
        useSystemFont = p.getBoolean("use_system_font", false)
    }

    fun choose(seedHex: String?) {
        seed = seedHex
        prefs?.edit()?.putString("seed", seedHex ?: SEED_DYNAMIC_KEY)?.apply()
    }

    fun chooseMode(value: String) {
        mode = value
        prefs?.edit()?.putString("mode", value)?.apply()
    }

    fun updateUseSystemFont(enabled: Boolean) {
        useSystemFont = enabled
        prefs?.edit()?.putBoolean("use_system_font", enabled)?.apply()
    }
}

val YTX_THEMES = THEME_CHOICES

fun schemeFor(context: Context, seedHex: String?, dark: Boolean): ColorScheme =
    if (seedHex == null && ThemeSettings.wallpaperAvailable) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (seedHex == null || seedHex == SEED_M3) { if (dark) M3Dark else M3Light }
        else runCatching { Palettes.scheme(seedHex, dark) }.getOrElse { if (dark) M3Dark else M3Light }
    }


@Composable
fun isDarkTheme(): Boolean = when (ThemeSettings.mode) {
    else -> true
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YtxTubeTheme(content: @Composable () -> Unit) {
    val dark = isDarkTheme()
    val isAmoled = ThemeSettings.mode == "amoled"
    val context = LocalContext.current
    val baseScheme = schemeFor(context, ThemeSettings.seed, dark)
    val scheme = if (isAmoled) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF141414),
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF050505),
            surfaceContainer = Color(0xFF0C0C0C),
            surfaceContainerHigh = Color(0xFF141414),
            surfaceContainerHighest = Color(0xFF1E1E1E),
            onBackground = Color(0xFFF5F5F5),
            onSurface = Color(0xFFF5F5F5),
            outlineVariant = Color(0xFF1F1F1F),
        )
    } else baseScheme

    SystemBars(dark, scheme.surface)
    MaterialTheme(colorScheme = scheme, shapes = ExpressiveShapes, typography = Typography()) {
        CompositionLocalProvider(

            LocalRippleConfiguration provides null,


            LocalContentColor provides scheme.onSurface,
            content = content,
        )
    }
}






@Composable
private fun SystemBars(dark: Boolean, windowBg: Color) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val activity = view.context as? ComponentActivity
    SideEffect {
        val window = activity?.window ?: (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        // isAppearanceLightStatusBars = true means DARK icons on LIGHT background
        // isAppearanceLightStatusBars = false means LIGHT/WHITE icons on DARK/AMOLED background
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark
        if (activity != null) {
            val barStyle = if (dark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            }
            runCatching {
                activity.enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                // Re-enforce in case enableEdgeToEdge reset controller flags
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
    }
    DisposableEffect(windowBg) {
        (view.context as? Activity)?.window?.setBackgroundDrawable(ColorDrawable(windowBg.toArgb()))
        onDispose { }
    }
}
