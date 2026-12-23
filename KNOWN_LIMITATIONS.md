# JARVIS 2.0 Known Limitations

## 1. Environment Limitations

- **No Android SDK in Termux**: This project requires Android SDK, Gradle, and Android Studio for compilation and testing. The current environment (Termux on Android) lacks these tools.
- **No Device/Emulator**: No physical Android device or emulator available for testing. All UI components are designed for real devices.
- **No Emulator Setup**: Android Emulator requires specific system images and hardware acceleration not available in Termux.

## 2. Feature Limitations

### Voice Assistant
- **Wake-word Detection**: Requires Porcupine or similar on-device engine. Current implementation is placeholder.
- **Background Listening**: Requires foreground service with persistent notification. Android restricts background microphone access.
- **Voice Processing**: Speech-to-text and text-to-speech depend on system services not available in Termux.

### Camera & Image Understanding
- **Camera Access**: Requires physical camera hardware and user-initiated permission.
- **Image Processing**: Requires external vision model integration (e.g., TensorFlow Lite).
- **Video Analysis**: Requires video decoding and processing capabilities not available in this environment.

### Web Search & Research
- **Real Web Search**: Requires network access and backend integration with search API.
- **Current Limitation**: Only connects to FreeLLMAPI which routes to providers - no direct web search.

### Offline AI
- **Local Model Integration**: Requires downloading and installing local models (e.g., llama.cpp).
- **Current Limitation**: Only supports online AI via FreeLLMAPI backend.

### Android Integrations
- **Device Control**: Requires explicit user-initiated intents (e.g., open app, navigate).
- **Background Services**: Wake-word service requires persistent notification and microphone access.

## 3. Technical Limitations

### Build System
- **Gradle Build**: Requires Android Gradle Plugin, Kotlin, and Android SDK.
- **APK Generation**: Requires `apktool` or Android Studio to build and sign APK.

### Dependencies
- **AndroidX**: All Jetpack Compose and AndroidX libraries must be available via Gradle.
- **Native Libraries**: Some components may require native binaries (e.g., Porcupine for wake-word).

## 4. Required Setup for Full Build

To build and test the complete JARVIS 2.0 Android app:

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/your-username/JARVIS-Android.git
   cd JARVIS-Android
   ```

2. **Install Android SDK**:
   - Download Android Studio or command-line tools
   - Install API level 34 (Android 14)
   - Install required components: `platform-tools`, `build-tools`, `platforms`

3. **Install Dependencies**:
   ```bash
   ./gradlew clean build
   ```

4. **Build APK**:
   ```bash
   ./gradlew assembleDebug
   ```
   - Output APK: `app/build/outputs/apk/debug/app-debug.apk`

5. **Test on Device**:
   - Enable developer options on Android device
   - Connect via USB or use emulator
   - Install APK: `adb install app-debug.apk`

## 6. Cloud Build Alternative

GitHub Actions workflow at `.github/workflows/jarvis-android.yml` provides cloud build:
- Automatically builds debug APK on push to main
- Runs lint checks
- Uploads APK as artifact for download

## 7. Current Status

- ✅ Core architecture implemented (MVVM, Room, Compose)
- ✅ UI components: JarvisOrb, ChatBubble, theme
- ✅ API integration with FreeLLMAPI backend
- ✅ Secure storage and permissions framework
- ❌ No working APK yet (requires cloud build)
- ❌ No voice functionality (requires Android system services)
- ❌ No camera/video features (requires device hardware)
- ❌ Wake-word functionality not implemented (requires Porcupine)