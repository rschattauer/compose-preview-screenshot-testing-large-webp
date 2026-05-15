package dev.schattauer.composepreview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import dev.schattauer.composepreview.ui.theme.ComposePreviewScreenshotTestingLargeWebpTheme

@PreviewTest
@Preview(showBackground = true)
@Composable
fun GreetingPreviewScreenshotTest() {
    ComposePreviewScreenshotTestingLargeWebpTheme {
        Greeting("Android")
    }
}
