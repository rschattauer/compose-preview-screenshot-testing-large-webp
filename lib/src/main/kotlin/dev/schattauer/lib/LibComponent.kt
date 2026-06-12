package dev.schattauer.lib

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LibComponent(message: String) {
    Text(text = message)
}

@Preview
@Composable
private fun LibComponentPreview() {
    LibComponent(message = "Hello from lib")
}
