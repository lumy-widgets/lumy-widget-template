# Lumy Widget Template

This is a template for creating custom widgets for the Lumy platform. Use this as a starting point to develop your own widgets.

## Prerequisites

Before you begin, make sure you have:

1. **Cloned the repository**
   ```bash
   git clone https://github.com/lumy-signage/lumy-widget-template.git
   cd lumy-widget-template
   ```

2. **Android SDK configured** - You need to set up the Android SDK location before building your widget.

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

Now that you've cloned the repository and configured the Android SDK, you can start customizing your widget:

### 1. Customize Your Widget

#### Update the Widget Implementation

Open the file `app/src/main/kotlin/io/lumy/widgets/template/TemplateWidget.kt` in Android Studio or your preferred code editor.

**What to change:**

1. **Update the class name**:
   - Find the class declaration: `class TemplateWidget`
   - Change it to your widget name, e.g., `class MyClockWidget`
   - Make sure the filename matches: rename the file to `MyClockWidget.kt`

2. **Update widget information** in the following functions:
   - **`getName()`**: Change `"Template Widget"` to your widget's display name (e.g., `"My Clock Widget"`)
   - **`getVersion()`**: Set your initial version (e.g., `"1.0.0"`)
   - **`getDescription()`**: Write a brief description of what your widget does
   - **`getCategory()`**: Keep as `"custom"` for user-uploaded widgets

3. **Define configuration options** in `getConfigSchema()`:
   - This is where users configure your widget in the Lumy dashboard
   - Modify the JSON schema to add/remove configuration properties
   - Example: If you want users to set a timezone, add:
     ```json
     "timezone": {
       "type": "string",
       "title": "Time Zone",
       "default": "UTC"
     }
     ```
   - The `config` parameter in `RenderWidget()` will contain these values

4. **Add required permissions** in `getRequiredPermissions()`:
   - If your widget needs internet access, add: `listOf("android.permission.INTERNET")`
   - For camera: `listOf("android.permission.CAMERA")`
   - Leave as `emptyList()` if no special permissions are needed

5. **Implement your widget UI** in `RenderWidget()`:
   - This is the main part where you build your widget's visual appearance
   - Replace the example UI with your own Compose code
   - Access user configuration via the `config` parameter: `config["title"]`, `config["backgroundColor"]`, etc.
   - Use Jetpack Compose components like `Text`, `Image`, `Box`, `Column`, `Row`, etc.
   - Example: For a clock widget, you might display the current time instead of "Hello Lumy"

6. **Update helper functions**:
   - Add any helper functions your widget needs
   - The `parseColor()` function is just an example - add your own helpers as needed

#### Update Metadata

Edit the file `widget-metadata.json` in the root directory:

- **Note**: Lumy does **not** read `widget-metadata.json` from inside your APK. This file is mainly for **you/your repo** so you can track the widget info in one place and **copy/paste** values (like the JSON schema) into the Lumy upload form. The **runtime source of truth** for schema/permissions is your Kotlin implementation (`getConfigSchema()` / `getRequiredPermissions()`).

- **`name`**: Your widget's display name (e.g., `"My Clock Widget"`)
- **`description`**: A detailed description of what your widget does
- **`author`**: Your name or organization
- **`packageName`**: Must match the package in your Kotlin file (e.g., `"io.lumy.widgets.myclock"`)
- **`className`**: The fully qualified class name (e.g., `"io.lumy.widgets.myclock.MyClockWidget"`)
- **`version`**: Should match the version in your Kotlin code
- **`configSchema`**: Keep a copy of the JSON schema from `getConfigSchema()` here (so you can paste it during upload)

#### Update Build Configuration

1. **Edit `app/build.gradle.kts`**:
   - Find the `namespace` property
   - Change it to match your package name (e.g., `namespace = "io.lumy.widgets.myclock"`)
   - This must match the package declaration in your Kotlin file

2. **Edit build scripts**:
   - **Windows**: Edit `build-widget.bat`
     - Find `WIDGET_NAME` and change it to your widget name (e.g., `set WIDGET_NAME=my-clock-widget`)
     - Find `WIDGET_CLASS` and change it to your full class name (e.g., `set WIDGET_CLASS=io.lumy.widgets.myclock.MyClockWidget`)
   
   - **Linux/Mac**: Edit `build-widget.sh`
     - Find `WIDGET_NAME` and change it (e.g., `WIDGET_NAME="my-clock-widget"`)
     - Find `WIDGET_CLASS` and change it (e.g., `WIDGET_CLASS="io.lumy.widgets.myclock.MyClockWidget"`)

**Important:** Make sure all these values are consistent:
- Package name in Kotlin file
- Namespace in `build.gradle.kts`
- Package name in `widget-metadata.json`
- Class name in `widget-metadata.json` and build scripts

### 2. Test Standalone

Before testing, you need to have an Android device or emulator running. The build will fail with "No connected devices!" if nothing is available.

**Important:** If your widget requires special permissions (like INTERNET, CAMERA, etc.), you must add them to the test app's `AndroidManifest.xml` before running the test. See the [Permissions](#permissions) section below for detailed instructions on how to add permissions to `test-app/src/main/AndroidManifest.xml`.

**Important (common rename step):** If you renamed the widget package/class (for example from `io.lumy.widgets.template.TemplateWidget` to `io.lumy.widgets.myclock.MyClockWidget`), you must update the standalone test harness to instantiate your widget:

- **Update the import + instance** in `test-app/src/main/kotlin/com/lumy/widgettest/MainActivity.kt`
  - Change `import io.lumy.widgets.template.TemplateWidget` → your class (e.g. `import io.lumy.widgets.myclock.MyClockWidget`)
  - Change `val widget = TemplateWidget()` → `val widget = MyClockWidget()`
- **Update proguard keep rule (optional but recommended)** in `test-app/proguard-rules.pro`
  - Change `-keep class io.lumy.widgets.template.** { *; }` → `-keep class <your.package>.** { *; }`

#### Option A: Use a Physical Android Device

1. **Enable Developer Options on your Android device:**
   - Go to **Settings** → **About phone**
   - Tap **Build number** 7 times (you'll see a message saying "You are now a developer!")
   - Go back to **Settings** → **Developer options** (now visible)

2. **Enable USB Debugging:**
   - In **Developer options**, toggle **USB debugging** ON
   - When you connect your device, you may see a prompt asking "Allow USB debugging?" - tap **Allow**

3. **Connect your device:**
   - Connect your Android device to your computer via USB cable
   - On your device, if prompted, select **File Transfer** or **MTP** mode (not "Charge only")

4. **Verify connection:**
   ```bash
   # Check if device is detected
   adb devices
   ```
   - You should see your device listed (e.g., `ABC123XYZ    device`)
   - If you see "unauthorized", check your device screen and tap "Allow USB debugging"

#### Option B: Use Android Emulator

1. **Open Android Studio:**
   - Launch Android Studio
   - If you don't have it installed, download from: https://developer.android.com/studio

2. **Open AVD Manager:**
   - Click **Tools** → **Device Manager** (or click the device icon in the toolbar)
   - Or go to **Tools** → **AVD Manager**

3. **Create a Virtual Device:**
   - Click **Create Device**
   - Choose a device (e.g., **Pixel 5**)
   - Click **Next**
   - Select a system image (e.g., **API 33** or **API 34**) - click **Download** if needed
   - Click **Next** → **Finish**

4. **Start the Emulator:**
   - Click the **Play** button (▶️) next to your virtual device
   - Wait for the emulator to boot (this may take a minute or two)
   - You'll see an Android home screen when it's ready

5. **Verify emulator is running:**
   ```bash
   # Check if emulator is detected
   adb devices
   ```
   - You should see something like `emulator-5554    device`

#### Run the Test

Once you have a device or emulator connected and running:

```bash
# Windows (PowerShell or CMD)
.\gradlew.bat :test-app:installDebug

# Or simply:
gradlew.bat :test-app:installDebug

# Linux/Mac
./gradlew :test-app:installDebug
```

**Note for PowerShell users:** Use `.\gradlew.bat` (with backslash and dot-slash prefix) or just `gradlew.bat` if the file is in your current directory.

**What happens:**
- The build compiles your widget and test app
- The app is installed on your device/emulator
- The app is installed on your device/emulator (note: `installDebug` does **not** always auto-launch)
- You can see your widget in action and test all its features

**If it installs but doesn’t open automatically (common):** the app is still installed — it should appear in your device/emulator app list (app drawer). You can open it by tapping it, or launch it from your computer with ADB:

**Launch from Android Studio (recommended for dev loop):**
- Open the `widget-template` project in Android Studio
- In the top toolbar, select the **Run configuration** for the test app (usually `test-app`)
- Select your device/emulator
- Click **Run** (green ▶)
- Tip: if Android Studio asks which module to run, choose `test-app` (not the library module)

```bash
# Option A: Launch the Activity directly (recommended)
# Format: adb shell am start -n <applicationId>/<activityClass>
adb shell am start -n com.lumy.widgettest.template/com.lumy.widgettest.MainActivity

# Option B: Launch via launcher intent
adb shell monkey -p com.lumy.widgettest.template -c android.intent.category.LAUNCHER 1
```

**If you changed the test app id/class:** update the command using:
- `applicationId` from `test-app/build.gradle.kts`
- Activity class from `test-app/src/main/kotlin/com/lumy/widgettest/MainActivity.kt` (usually `com.lumy.widgettest.MainActivity`)

**You can change the test app details here (optional):**
- **App id (package installed on device)**: `test-app/build.gradle.kts` → `defaultConfig.applicationId`
- **App name shown on device**: `test-app/src/main/AndroidManifest.xml` → `android:label`
- **App icon**: `test-app/src/main/AndroidManifest.xml` → `android:icon` (or switch to a proper mipmap resource)

**Troubleshooting "No connected devices!" error:**
- **Physical device**: Make sure USB debugging is enabled and device is unlocked
- **Emulator**: Make sure the emulator window is open and fully booted (home screen visible)
- **Check connection**: Run `adb devices` - if nothing appears, your device isn't detected
- **Restart ADB**: Try `adb kill-server` then `adb start-server`, then `adb devices` again
- **USB drivers**: On Windows, you may need to install USB drivers for your device (usually from manufacturer's website)

**Customize test configuration** in `test-app/src/main/kotlin/com/lumy/widgettest/MainActivity.kt` to test different widget configurations.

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

### 4. Upload to Lumy

Once tested, upload your widget to the Lumy platform:

1. **Go to Lumy Dashboard**
   - Open your web browser
   - Navigate to `https://app.lumy.tv` (or your Lumy instance URL)
   - If you're not logged in, click **"Login"** and enter your credentials

2. **Navigate to Custom Widgets**
   - After logging in, look for the navigation menu (usually on the left sidebar)
   - Click on **"Custom Widgets"** (or use the direct URL: `https://app.lumy.tv/custom-widgets`)

3. **Open Upload Dialog**
   - On the Custom Widgets page, click the **"Upload Widget"** button (usually at the top-right)
   - This opens the upload dialog

4. **Fill in Widget Information**
   - **APK File** (Required): Click "Select APK File" and choose your built APK file (e.g., `your-widget-v1.0.0.apk`)
   - **Widget Name** (Required): Enter a display name for your widget (e.g., "My Custom Widget")
   - **Description** (Optional): Add a brief description of what your widget does
   - **Version** (Required): Enter the version number (e.g., "1.0.0")
   - **Package Name** (Required): Enter the Java package name (e.g., "io.lumy.widgets.myclock")
   - **Main Class Name** (Required): Enter the fully qualified class name (e.g., "io.lumy.widgets.myclock.MyClockWidget")
   - **Configuration Schema** (Optional): If your widget has configurable options, paste the JSON schema (same content as `getConfigSchema()` in your Kotlin code — many people keep a copy in `widget-metadata.json` for convenience)
   - **Required Permissions** (Optional): Select any Android permissions your widget needs (these should match `getRequiredPermissions()` in your Kotlin code)
   - **Thumbnail** (Optional): Upload a preview image for your widget

5. **Upload**
   - Review all the information
   - Click the **"Upload Widget"** button
   - Wait for the upload to complete (you'll see a success message)

6. **Verify Upload**
   - Your widget should now appear in the Custom Widgets list
   - You can use it when creating media items by selecting "Widget" type and choosing your custom widget

**Note:** Make sure you have the Pro version of Lumy installed on your devices, as custom widgets are only supported in the Pro APK.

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

**Important for Standalone Testing:** When testing your widget using the standalone test app (step 2 in Quick Start), you must also add these permissions to the test app's `AndroidManifest.xml`. Otherwise, your widget won't have the necessary permissions to function during testing.

**Add permissions to:** `test-app/src/main/AndroidManifest.xml`

Open the file and add the permissions inside the `<manifest>` tag (before the `<application>` tag):

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    
    <!-- Add your widget's required permissions here -->
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.INTERNET" />
    
    <application
        android:allowBackup="true"
        android:icon="@android:drawable/ic_menu_view"
        android:label="Lumy Widget Test"
        android:theme="@android:style/Theme.Black.NoTitleBar.Fullscreen">
        <!-- ... rest of manifest ... -->
    </application>

</manifest>
```

**Note:** When you upload your widget to Lumy, the permissions declared in `getRequiredPermissions()` will be automatically handled by the platform. You only need to add them to the test app's manifest for standalone testing purposes.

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

- [Lumy Website](https://www.lumy.tv)
- [API Documentation](https://api.lumy.tv/docs) - Swagger/OpenAPI documentation
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Example Widgets](https://github.com/lumy-signage)

## Support

- GitHub: https://github.com/lumy-signage/lumy-widget-template
- Email: support@lumy.tv

---

Happy widget development! 🎨

