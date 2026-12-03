package com.wattagam.app.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 물결 테두리 원 · Material 3 Expressive 의 쿠키 모양.
 * 로고, 지도 핀, 순서 표시, 도장처럼 작고 눈에 띄는 표시에만 쓴다.
 */
class CookieShape(
    private val lobes: Int = 9,
    private val depth: Float = 0.075f,
    private val rotationDegrees: Float = -90f,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(cookiePath(size, lobes, depth, rotationDegrees))
}

/** [CookieShape] 의 테두리 선. 도장처럼 선으로 그릴 때 쓴다 */
fun cookiePath(size: Size, lobes: Int = 9, depth: Float = 0.075f, rotationDegrees: Float = -90f): Path {
    val path = Path()
    val steps = lobes * 16
    val rotation = rotationDegrees * PI / 180.0
    for (i in 0..steps) {
        val t = 2.0 * PI * i / steps
        val k = 1f - depth * (1f - cos(lobes * t).toFloat()) / 2f
        val x = size.width / 2f * (1f + k * cos(t + rotation).toFloat())
        val y = size.height / 2f * (1f + k * sin(t + rotation).toFloat())
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
