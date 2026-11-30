package com.wattagam.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wattagam.app.R
import com.wattagam.app.ui.theme.WattagamColors
import com.wattagam.app.ui.theme.WattagamShapes
import com.wattagam.app.ui.theme.WattagamSizes
import com.wattagam.app.ui.theme.WattagamTheme

enum class MainTab { Map, MyPage }

/**
 * 하단 탐색 · BottomNavigation (지도 / 마이페이지). 선택 상태는 현재 화면에서 결정.
 * 선택한 탭은 아이콘과 이름을 연한 민트색으로 묶는다.
 */
@Composable
fun BottomNavigation(selected: MainTab, onSelect: (MainTab) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        shape = WattagamShapes.Pill,
        color = WattagamColors.Surface,
        border = BorderStroke(1.dp, WattagamColors.Border),
    ) {
        Row(Modifier.padding(horizontal = 5.dp, vertical = 4.dp)) {
            TabItem(stringResource(R.string.nav_map), R.drawable.walk_map, selected == MainTab.Map, Modifier.weight(1f)) { onSelect(MainTab.Map) }
            TabItem(stringResource(R.string.nav_mypage), R.drawable.walk_album, selected == MainTab.MyPage, Modifier.weight(1f)) { onSelect(MainTab.MyPage) }
        }
    }
}

@Composable
private fun TabItem(label: String, @DrawableRes icon: Int, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val indicator by animateColorAsState(if (active) WattagamColors.PrimarySoft else Color.Transparent, label = "tabIndicator")
    val ink = if (active) WattagamColors.Primary else WattagamColors.Muted
    Row(
        modifier
            .heightIn(min = WattagamSizes.TouchTarget + 4.dp)
            .clip(WattagamShapes.Pill)
            .background(indicator)
            .selectable(selected = active, onClick = onClick, role = Role.Tab)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(28.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = ink)
    }
}

@Preview(showBackground = true, widthDp = 412)
@Preview(showBackground = true, widthDp = 320, fontScale = 1.5f)
@Composable
private fun BottomNavigationPreview() {
    WattagamTheme { BottomNavigation(MainTab.Map, {}) }
}
