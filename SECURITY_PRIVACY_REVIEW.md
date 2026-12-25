# JARVIS 2.0 Security & Privacy Review

## 1. Data Storage Security

### Room Database
- **Local Encryption**: Room database stores chat history, memories, and reminders locally
- **No Secrets in DB**: No API keys, tokens, or user credentials stored in database
- **Structured Data**: All data follows defined entity schemas with proper migrations

### DataStore Preferences
- **Encrypted Storage**: App settings use Android EncryptedSharedPreferences with Android Keystore
- **Key Rotation**: Master key derived from device-secure keystore; rotation handled system
- **Default Settings**: All preferences have explicit default values; none left unspecified

### Secure API Key Storage
- **Android Keystore Integration**: API keys stored via JarvisApp.EncryptedSharedPreferences with MasterKey
- **Never Hardcoded**: Keys never embedded in source code or build config
- **Runtime Retrieval**: Keys loaded at runtime from secure storage only

## 2. Network Security

### HTTPS-Only Communication
- **FreeLLMAPI Backend**: All API calls route through `http://localhost:3001/v1` 
- **TLS Enforcement**: Production deployments must use HTTPS with valid certificates
- **No Mixed Content**: App rejects HTTP connections when HTTPS expected

### API Key Handling
- **Unified Key Model**: Single bearer token from FreeLLMAPI dashboard
- **Per-Request Authorization**: `Authorization: Bearer <key>` header added per request
- **Secure Transmission**: Keys never logged; redacted in error output

## 3. Permission Model

### Required Permissions
| Permission | Purpose | User Control |
|---|---|---|
| `RECORD_AUDIO` | Voice input, wake-word detection | Requested at runtime |
| `FOREGROUND_SERVICE_MICROPHONE` | Background wake-word listening | Persistent notification shown |
| `INTERNET` | FreeLLMAPI API calls | Always required |
| `ACCESS_NETWORK_STATE` | Network status detection | Always required |
| `CAMERA` | Image/video understanding | Optional; user-initiated only |
| `POST_NOTIFICATIONS` | Wake-word persistent notification | Requested on first use |
| `SCHEDULE_EXACT_ALARM` | Reminders | Optional; Android 14+ control |

### Permission Flow
1. App requests permission at point of use (e.g., microphone on wake-word start)
2. User grants/rejects via system dialog
3. App adapts behavior gracefully if permission denied
4. Persistent notification shown when microphone active in background

## 4. Background Service Handling

### WakeWordService
- **Foreground Service**: Uses `foregroundServiceType="microphone"` 
- **Transparent Notification**: Shown when microphone active; user can dismiss
- **Service Lifecycle**: Starts on boot if enabled; stops on app exit
- **Battery Optimization**: Whitelisted via `android:allowBackup="true"` and notification presence

### Boot Receiver
- Receives `BOOT_COMPLETED` to restart wake-word service if enabled
- Only triggers if user has explicitly enabled screen-off listening

## 5. Privacy Safeguards

### No Hidden Recording
- Microphone indicator visible in persistent notification
- No recording without user initiation (wake-word detection only)
- Audio not stored or transmitted unless assistant actively processing

### User-Controlled Features
- Wake-word can be disabled in settings
- Microphone can be toggled off at any time
- Camera access requires explicit user action
- Memory system is opt-in with clear controls

### Data Export/Deletion
- Users can export all stored data (conversations, memories, reminders)
- Complete data deletion available with confirmation dialog
- Cloud backup always optional and user-controlled

## 6. Security Checklist

- ✅ No hardcoded API keys in source
- ✅ Keys stored via Android Keystore/EncryptedSharedPreferences
- ✅ HTTPS for all external communications
- ✅ Runtime permission handling with graceful degradation
- ✅ Foreground service with transparent notification
- ✅ User can disable wake-word and microphone at any time
- ✅ Data export and deletion controls provided
- ✅ No background recording without indicator
- ✅ Camera requires explicit user gesture
- ✅ Room database has no sensitive data by design
- ✅ GitHub Actions workflow uses OIDC (no long-lived secrets)

## 7. Known Limitations & Mitigations

| Limitation | Mitigation |
|---|---|
| Termux environment lacks Android SDK | Cloud GitHub Actions build available |
| Wake-word accuracy varies by device | User can adjust sensitivity; fallback to push-to-talk |
| Camera not available on all devices | Optional feature; disabled if no camera hardware |
| Voice features depend on system TTS/STT | Fallback to text-only mode |
| Background listening limited by Android restrictions | User education on permission management |
| FreeLLMAPI backend required for AI | Offline mode with local models (future) |

## 8. Compliance

- GDPR: User data export and deletion controls provided
- Android Privacy: Minimal permissions, user consent at each step
- Data Retention: Local storage only; cloud backup optional and encrypted
- Security: Regular dependency updates via GitHub Actions