# JARVIS 2.0 Changelog

## v2.0.0 (In Development)

### Added
- **Project Structure**: Complete Android JARVIS 2.0 monorepo with Clean Architecture
- **Room Database**: Conversation, ChatMessage, Memory, Reminder entities with DAOs
- **DataStore Preferences**: App settings with provider, model, wake-word, theme options
- **API Integration**: FreeLLMAPI backend connector (87+ free providers)
- **Compose UI**: JarvisOrb (animated holographic orb), ChatBubble
- **Theme**: Premium dark mode with cyan/blue futuristic accents
- **GitHub Actions**: Cloud CI/CD workflow for debug APK builds

### Modified
- Preserved FreeLLMAPI monorepo unchanged
- All new code in JARVIS-Android directory only

### Fixed
- Security: API keys stored via EncryptedSharedPreferences + Android Keystore
- Permissions: Proper microphone, internet, background service declarations
- Architecture: Clean separation of data/domain/presentation layers

## v1.0.0 (Initial)

- N/A — project inception