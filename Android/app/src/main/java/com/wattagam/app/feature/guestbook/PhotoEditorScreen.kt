package com.wattagam.app.feature.guestbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wattagam.app.R
import com.wattagam.app.feature.write.EDITOR_ASPECT
import com.wattagam.app.feature.write.PHOTO_MAX_SCREEN_FRACTION
import com.wattagam.app.ui.components.*
import com.wattagam.app.ui.theme.*

enum class DrawingTool { Pen, Eraser }
enum class DrawingColor { Blue, Black, Red, Yellow, Green }
data class PhotoEditorUiState(val placeName: String, val tool: DrawingTool = DrawingTool.Pen, val color: DrawingColor = DrawingColor.Yellow)

@Composable
fun PhotoEditorScreen(state: PhotoEditorUiState, onBack: () -> Unit, onClear: () -> Unit, onTool: (DrawingTool) -> Unit, onColor: (DrawingColor) -> Unit,
    onAddText: () -> Unit, onDone: () -> Unit, modifier: Modifier = Modifier,
    /** 사진 전체 비율 (가로/세로). 꾸미는 영역을 이 비율로 만들어 사진이 잘리지 않게 한다 */
    photoAspect: Float = EDITOR_ASPECT,
    canvas: @Composable (Modifier) -> Unit,
) {
    FocusStudioScaffold(stringResource(R.string.bc_editor_title), onBack, modifier,
        action = { TextButton(onClick = onClear) { Text(stringResource(R.string.bc_clear_drawing), style = MaterialTheme.typography.bodySmall) } },
        bottom = { StudioPrimaryButton(stringResource(R.string.bc_studio_next), onDone) },
    ) {
        StudioLocation(state.placeName)
        // 세로로 긴 사진이 아래 도구를 화면 밖으로 밀지 않게 높이를 제한하고 가운데에 둔다
        val maxCanvasHeight = LocalConfiguration.current.screenHeightDp.dp * PHOTO_MAX_SCREEN_FRACTION
        canvas(Modifier.fillMaxWidth().wrapContentWidth().heightIn(max = maxCanvasHeight).aspectRatio(photoAspect))
        val symbolHeight = with(LocalDensity.current) { MaterialTheme.typography.titleLarge.lineHeight.toDp().coerceAtLeast(20.dp) }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DrawingTool.entries.forEach { tool ->
                Column(Modifier.weight(1f).heightIn(min = 64.dp).clip(WattagamShapes.Field)
                    .background(if (tool == state.tool) StudioColors.Surface else Color.Transparent)
                    .selectable(tool == state.tool, role = Role.RadioButton, onClick = { onTool(tool) }).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)) {
                    Box(Modifier.height(symbolHeight), contentAlignment = Alignment.Center) {
                        Icon(painterResource(if (tool == DrawingTool.Pen) R.drawable.bc_pen else R.drawable.bc_eraser), null,
                            Modifier.size(20.dp), tint = if (tool == state.tool) Color.White else StudioColors.Muted)
                    }
                    Text(stringResource(if (tool == DrawingTool.Pen) R.string.bc_studio_pen else R.string.bc_eraser),
                        color = if (tool == state.tool) Color.White else StudioColors.Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            TextButton(onClick = onAddText, modifier = Modifier.weight(1f).heightIn(min = 64.dp), contentPadding = PaddingValues(8.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.height(symbolHeight), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.bc_studio_text_symbol), color = StudioColors.Muted, style = MaterialTheme.typography.titleLarge)
                    }
                    Text(stringResource(R.string.bc_studio_text), color = StudioColors.Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 32.dp).padding(bottom = 12.dp).selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
            DrawingColor.entries.forEach { color ->
                val (fill, label) = when (color) {
                    DrawingColor.Blue -> WattagamColors.DrawingBlue to R.string.bc_blue
                    DrawingColor.Black -> Color(0xFF20252D) to R.string.bc_black
                    DrawingColor.Red -> Color(0xFFEF7771) to R.string.bc_red
                    DrawingColor.Yellow -> Color(0xFFFFD76B) to R.string.bc_yellow
                    DrawingColor.Green -> Color(0xFF7BB99E) to R.string.bc_green
                }
                val description = stringResource(label)
                Box(Modifier.size(48.dp).clip(CircleShape)
                    .selectable(color == state.color, role = Role.RadioButton, onClick = { onColor(color) })
                    .semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
                    if (color == state.color) Box(Modifier.size(44.dp).border(2.dp, Color.White, CircleShape))
                    Box(Modifier.size(30.dp).background(fill, CircleShape).border(1.dp, Color.White.copy(alpha = .3f), CircleShape), contentAlignment = Alignment.Center) {
                        if (color == state.color) Icon(painterResource(R.drawable.bc_check), null, Modifier.size(18.dp),
                            tint = if (color == DrawingColor.Black || color == DrawingColor.Blue) Color.White else RecordingNavy)
                    }
                }
            }
        }
    }
}
