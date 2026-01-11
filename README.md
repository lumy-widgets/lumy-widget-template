# Lumy Widget Template

This is a template for creating custom widgets for the Lumy platform. Use this as a starting point to develop your own widgets that can be loaded dynamically via DEX or bundled as internal widgets.

## Prerequisites

Before building your widget, you need to configure the Android SDK location.

### Option 1: Create local.properties (Recommended)

**Quick Setup (Automatic):**
```bash
# Windows (PowerShell or CMD)
.\setup-android-sdk.bat

# Linux/Mac
chmod +x setup-android-sdk.sh
./setup-android-sdk.sh
```

**Manual Setup:**
1. Copy the example file:
   ```bash
   # Windows (PowerShell)
   Copy-Item local.properties.example local.properties
   
   # Linux/Mac
   cp local.properties.example local.properties
   ```

2. Edit `local.properties` and set your Android SDK path:
   ```properties
   # Windows
   sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
   
   # macOS
   sdk.dir=/Users/YourUsername/Library/Android/sdk
   
   # Linux
   sdk.dir=/home/YourUsername/Android/Sdk
   ```

### Option 2: Set ANDROID_HOME Environment Variable

Instead of creating `local.properties`, you can set the `ANDROID_HOME` environment variable:

```bash
# Windows (PowerShell)
$env:ANDROID_HOME = "C:\Users\YourUsername\AppData\Local\Android\Sdk"

# macOS/Linux
export ANDROID_HOME=/Users/YourUsername/Library/Android/sdk
```

**Finding your Android SDK location:**
- **Android Studio**: File → Settings → Appearance & Behavior → System Settings → Android SDK
- **Default locations:**
  - Windows: `%LOCALAPPDATA%\Android\Sdk` or `C:\Users\YourUsername\AppData\Local\Android\Sdk`
  - macOS: `~/Library/Android/sdk`
  - Linux: `~/Android/Sdk`

## Quick Start

### 1. Customize Your Widget

**Update the widget implementation:**
- Edit `app/src/main/kotlin/io/lumy/widgets/template/TemplateWidget.kt`
- Implement your custom UI and logic
- Define configuration schema if needed

**Update metadata:**
- Edit `widget-metadata.json` with your widget information
- Change `name`, `description`, `author`, `className`

**Update build configuration:**
- Edit `app/build.gradle.kts` - change `namespace` to your package
- Edit `build-widget.bat` and `build-widget.sh` - update `WIDGET_NAME`, `WIDGET_CLASS`

### 2. Test Standalone

Test your widget in a standalone app before uploading:

```bash
# Windows (PowerShell or CMD)
.\gradlew.bat :test-app:installDebug

# Or simply:
gradlew.bat :test-app:installDebug

# Linux/Mac
./gradlew :test-app:installDebug
```

**Note for PowerShell users:** Use `.\gradlew.bat` (with backslash and dot-slash prefix) or just `gradlew.bat` if the file is in your current directory.

This installs a test app on your device where you can see your widget in action.

**Customize test configuration** in `test-app/src/main/kotlin/com/lumy/widgettest/MainActivity.kt`

### 3. Build for Production

Build the APK for DEX loading:

```bash
# Windows
build-widget.bat

# Linux/Mac
chmod +x build-widget.sh
./build-widget.sh
```

This generates a production-ready APK:
- `{widget-name}-v{version}.apk`

### 4. Test DEX Loading

Test your widget with runtime DEX loading:

1. Start a local HTTP server:
```bash
python -m http.server 8000
```

2. In your Lumy playlist, use this configuration:
```json
{
  "type": "widget",
  "customProperties": {
    "widgetType": "custom-widget",
    "customWidgetId": "your-widget-test",
    "customWidgetName": "Your Widget",
    "customWidgetVersion": "1.0.0",
    "customWidgetClassName": "io.lumy.widgets.yourwidget.YourWidget",
    "customWidgetDownloadUrl": "http://YOUR_IP:8000/your-widget-v1.0.0.apk",
    "customWidgetConfig": "{\"key\":\"value\"}"
  }
}
```

3. Monitor logs:
```bash
adb logcat | grep -i CustomWidget
```

### 5. Upload to Lumy

Once tested, upload your widget to the Lumy platform:
1. Upload the APK file
2. Upload `widget-metadata.json`
3. Provide the main class name

## Widget Structure

```
widget-template/
├── app/                          # Widget library module
│   ├── build.gradle.kts         # Build configuration
│   └── src/main/
│       ├── kotlin/
│       │   ├── io/lumy/player/customwidgets/
│       │   │   └── CustomWidget.kt       # Standard interface
│       │   └── io/lumy/widgets/template/
│       │       └── TemplateWidget.kt     # Your implementation
│       └── AndroidManifest.xml
├── test-app/                     # Standalone test application
│   ├── build.gradle.kts
│   └── src/main/
│       ├── kotlin/
│       │   └── MainActivity.kt   # Test harness
│       └── AndroidManifest.xml
├── widget-metadata.json          # Widget information
├── build-widget.bat              # Windows build script
├── build-widget.sh               # Linux/Mac build script
└── README.md                     # This file
```

## CustomWidget Interface

Your widget must implement the `CustomWidget` interface:

```kotlin
interface CustomWidget {
    fun getName(): String                           // Required
    fun getVersion(): String                        // Required
    fun getDescription(): String? = null           // Optional
    fun getCategory(): String = "custom"           // Optional
    fun getConfigSchema(): String? = null          // Optional
    fun getRequiredPermissions(): List<String> = emptyList()  // Optional
    
    @Composable
    fun RenderWidget(config: Map<String, String>)  // Required
}
```

## Configuration Schema

Define a JSON schema for user-configurable options:

```kotlin
override fun getConfigSchema(): String = """
{
  "type": "object",
  "properties": {
    "title": {
      "type": "string",
      "title": "Widget Title",
      "default": "Default Value"
    },
    "color": {
      "type": "string",
      "title": "Color",
      "format": "color",
      "default": "#FF0000"
    },
    "count": {
      "type": "integer",
      "title": "Count",
      "minimum": 1,
      "default": 10
    }
  }
}
""".trimIndent()
```

## Permissions

If your widget needs special permissions:

```kotlin
override fun getRequiredPermissions(): List<String> = listOf(
    "android.permission.CAMERA",
    "android.permission.INTERNET"
)
```

Add them to your test app's `AndroidManifest.xml` for testing:

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.INTERNET" />
```

## Compose UI

Use Jetpack Compose to build your widget UI:

```kotlin
@Composable
override fun RenderWidget(config: Map<String, String>) {
    val title = config["title"] ?: "Default"
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, fontSize = 48.sp)
    }
}
```

## Best Practices

1. **Keep it simple**: Widgets should be lightweight and focused
2. **Handle errors**: Use try-catch for config parsing and external calls
3. **Test thoroughly**: Test standalone and via DEX loading
4. **Document config**: Clearly document all configuration options
5. **Version properly**: Follow semantic versioning (major.minor.patch)

## Dual-Mode Support

This widget works in two modes:

### 1. Standalone (DEX Loading)
- Built as APK using `build-widget.bat`
- Loaded at runtime by Lumy app
- Includes local `CustomWidget.kt`

### 2. Internal (Bundled)
- Included in android-app via `settings.gradle.kts`
- Compiled directly into the app
- Uses shared `widget-api` module

The build system automatically handles both modes.

## Troubleshooting

**Build fails:**
- Check that you've updated all TODOs in build files
- Ensure namespace in `app/build.gradle.kts` matches your package
- Run `gradlew clean` and try again

**Widget doesn't load:**
- Verify className in metadata matches your actual class
- Check logs: `adb logcat | grep CustomWidget`
- Ensure CustomWidget interface is implemented correctly

**Standalone test crashes:**
- Check MainActivity test configuration
- Verify all required dependencies are in test-app build.gradle.kts
- Look for exceptions in logcat

## Resources

- [Lumy Documentation](https://docs.lumy.tv)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Example Widgets](https://github.com/lumy/lumy-widgets)

## Support

- GitHub: https://github.com/lumy/widget-template
- Discord: https://discord.gg/lumy
- Email: support@lumy.tv

---

Happy widget development! 🎨

