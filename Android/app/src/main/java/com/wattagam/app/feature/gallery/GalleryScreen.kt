package com.wattagam.app.feature.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wattagam.app.R
import com.wattagam.app.ui.components.AppTopBar
import com.wattagam.app.ui.components.ButtonKind
import com.wattagam.app.ui.components.GuestbookCardUiState
import com.wattagam.app.ui.components.GuestbookGrid
import com.wattagam.app.ui.components.LocationStatus
import com.wattagam.app.ui.components.LocationUiState
import com.wattagam.app.ui.components.StatusCard
import com.wattagam.app.ui.components.WalkHeading
import com.wattagam.app.ui.components.WattagamButton
import com.wattagam.app.ui.theme.WattagamSpacing
import com.wattagam.app.ui.theme.WattagamTheme

/** [hasMore] 는 서버에 다음 페이지가 더 있는지 ([items] 는 지금까지 받은 기록) */
data class GalleryUiState(
    val placeName: String,
    val items: List<GuestbookCardUiState>,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
)

private const val PAGE_SIZE = 4 // 피그마: "기록 더 보기 · 4 / 23"

/**
 * 03-A · 공개 갤러리 열람 / 09-A · 업로드 후 장소 갤러리 (같은 화면).
 * 받은 기록을 4개씩 더 보여주고, 다 보여줬는데 서버에 더 있으면 [onLoadMore] 로 다음 페이지를 받는다.
 */
@Composable
fun GalleryScreen(
    uiState: GalleryUiState,
    onBack: () -> Unit,
    onPlaceInfoClick: () -> Unit,
    onWriteClick: () -> Unit,
    onGuestbookClick: (guestbookId: String) -> Unit,
    modifier: Modifier = Modifier,
    locationStatus: LocationUiState? = null,
    onLoadMore: () -> Unit = {},
) {
    var shown by rememberSaveable { mutableIntStateOf(PAGE_SIZE) }
    val visible = uiState.items.take(shown)

    Scaffold(
        modifier,
        topBar = { AppTopBar(stringResource(R.string.gallery_title), stringResource(R.string.back), onBack, Modifier.statusBarsPadding()) },
    ) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(WattagamSpacing.Screen),
            verticalArrangement = Arrangement.spacedBy(WattagamSpacing.Medium),
        ) {
            WalkHeading(uiState.placeName, stringResource(R.string.gallery_description))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val placeInfo: @Composable (Modifier) -> Unit = { buttonModifier ->
                    WattagamButton(stringResource(R.string.gallery_place_info), onPlaceInfoClick, buttonModifier, kind = ButtonKind.Secondary)
                }
                val write: @Composable (Modifier) -> Unit = { buttonModifier ->
                    WattagamButton(stringResource(R.string.place_write), onWriteClick, buttonModifier, loading = locationStatus == LocationUiState.Checking)
                }
                if (maxWidth >= 315.dp && LocalDensity.current.fontScale <= 1.2f) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        placeInfo(Modifier.weight(0.8f))
                        write(Modifier.weight(1.2f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        placeInfo(Modifier.fillMaxWidth())
                        write(Modifier.fillMaxWidth())
                    }
                }
            }
            if (locationStatus != null) LocationStatus(locationStatus, Modifier.fillMaxWidth())
            Text(stringResource(R.string.gallery_public_records), style = MaterialTheme.typography.titleLarge)
            if (visible.isEmpty()) {
                StatusCard(stringResource(R.string.empty_title), stringResource(R.string.empty_body), Modifier.fillMaxWidth())
            } else {
                GuestbookGrid(visible, onGuestbookClick)
            }
            if (shown < uiState.items.size || uiState.hasMore) {
                WattagamButton(
                    // 서버에 더 있으면 전체 수를 모르므로 수 없이 보여준다
                    if (uiState.hasMore) stringResource(R.string.gallery_more_remote)
                    else stringResource(R.string.gallery_more, visible.size, uiState.items.size),
                    onClick = {
                        if (shown >= uiState.items.size) onLoadMore()
                        shown += PAGE_SIZE
                    },
                    modifier = Modifier.fillMaxWidth(),
                    kind = ButtonKind.Text,
                    loading = uiState.loadingMore,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 916)
@Preview(showBackground = true, widthDp = 320, heightDp = 720, fontScale = 1.5f)
@Composable
private fun GalleryPreview() {
    WattagamTheme {
        GalleryScreen(
            GalleryUiState(
                "도서관",
                (1..6).map { GuestbookCardUiState("g$it", "도서관의 오후 $it", "유진 · 2026. 10. 2$it.") },
            ),
            onBack = {}, onPlaceInfoClick = {}, onWriteClick = {}, onGuestbookClick = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 916, name = "빈 목록")
@Composable
private fun GalleryEmptyPreview() {
    WattagamTheme {
        GalleryScreen(GalleryUiState("310관", emptyList()), onBack = {}, onPlaceInfoClick = {}, onWriteClick = {}, onGuestbookClick = {})
    }
}
