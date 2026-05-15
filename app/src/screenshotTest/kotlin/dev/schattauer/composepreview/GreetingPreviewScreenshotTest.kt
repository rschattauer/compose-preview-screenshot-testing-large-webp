package dev.schattauer.composepreview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import dev.schattauer.composepreview.ui.theme.ComposePreviewScreenshotTestingLargeWebpTheme

@PreviewTest
@Preview(showBackground = true, device = Devices.PIXEL_6)
@Composable
fun GreetingPreviewScreenshotTest() {
    ComposePreviewScreenshotTestingLargeWebpTheme {
        Greeting(name = "Android", modifier = Modifier.fillMaxSize())
    }
}
