package com.wattagam.app.feature.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wattagam.app.R
import com.wattagam.app.feature.map.components.PlaceListIconSize
import com.wattagam.app.feature.map.components.PlaceListItem
import com.wattagam.app.ui.components.BottomNavigation
import com.wattagam.app.ui.components.CampusLandmark
import com.wattagam.app.ui.components.MainTab
import com.wattagam.app.ui.components.WalkHeading
import com.wattagam.app.ui.theme.WattagamColors
import com.wattagam.app.ui.theme.WattagamShapes
import com.wattagam.app.ui.theme.WattagamSizes
import com.wattagam.app.ui.theme.WattagamSpacing
import com.wattagam.app.ui.theme.WattagamTheme

data class MapPlaceUiState(
    val id: String,
    val order: Int,
    val name: String,
    val hint: String,
    val stamped: Boolean,
    val latitude: Double,
    val longitude: Double,
)

/** 지도 위 한 점 (위도·경도) */
data class MapPoint(val latitude: Double, val longitude: Double)

data class MapUiState(val places: List<MapPlaceUiState>) {
    val stampedCount: Int get() = places.count { it.stamped }
}

/**
 * 02 · 지도에서 장소 선택.
 * [useKakaoMap] 이면 카카오맵을 쓰고, 아니면(앱 키 없음·지원하지 않는 기기·지도 오류) 산책길 약도를 표시한다.
 */
@Composable
fun MapScreen(
    uiState: MapUiState,
    onPlaceClick: (placeId: String) -> Unit,
    onTabSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    useKakaoMap: Boolean = false,
    myLocation: MapPoint? = null,
) {
    var mapFailed by remember { mutableStateOf(false) }
    Scaffold(
        modifier,
        containerColor = WattagamColors.Sky,
        contentColor = WattagamColors.Ink,
        bottomBar = { BottomNavigation(MainTab.Map, onTabSelect) },
    ) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(horizontal = WattagamSpacing.Screen, vertical = WattagamSpacing.Small),
            verticalArrangement = Arrangement.spacedBy(WattagamSpacing.Medium),
        ) {
            WalkHeading(
                stringResource(R.string.app_name),
                stringResource(R.string.map_summary, uiState.places.size, uiState.stampedCount, uiState.places.size),
            )
            if (useKakaoMap && !mapFailed) {
                KakaoCampusMap(
                    uiState.places, onPlaceClick, onError = { mapFailed = true },
                    Modifier.fillMaxWidth().aspectRatio(1.10f).clip(WattagamShapes.Landscape),
                    myLocation = myLocation,
                )
            } else {
                CampusMap(uiState.places, onPlaceClick)
            }
            Surface(color = Color.Transparent, shape = WattagamShapes.Card) {
                Column(Modifier.padding(horizontal = 2.dp, vertical = WattagamSpacing.Small)) {
                    uiState.places.forEachIndexed { index, place ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = PlaceListIconSize + WattagamSpacing.Medium),
                                color = WattagamColors.Border,
                            )
                        }
                        PlaceListItem(place.order, place.name, place.hint, place.stamped, onClick = { onPlaceClick(place.id) })
                    }
                }
            }
            Text(stringResource(R.string.map_location_note), style = MaterialTheme.typography.bodySmall, color = WattagamColors.Muted)
        }
    }
}

// 피그마 '캠퍼스 안내 지도' 기준 좌표 (364 × 370). 핀 크기 48 = 최소 터치 영역. 코스 순서: 1 310관, 2 도서관, 3 청룡연못
private const val MAP_W = 364f
private const val MAP_H = 370f
private val pinPositions = mapOf(1 to Offset(36f, 174f), 2 to Offset(156f, 106f), 3 to Offset(267f, 70f))

@Composable
private fun CampusMap(places: List<MapPlaceUiState>, onPlaceClick: (String) -> Unit) {
    Surface(
        color = Color(0xFFF0F4F0),
        shape = WattagamShapes.Landscape,
        modifier = Modifier.fillMaxWidth().aspectRatio(1.10f),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val scale = maxWidth / MAP_W
            val verticalScale = maxHeight / MAP_H
            val labelWidth = minOf(maxWidth, 112.dp)
            Image(painterResource(R.drawable.walk_terrain), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            Image(painterResource(R.drawable.bc_puang), null, Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 8.dp).size(54.dp))
            places.forEach { place ->
                val pos = pinPositions[place.order] ?: return@forEach
                val label = stringResource(R.string.map_pin_description, place.name)
                Surface(
                    onClick = { onPlaceClick(place.id) },
                    color = Color(0xFFFFFCED),
                    shape = WattagamShapes.Pill,
                    border = BorderStroke(1.dp, WattagamColors.Border),
                    modifier = Modifier
                        .offset(scale * pos.x, verticalScale * pos.y)
                        .size(WattagamSizes.TouchTarget)
                        .semantics { contentDescription = label },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val landmark = CampusLandmark.forName(place.name)
                        if (landmark != null) Image(painterResource(landmark.illustration), null, Modifier.size(39.dp))
                        else Text(place.order.toString(), style = MaterialTheme.typography.labelMedium)
                    }
                }
                Text(
                    stringResource(R.string.map_landmark, place.order, place.name),
                    style = MaterialTheme.typography.labelSmall,
                    color = WattagamColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(
                        (scale * pos.x + (WattagamSizes.TouchTarget - labelWidth) / 2).coerceIn(0.dp, maxWidth - labelWidth),
                        verticalScale * pos.y + WattagamSizes.TouchTarget,
                    ).width(labelWidth),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 916)
@Preview(showBackground = true, widthDp = 320, heightDp = 720, fontScale = 1.5f)
@Composable
private fun MapPreview() {
    WattagamTheme {
        MapScreen(
            MapUiState(
                listOf("310관", "도서관", "청룡연못").mapIndexed { i, name ->
                    MapPlaceUiState("p$i", i + 1, name, "장소 설명과 공개 기록 보기", stamped = i < 2, latitude = 0.0, longitude = 0.0)
                },
            ),
            onPlaceClick = {},
            onTabSelect = {},
        )
    }
}
