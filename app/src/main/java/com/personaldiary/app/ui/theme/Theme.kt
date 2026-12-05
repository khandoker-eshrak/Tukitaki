package com.personaldiary.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BrandNavy = Color(0xFF1B1F3B)
val BrandCoral = Color(0xFFFF7A59)
val BrandMint = Color(0xFF4FD1A5)
val BrandIndigo = Color(0xFF8EA2FF)

val IncomeGreen = Color(0xFF1EA87D)
val ExpenseRed = BrandCoral
val SavingsBlue = Color(0xFF5D74E6)
val MealAmber = BrandCoral
val LoanPurple = BrandIndigo

val LocalIsDarkTheme = compositionLocalOf { false }

private val LightColors = lightColorScheme(
    primary = Color(0xFF4E63D9),
    onPrimary = Color.White,
    primaryContainer = Color(0xD9E8ECFF),
    onPrimaryContainer = BrandNavy,
    secondary = Color(0xFF1EA87D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xD9DCFCE7),
    onSecondaryContainer = BrandNavy,
    tertiary = BrandCoral,
    background = Color(0xFFF0F4FF),
    surface = Color(0xCCFFFFFF),
    surfaceVariant = Color(0xB3E8ECF8),
    onBackground = BrandNavy,
    onSurface = BrandNavy,
    onSurfaceVariant = Color(0xFF475569),
    error = BrandCoral
)

private val DarkColors = darkColorScheme(
    primary = BrandIndigo,
    onPrimary = BrandNavy,
    primaryContainer = Color(0xCC12172B),
    onPrimaryContainer = Color(0xFFEFF3FF),
    secondary = BrandMint,
    onSecondary = BrandNavy,
    secondaryContainer = Color(0xCC0F2229),
    onSecondaryContainer = Color(0xFFDFFBF1),
    tertiary = BrandCoral,
    background = Color(0xFF060810),
    surface = Color(0xD90C101C),
    surfaceVariant = Color(0xB3151A2B),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = BrandCoral
)

@Composable
fun PersonalDiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}

@Composable
fun GlassBackground(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable BoxScope.() -> Unit
) {
    val brush = if (darkTheme) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF05070E),
                Color(0xFF090D18),
                Color(0xFF0E1322)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEAF0FF),
                Color(0xFFEBFBF5),
                Color(0xFFFFF3EF)
            )
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush),
        content = content
    )
}
