package com.bilatchuk.auctionhouse.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import auction_house.shared.generated.resources.Res
import auction_house.shared.generated.resources.inter
import auction_house.shared.generated.resources.playfair_display
import org.jetbrains.compose.resources.Font

@Composable
fun auctionTypography(): Typography {
    val heading = FontFamily(Font(Res.font.playfair_display))
    val body = FontFamily(Font(Res.font.inter))
    return Typography(
        displayLarge = TextStyle(lineBreak = LineBreak.Heading, fontFamily = heading, fontSize = 64.sp, lineHeight = 68.sp, letterSpacing = (-0.01).em, fontWeight = FontWeight.Medium),
        displayMedium = TextStyle(lineBreak = LineBreak.Heading, fontFamily = heading, fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = (-0.01).em, fontWeight = FontWeight.Medium),
        displaySmall = TextStyle(lineBreak = LineBreak.Heading, fontFamily = heading, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.01).em, fontWeight = FontWeight.SemiBold),
        headlineLarge = TextStyle(lineBreak = LineBreak.Heading, fontFamily = heading, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.01).em, fontWeight = FontWeight.Medium),
        headlineMedium = TextStyle(lineBreak = LineBreak.Heading, fontFamily = heading, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium),
        headlineSmall = TextStyle(lineBreak = LineBreak.Heading, fontFamily = heading, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
        titleLarge = TextStyle(lineBreak = LineBreak.Heading, fontFamily = heading, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = TextStyle(lineBreak = LineBreak.Heading, fontFamily = heading, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
        bodyLarge = TextStyle(lineBreak = LineBreak.Paragraph, hyphens = Hyphens.Auto, fontFamily = body, fontSize = 16.sp, lineHeight = 26.sp, fontWeight = FontWeight.Normal),
        bodyMedium = TextStyle(lineBreak = LineBreak.Paragraph, hyphens = Hyphens.Auto, fontFamily = body, fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
        bodySmall = TextStyle(lineBreak = LineBreak.Paragraph, hyphens = Hyphens.Auto, fontFamily = body, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
        labelLarge = TextStyle(fontFamily = body, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.14.em, fontWeight = FontWeight.Bold),
        labelMedium = TextStyle(fontFamily = body, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.18.em, fontWeight = FontWeight.SemiBold),
        labelSmall = TextStyle(fontFamily = body, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.12.em, fontWeight = FontWeight.SemiBold),
    )
}
