package com.wattagam.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.wattagam.app.R

object WattagamColors {
    val Primary = Color(0xFF225F76)
    val Ink = Color(0xFF193D48)
    val Muted = Color(0xFF4C6770)
    val DrawingBlue = Color(0xFF245CF5)
    val Paper = Color(0xFFF9F9EF)
    val Sky = Color(0xFFE0F0F7)
    val Surface = Color(0xFFFFFFFF)
    val Soft = Color(0xFFEAF4F4)
    val PrimarySoft = Color(0xFFCEE8DA)
    val Border = Color(0xFFCADFD9)
    val Danger = Color(0xFFB93838)
    val DangerSoft = Color(0xFFFFF0ED)

    /** 장소 도장 인주색. 도장 자국에만 쓰고 오류(Danger)와 섞어 쓰지 않는다 */
    val StampInk = Color(0xFF205E7B)
}

object WattagamSpacing {
    val Small = 8.dp
    val Medium = 12.dp
    val Content = 14.dp
    val Screen = 22.dp
}

object WattagamShapes {
    val Small = RoundedCornerShape(12.dp)
    val Field = RoundedCornerShape(14.dp)
    val Button = RoundedCornerShape(topStart = 22.dp, topEnd = 28.dp, bottomEnd = 23.dp, bottomStart = 18.dp)
    val Card: Shape = LiquidShape(30.dp, 17.dp, 35.dp, 20.dp)
    val Landscape: Shape = LiquidShape(31.dp, 64.dp, 37.dp, 52.dp)
    val Pill = RoundedCornerShape(percent = 50)
    val Cookie: Shape = CookieShape()
}

object WattagamSizes {
    val TouchTarget = 48.dp
    val Button = 52.dp
    val TopBar = 56.dp
}

@OptIn(ExperimentalTextApi::class)
private val NotoSansKr = FontFamily(
    Font(R.font.noto_sans_kr, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.noto_sans_kr, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.noto_sans_kr, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.noto_sans_kr, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

// 피그마 글자 간격: 굵은 제목 -2%, 나머지 -0.5%
private fun textStyle(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = NotoSansKr,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = height.sp,
    letterSpacing = if (weight == FontWeight.Bold) (-0.02).em else (-0.005).em,
)

// 컨트롤의 한글·숫자에 같은 위아래 행간을 준다.
private fun labelStyle(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) =
    textStyle(size, height, weight).copy(
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )

private val WattagamTypography = Typography(
    headlineLarge = textStyle(32, 40, FontWeight.Bold),
    headlineSmall = textStyle(24, 32, FontWeight.Bold),
    titleLarge = textStyle(18, 27, FontWeight.Medium),
    titleMedium = textStyle(16, 24, FontWeight.Medium),
    bodyLarge = textStyle(16, 24),
    bodyMedium = textStyle(14, 22),
    bodySmall = textStyle(12, 18),
    labelLarge = labelStyle(15, 22, FontWeight.Medium),
    labelMedium = labelStyle(14, 21, FontWeight.Medium),
    labelSmall = labelStyle(12, 18),
)

@Composable
fun WattagamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = WattagamColors.Primary,
            onPrimary = WattagamColors.Surface,
            primaryContainer = WattagamColors.PrimarySoft,
            onPrimaryContainer = WattagamColors.Primary,
            background = WattagamColors.Sky,
            onBackground = WattagamColors.Ink,
            surface = WattagamColors.Surface,
            onSurface = WattagamColors.Ink,
            surfaceVariant = WattagamColors.Soft,
            onSurfaceVariant = WattagamColors.Muted,
            surfaceContainerHigh = WattagamColors.Soft,
            secondary = WattagamColors.Primary,
            secondaryContainer = WattagamColors.PrimarySoft,
            onSecondaryContainer = WattagamColors.Ink,
            outline = WattagamColors.Border,
            error = WattagamColors.Danger,
            errorContainer = WattagamColors.DangerSoft,
        ),
        typography = WattagamTypography,
        shapes = Shapes(small = WattagamShapes.Small, medium = WattagamShapes.Field, large = RoundedCornerShape(28.dp), extraLarge = RoundedCornerShape(36.dp)),
        content = content,
    )
}
