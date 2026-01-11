package io.lumy.widgets.template

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.lumy.player.customwidgets.CustomWidget

/**
 * Template Widget - A starting point for creating custom Lumy widgets.
 * 
 * TODO: Rename this class and customize its behavior for your use case.
 * TODO: Update the namespace in app/build.gradle.kts
 * TODO: Update widget-metadata.json with your widget information
 */
class TemplateWidget : CustomWidget {
    
    override fun getName(): String = "Template Widget"
    
    override fun getVersion(): String = "1.0.0"
    
    override fun getDescription(): String = "A template widget for Lumy platform"
    
    override fun getCategory(): String = "custom"
    
    /**
     * Define configuration schema for your widget.
     * Users can configure these properties in the Lumy dashboard.
     */
    override fun getConfigSchema(): String = """
        {
          "type": "object",
          "properties": {
            "title": {
              "type": "string",
              "title": "Widget Title",
              "default": "Hello Lumy"
            },
            "backgroundColor": {
              "type": "string",
              "title": "Background Color",
              "format": "color",
              "default": "#000000"
            },
            "textColor": {
              "type": "string",
              "title": "Text Color",
              "format": "color",
              "default": "#FFFFFF"
            }
          }
        }
    """.trimIndent()
    
    /**
     * List any Android permissions your widget needs.
     * Leave empty if no special permissions are required.
     */
    override fun getRequiredPermissions(): List<String> = emptyList()
    
    /**
     * Render your widget UI using Jetpack Compose.
     * This function is called every time the widget needs to be displayed.
     * 
     * @param config User configuration from the dashboard
     */
    @Composable
    override fun RenderWidget(config: Map<String, String>) {
        // Extract configuration values with defaults
        val title = config["title"] ?: "Hello Lumy"
        val bgColor = parseColor(config["backgroundColor"] ?: "#000000")
        val textColor = parseColor(config["textColor"] ?: "#FFFFFF")
        
        // Your widget UI goes here
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                
                Text(
                    text = "Powered by Lumy",
                    fontSize = 24.sp,
                    color = textColor.copy(alpha = 0.7f)
                )
                
                Text(
                    text = "Edit TemplateWidget.kt to customize",
                    fontSize = 16.sp,
                    color = textColor.copy(alpha = 0.5f)
                )
            }
        }
    }
    
    /**
     * Helper function to parse color strings in #RRGGBB format.
     */
    private fun parseColor(colorString: String): Color {
        return try {
            val cleanColor = colorString.removePrefix("#")
            val r = cleanColor.substring(0, 2).toInt(16)
            val g = cleanColor.substring(2, 4).toInt(16)
            val b = cleanColor.substring(4, 6).toInt(16)
            Color(r, g, b)
        } catch (e: Exception) {
            Color.Black
        }
    }
}

