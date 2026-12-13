package com.wattagam.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.wattagam.app.ui.components.PlaceStamp
import com.wattagam.app.ui.theme.WattagamColors
import com.wattagam.app.ui.theme.WattagamTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PlaceStampTest {
    @get:Rule val compose = createComposeRule()

    @Test fun illustratedStampNamesStayBetweenDrawingAndInnerRim() {
        val name = mutableStateOf("도서관")
        val earned = mutableStateOf(true)
        val size = mutableStateOf(64.dp)
        compose.setContent {
            WattagamTheme {
                Column(Modifier.padding(top = 48.dp).background(WattagamColors.Paper)) {
                    for (withLabel in listOf(false, true)) {
                        Box(Modifier.testTag(if (withLabel) "labeled" else "plain")) {
                            PlaceStamp(name.value, earned.value, size = size.value, showName = withLabel)
                        }
                    }
                }
            }
        }

        for (place in listOf("310관", "도서관", "중앙도서관", "청룡연못", "정문")) {
            for (collected in listOf(true, false)) {
                compose.runOnIdle {
                    name.value = place
                    earned.value = collected
                    size.value = if (collected) 95.dp else 64.dp
                }
                compose.waitForIdle()
                val plain = compose.onNodeWithTag("plain").captureToImage().asAndroidBitmap()
                val labeled = compose.onNodeWithTag("labeled").captureToImage().asAndroidBitmap()
                val safeX = (plain.width * .25f).toInt()..(plain.width * .75f).toInt()
                val safeY = (plain.height * .625f).toInt()..(plain.height * .775f).toInt()
                var visible = false
                for (y in 0 until plain.height) {
                    for (x in 0 until plain.width) {
                        if (plain.getPixel(x, y) == labeled.getPixel(x, y)) continue
                        visible = true
                        assertTrue("$place label outside the artwork's clear area at ($x, $y)", x in safeX && y in safeY)
                    }
                }
                assertTrue("$place label is missing", visible)
            }
        }
    }
}
