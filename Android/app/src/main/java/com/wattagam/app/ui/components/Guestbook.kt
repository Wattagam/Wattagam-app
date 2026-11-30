package com.wattagam.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.wattagam.app.R
import com.wattagam.app.ui.theme.WattagamColors
import com.wattagam.app.ui.theme.WattagamShapes
import com.wattagam.app.ui.theme.WattagamSpacing
import com.wattagam.app.ui.theme.WattagamTheme

/** 방명록 카드 한 칸 (사진·제목·작성자·작성일). 서버 모델과 분리된 표시용 값 */
data class GuestbookCardUiState(
    val id: String,
    val title: String,
    /** '하늘 · 2026. 10. 27.' 처럼 작성자·작성일 */
    val meta: String,
    /** 서버에 올라간 사진 주소. 샘플 기록은 null 이라 사진 자리만 보인다 */
    val imageUrl: String? = null,
)

/** 사진 자리 (사진이 없거나 불러오는 중일 때) */
@Composable
fun PhotoPlaceholder(modifier: Modifier = Modifier, height: Dp = 120.dp) {
    // 흰 화면과 연한 회색 화면 어디에서도 자리가 보이게 테두리 색을 옅게 깐다
    Surface(modifier.fillMaxWidth().height(height), shape = WattagamShapes.Card, color = WattagamColors.Border.copy(alpha = .5f)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.bc_image), stringResource(R.string.photo_placeholder), Modifier.size(24.dp), tint = WattagamColors.Muted.copy(alpha = .6f))
        }
    }
}

/** 방명록 사진. [url] 이 없거나 불러오지 못하면 사진 자리를 보여준다 */
@Composable
fun GuestbookPhoto(url: String?, contentDescription: String, modifier: Modifier = Modifier, height: Dp = 120.dp) {
    if (url == null) {
        PhotoPlaceholder(modifier, height)
        return
    }
    Box(modifier.fillMaxWidth().height(height).clip(WattagamShapes.Card)) {
        PhotoPlaceholder(height = height)
        AsyncImage(url, contentDescription, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
    }
}

/**
 * 방명록 사진 크게 보기 · 잘리지 않게 사진의 원래 비율 그대로 보여준다.
 * 불러오기 전에는 촬영 기본 비율(9:16)로 자리를 잡고, 세로로 너무 길면 [maxHeight] 에 맞춰 폭을 줄인다.
 */
@Composable
fun GuestbookFullPhoto(url: String?, contentDescription: String, modifier: Modifier = Modifier, maxHeight: Dp = 560.dp) {
    if (url == null) {
        PhotoPlaceholder(modifier, 280.dp)
        return
    }
    var ratio by remember(url) { mutableFloatStateOf(9f / 16f) }
    Box(
        modifier.fillMaxWidth().wrapContentWidth().heightIn(max = maxHeight).aspectRatio(ratio)
            .clip(WattagamShapes.Card).background(WattagamColors.Border.copy(alpha = .5f)),
    ) {
        AsyncImage(
            url, contentDescription, Modifier.matchParentSize(), contentScale = ContentScale.Fit,
            onSuccess = { state ->
                val image = state.result.image
                if (image.width > 0 && image.height > 0) ratio = image.width.toFloat() / image.height
            },
        )
    }
}

/** 방명록 · GuestbookGrid — 공개 기록 2열 */
@Composable
fun GuestbookGrid(items: List<GuestbookCardUiState>, onClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        items.chunked(2).forEachIndexed { rowIndex, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(WattagamSpacing.Content)) {
                row.forEachIndexed { column, item ->
                    GuestbookCard(
                        item,
                        Modifier.weight(if (column == 0) 1.08f else 1f).padding(top = if (column == 1) 21.dp else 0.dp),
                        photoHeight = if (column == rowIndex % 2) 156.dp else 119.dp,
                    ) { onClick(item.id) }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun GuestbookCard(item: GuestbookCardUiState, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GuestbookCard(item, modifier, photoHeight = 120.dp, onClick = onClick)
}

@Composable
private fun GuestbookCard(item: GuestbookCardUiState, modifier: Modifier, photoHeight: Dp, onClick: () -> Unit) {
    Column(
        // 글자까지 리퀴드 모양으로 자르면 왼쪽 아래 글자가 잘린다. 둥근 모양은 사진에만 쓴다
        modifier.clickable(onClick = onClick).padding(bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(WattagamSpacing.Small),
    ) {
        GuestbookPhoto(item.imageUrl, item.title, height = photoHeight)
        Text(item.title, style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(item.meta, style = MaterialTheme.typography.bodySmall, color = WattagamColors.Muted, maxLines = 1)
    }
}

@Preview(showBackground = true, widthDp = 412)
@Preview(showBackground = true, widthDp = 320, fontScale = 1.5f)
@Composable
private fun GuestbookGridPreview() {
    WattagamTheme {
        GuestbookGrid(
            listOf(
                GuestbookCardUiState("1", "햇살까지 기억할 오후", "하늘 · 2026. 10. 27."),
                GuestbookCardUiState("2", "창가에서 보낸 시간", "유진 · 2026. 10. 26."),
                GuestbookCardUiState("3", "우리의 단골 자리", "서연 · 2026. 10. 25."),
            ),
            onClick = {},
            modifier = Modifier.padding(24.dp),
        )
    }
}
