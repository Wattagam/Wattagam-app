package com.wattagam.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wattagam.app.R
import com.wattagam.app.ui.theme.WattagamColors
import com.wattagam.app.ui.theme.WattagamShapes
import com.wattagam.app.ui.theme.WattagamSpacing
import com.wattagam.app.ui.theme.WattagamTheme
import com.wattagam.app.ui.theme.cookiePath

internal enum class CampusLandmark(
    @param:DrawableRes val illustration: Int,
    @param:DrawableRes val earnedSeal: Int,
    @param:DrawableRes val emptySeal: Int,
) {
    Gate(R.drawable.walk_gate, R.drawable.seal_walk_gate_on, R.drawable.seal_walk_gate_off),
    Library(R.drawable.walk_library, R.drawable.seal_walk_library_on, R.drawable.seal_walk_library_off),
    Pond(R.drawable.walk_pond, R.drawable.seal_walk_pond_on, R.drawable.seal_walk_pond_off),
    Building(R.drawable.walk_building, R.drawable.seal_walk_building_on, R.drawable.seal_walk_building_off);

    companion object {
        fun forName(name: String): CampusLandmark? = when (name.trim()) {
            "정문" -> Gate
            "도서관", "중앙도서관" -> Library
            "청룡탕", "청룡연못" -> Pond
            "310관" -> Building
            else -> null
        }
    }
}

@Composable
fun PlaceStamp(name: String, earned: Boolean, modifier: Modifier = Modifier, size: Dp = 64.dp, showName: Boolean = true) {
    val description = stringResource(if (earned) R.string.stamp_earned_description else R.string.stamp_empty_description, name)
    val landmark = CampusLandmark.forName(name)
    val ink = if (earned) WattagamColors.StampInk else WattagamColors.Border
    BoxWithConstraints(
        modifier
            .size(size)
            .rotate(if (earned && landmark == null) -8f else 0f)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (landmark != null) {
            Image(painterResource(if (earned) landmark.earnedSeal else landmark.emptySeal), null, Modifier.matchParentSize())
        } else {
            Canvas(Modifier.matchParentSize()) {
                val outer = this.size.minDimension / 2
                // 바깥 테두리는 물결 모양 인장 (로고와 같은 쿠키 모양), 안쪽은 원
                val seal = outer * 2 * (if (earned) 0.94f else 0.92f)
                translate((this.size.width - seal) / 2, (this.size.height - seal) / 2) {
                    val rim = cookiePath(Size(seal, seal), lobes = 12, depth = 0.06f)
                    if (earned) {
                        drawPath(rim, ink, style = Stroke(outer * 0.09f))
                    } else {
                        drawPath(
                            rim, ink,
                            style = Stroke(outer * 0.05f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(outer * 0.16f, outer * 0.12f))),
                        )
                    }
                }
                if (earned) drawCircle(ink, radius = outer * 0.76f, style = Stroke(outer * 0.04f))
            }
        }
        if (showName) {
            val side = minOf(maxWidth, maxHeight)
            // 도안에서 책 그림 아래와 물결 테두리 사이가 가장 좁은 자리다.
            val illustrated = landmark != null
            val labelWidth = side * if (illustrated) 0.48f else 0.60f
            val labelHeight = side * if (illustrated) 0.15f else 0.27f
            val maxFontSize = with(LocalDensity.current) {
                (side * if (illustrated) 0.13f else 0.19f).toSp().value.coerceAtLeast(1f).sp
            }
            Box(
                Modifier.offset(y = if (illustrated) side * 0.20f else 0.dp).size(labelWidth, labelHeight),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = name,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (earned) WattagamColors.StampInk else WattagamColors.Muted,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = TextUnit.Unspecified,
                    ),
                    autoSize = TextAutoSize.StepBased(minFontSize = 1.sp, maxFontSize = maxFontSize, stepSize = 0.25.sp),
                    softWrap = false,
                    maxLines = 1,
                )
            }
        }
    }
}

data class StampUiState(val placeId: String, val name: String, val earned: Boolean)

/** 등록된 장소별 획득 상태. 좁은 화면에서는 다음 줄로 이어진다. */
@Composable
fun StampBoard(stamps: List<StampUiState>, modifier: Modifier = Modifier) {
    Surface(modifier, color = WattagamColors.Paper, shape = WattagamShapes.Card, border = BorderStroke(1.dp, WattagamColors.Border)) {
        Column(Modifier.padding(WattagamSpacing.Content), verticalArrangement = Arrangement.spacedBy(WattagamSpacing.Medium)) {
            Text(stringResource(R.string.stamp_count, stamps.count { it.earned }, stamps.size), style = MaterialTheme.typography.labelMedium)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val gap = 4.dp
                val columns = stamps.size.coerceIn(1, 4)
                val largeType = LocalDensity.current.fontScale > 1.35f
                val slot = ((maxWidth - gap * (columns - 1)) / columns).coerceIn(68.dp, 95.dp)
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    stamps.forEach { stamp ->
                        val description = stringResource(if (stamp.earned) R.string.stamp_earned_description else R.string.stamp_empty_description, stamp.name)
                        Column(
                            Modifier.width(slot).clearAndSetSemantics { contentDescription = description },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            PlaceStamp(stamp.name, stamp.earned, size = slot)
                            if (largeType) Text(stamp.name, style = MaterialTheme.typography.labelMedium)
                            Text(
                                stringResource(if (stamp.earned) R.string.earned else R.string.unearned),
                                style = MaterialTheme.typography.labelSmall, color = WattagamColors.Muted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Preview(showBackground = true, widthDp = 320, fontScale = 1.5f)
@Composable
private fun StampBoardPreview() {
    WattagamTheme {
        StampBoard(
            listOf(
                StampUiState("310", "310관", true), StampUiState("library", "도서관", true),
                StampUiState("pond", "청룡연못", false),
            ),
            Modifier.padding(16.dp),
        )
    }
}
