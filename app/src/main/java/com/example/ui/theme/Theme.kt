package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class LingoExtendedColors(
    val border: Color,
    val correctBg: Color,
    val correctBorder: Color,
    val correctText: Color,
    val wrongBg: Color,
    val wrongBorder: Color,
    val wrongText: Color,
    val selectedBg: Color,
    val selectedBorder: Color,
    val selectedText: Color,
    val disabledBg: Color,
    val disabledShadow: Color,
    val disabledText: Color,
    val royalBlue: Color,
    val royalBlueDark: Color,
    val amberGold: Color,
    val amberGoldDark: Color,
    val amberGoldSoft: Color,
    val emerald: Color,
    val emeraldDark: Color,
    val coral: Color,
    val coralDark: Color,
    val indigo: Color,
    val indigoDark: Color,
    val teal: Color,
    val tealDark: Color,
    val navyDeep: Color,
    val navyContainer: Color,
    val warmCream: Color,
    val violetSoft: Color,
    val skyCyan: Color,
    val skyCyanDark: Color,
    val skyCyanSoft: Color,
    val berryRose: Color,
    val berryRoseDark: Color,
    val berryRoseSoft: Color,
    val isDark: Boolean
)

val LocalLingoColors = staticCompositionLocalOf {
    LingoExtendedColors(
        border = LightBorder,
        correctBg = EmeraldTealSoft,
        correctBorder = EmeraldTeal,
        correctText = EmeraldTealDark,
        wrongBg = CoralSoft,
        wrongBorder = CoralWrong,
        wrongText = CoralWrongDark,
        selectedBg = CoralFlameSoft,
        selectedBorder = CoralFlame,
        selectedText = CoralFlameDark,
        disabledBg = LightDisabled,
        disabledShadow = LightDisabledShadow,
        disabledText = LightDisabledText,
        royalBlue = CoralFlame,
        royalBlueDark = CoralFlameDark,
        amberGold = MarigoldAmber,
        amberGoldDark = MarigoldAmberDark,
        amberGoldSoft = MarigoldAmberSoft,
        emerald = EmeraldTeal,
        emeraldDark = EmeraldTealDark,
        coral = CoralFlame,
        coralDark = CoralFlameDark,
        indigo = ElectricViolet,
        indigoDark = ElectricVioletDark,
        teal = EmeraldTeal,
        tealDark = EmeraldTealDark,
        navyDeep = MidnightNavy,
        navyContainer = MidnightNavyDeep,
        warmCream = LightBackground,
        violetSoft = ElectricVioletSoft,
        skyCyan = SkyCyan,
        skyCyanDark = SkyCyanDark,
        skyCyanSoft = SkyCyanSoft,
        berryRose = BerryRose,
        berryRoseDark = BerryRoseDark,
        berryRoseSoft = BerryRoseSoft,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CoralFlame,
    onPrimary = Color.White,
    primaryContainer = CoralFlameSoft,
    onPrimaryContainer = CoralFlameDark,
    secondary = EmeraldTeal,
    onSecondary = Color.White,
    secondaryContainer = EmeraldTealSoft,
    onSecondaryContainer = EmeraldTealDark,
    tertiary = ElectricViolet,
    onTertiary = Color.White,
    tertiaryContainer = ElectricVioletSoft,
    onTertiaryContainer = ElectricVioletDark,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = CoralWrong,
    onError = Color.White,
    errorContainer = CoralSoft,
    onErrorContainer = CoralWrongDark
)

private val DarkColorScheme = darkColorScheme(
    primary = CoralFlame,
    onPrimary = Color.White,
    primaryContainer = CoralTintDark,
    onPrimaryContainer = CoralFlameSoft,
    secondary = EmeraldTeal,
    onSecondary = Color.White,
    secondaryContainer = EmeraldTintDark,
    onSecondaryContainer = EmeraldTealSoft,
    tertiary = ElectricViolet,
    onTertiary = Color.White,
    tertiaryContainer = ElectricVioletTintDark,
    onTertiaryContainer = ElectricVioletSoft,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = CoralWrong,
    onError = Color.White,
    errorContainer = BerryTintDark,
    onErrorContainer = CoralSoft
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LingoHopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        LingoExtendedColors(
            border = DarkBorder,
            correctBg = EmeraldTintDark,
            correctBorder = EmeraldTeal,
            correctText = EmeraldTealSoft,
            wrongBg = BerryTintDark,
            wrongBorder = CoralWrong,
            wrongText = CoralSoft,
            selectedBg = CoralTintDark,
            selectedBorder = CoralFlame,
            selectedText = CoralFlameSoft,
            disabledBg = DarkDisabled,
            disabledShadow = DarkDisabledShadow,
            disabledText = DarkDisabledText,
            royalBlue = CoralFlame,
            royalBlueDark = CoralFlameDark,
            amberGold = MarigoldAmber,
            amberGoldDark = MarigoldAmberSoft,
            amberGoldSoft = MarigoldTintDark,
            emerald = EmeraldTeal,
            emeraldDark = EmeraldTealDark,
            coral = CoralFlame,
            coralDark = CoralFlameDark,
            indigo = ElectricViolet,
            indigoDark = ElectricVioletDark,
            teal = EmeraldTeal,
            tealDark = EmeraldTealDark,
            navyDeep = MidnightNavyDeep,
            navyContainer = MidnightNavy,
            warmCream = LightBackground,
            violetSoft = ElectricVioletTintDark,
            skyCyan = SkyCyan,
            skyCyanDark = SkyCyanDark,
            skyCyanSoft = SkyCyanSoft,
            berryRose = BerryRose,
            berryRoseDark = BerryRoseDark,
            berryRoseSoft = BerryTintDark,
            isDark = true
        )
    } else {
        LingoExtendedColors(
            border = LightBorder,
            correctBg = EmeraldTealSoft,
            correctBorder = EmeraldTeal,
            correctText = EmeraldTealDark,
            wrongBg = CoralSoft,
            wrongBorder = CoralWrong,
            wrongText = CoralWrongDark,
            selectedBg = CoralFlameSoft,
            selectedBorder = CoralFlame,
            selectedText = CoralFlameDark,
            disabledBg = LightDisabled,
            disabledShadow = LightDisabledShadow,
            disabledText = LightDisabledText,
            royalBlue = CoralFlame,
            royalBlueDark = CoralFlameDark,
            amberGold = MarigoldAmber,
            amberGoldDark = MarigoldAmberDark,
            amberGoldSoft = MarigoldAmberSoft,
            emerald = EmeraldTeal,
            emeraldDark = EmeraldTealDark,
            coral = CoralFlame,
            coralDark = CoralFlameDark,
            indigo = ElectricViolet,
            indigoDark = ElectricVioletDark,
            teal = EmeraldTeal,
            tealDark = EmeraldTealDark,
            navyDeep = MidnightNavy,
            navyContainer = MidnightNavyDeep,
            warmCream = LightBackground,
            violetSoft = ElectricVioletSoft,
            skyCyan = SkyCyan,
            skyCyanDark = SkyCyanDark,
            skyCyanSoft = SkyCyanSoft,
            berryRose = BerryRose,
            berryRoseDark = BerryRoseDark,
            berryRoseSoft = BerryRoseSoft,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalLingoColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
