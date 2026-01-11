package com.lumy.widgettest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import io.lumy.widgets.template.TemplateWidget

/**
 * Test activity for standalone widget testing.
 * This allows you to test your widget before uploading to Lumy.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Create an instance of your widget
        val widget = TemplateWidget()
        
        // Test configuration (simulates what users will configure in Lumy dashboard)
        val testConfig = mapOf(
            "title" to "Test Mode",
            "backgroundColor" to "#1a1a2e",
            "textColor" to "#00ff88"
        )
        
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Render your widget with test configuration
                    widget.RenderWidget(config = testConfig)
                }
            }
        }
    }
}

