package cat.fukuchan.yesno.core.ui.design

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont

private val provider =
    GoogleFont.Provider(
        providerAuthority = "com.google.android.gms.fonts",
        providerPackage = "com.google.android.gms",
        certificates = R.array.com_google_android_gms_fonts_certs,
    )

private val googleSansFlex = FontFamily(Font(GoogleFont("Google Sans Flex"), provider))

private val defaultTypography = Typography()

private val typography =
    Typography(
        displayLarge = defaultTypography.displayLarge.copy(fontFamily = googleSansFlex),
        displayMedium = defaultTypography.displayMedium.copy(fontFamily = googleSansFlex),
        displaySmall = defaultTypography.displaySmall.copy(fontFamily = googleSansFlex),
        headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = googleSansFlex),
        headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = googleSansFlex),
        headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = googleSansFlex),
        titleLarge = defaultTypography.titleLarge.copy(fontFamily = googleSansFlex),
        titleMedium = defaultTypography.titleMedium.copy(fontFamily = googleSansFlex),
        titleSmall = defaultTypography.titleSmall.copy(fontFamily = googleSansFlex),
        bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = googleSansFlex),
        bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = googleSansFlex),
        bodySmall = defaultTypography.bodySmall.copy(fontFamily = googleSansFlex),
        labelLarge = defaultTypography.labelLarge.copy(fontFamily = googleSansFlex),
        labelMedium = defaultTypography.labelMedium.copy(fontFamily = googleSansFlex),
        labelSmall = defaultTypography.labelSmall.copy(fontFamily = googleSansFlex),
    )

@Composable
fun YesNoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> darkColorScheme()
            else -> lightColorScheme()
        }

    MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
}
