package com.marponlac.logolling.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.marponlac.logolling.R

val Iosevka = FontFamily(
    Font(R.font.iosevka_charon_mono_regular, FontWeight.Normal),
    Font(R.font.iosevka_charon_mono_bold, FontWeight.Bold)
)

val Inter = FontFamily(Font(R.font.inter_regular, FontWeight.Normal))

private fun estilo(tamano: Int, peso: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Iosevka,
    fontSize = tamano.sp,
    fontWeight = peso,
    letterSpacing = 0.sp
)

val Typography = Typography(
    displayLarge = estilo(57, FontWeight.Bold),
    displayMedium = estilo(45, FontWeight.Bold),
    displaySmall = estilo(36, FontWeight.Bold),
    headlineLarge = estilo(32, FontWeight.Bold),
    headlineMedium = estilo(28, FontWeight.Bold),
    headlineSmall = estilo(24, FontWeight.Bold),
    titleLarge = estilo(20, FontWeight.Bold),
    titleMedium = estilo(16, FontWeight.Bold),
    titleSmall = estilo(13, FontWeight.Bold),
    bodyLarge = estilo(20),
    bodyMedium = estilo(16),
    bodySmall = estilo(11),
    labelLarge = estilo(14, FontWeight.Bold),
    labelMedium = estilo(13, FontWeight.Bold),
    labelSmall = estilo(10)
)
