# PAM9 - Integrasi AI API: GeminiBot Chat 🤖

Tugas Praktikum Pertemuan 9 — Pengembangan Aplikasi Mobile  
Institut Teknologi Sumatera (ITERA) | Teknik Informatika

---

## ✨ Fitur yang Diimplementasikan

- **Smart Chatbot** dengan Google Gemini 2.0 Flash (GRATIS)
- **Multi-turn Conversation** — AI mengingat konteks percakapan sebelumnya
- **System Prompt** terancang — AI menjawab dalam Bahasa Indonesia secara default
- **Proper Error Handling** — Rate limit, network error, invalid API key
- **Responsive UI** — Loading state (typing indicator), Snackbar error, input disabled saat loading
- **Clear Conversation** — Tombol hapus percakapan di toolbar
- **Suggestion Chips** — Pertanyaan contoh untuk memulai percakapan

---

## 🏗️ Struktur Project

```
composeApp/src/
├── commonMain/kotlin/com/example/pam8stevanus/
│   ├── App.kt                          ← Entry point, manual DI
│   ├── data/
│   │   ├── model/
│   │   │   └── GeminiModels.kt         ← Request/Response DTOs + UI models
│   │   ├── network/
│   │   │   ├── GeminiService.kt        ← HTTP calls ke Gemini API
│   │   │   ├── HttpClientFactory.kt    ← Membuat Ktor HttpClient
│   │   │   └── HttpEngine.kt           ← expect: platform engine
│   │   └── repository/
│   │       └── AIRepository.kt         ← Abstraksi AI features
│   ├── ui/
│   │   ├── chat/
│   │   │   ├── ChatScreen.kt           ← Main UI composable
│   │   │   └── ChatViewModel.kt        ← State management
│   │   └── components/
│   │       ├── ChatBubble.kt           ← Reusable chat bubble
│   │       └── TypingIndicator.kt      ← Animated dots loading
│   └── util/
│       └── ApiConfig.kt                ← expect: API key access
│
├── androidMain/kotlin/com/example/pam8stevanus/
│   ├── MainActivity.kt
│   ├── data/network/HttpEngine.android.kt    ← actual: Android engine
│   ├── ui/chat/CurrentTime.android.kt        ← actual: currentTimeMillis
│   └── util/ApiConfig.android.kt             ← actual: BuildConfig
│
└── iosMain/kotlin/com/example/pam8stevanus/
    ├── MainViewController.kt
    ├── data/network/HttpEngine.ios.kt         ← actual: Darwin engine
    ├── ui/chat/CurrentTime.ios.kt             ← actual: NSDate
    └── util/ApiConfig.ios.kt                  ← actual: NSBundle
```

---

## 🚀 Setup Step-by-Step

### Step 1 — Clone / Buka Project

Buka project `pam9-ai-chat` di Android Studio (Hedgehog atau lebih baru).

### Step 2 — Dapatkan Gemini API Key (GRATIS)

1. Buka [https://aistudio.google.com](https://aistudio.google.com)
2. Sign in dengan akun Google
3. Klik **"Get API key"** → **"Create API key"**
4. Copy API key yang dihasilkan

### Step 3 — Tambahkan API Key ke `local.properties`

Buka file `local.properties` di root project (jangan commit file ini ke Git!):

```properties
GEMINI_API_KEY=AIzaSy_YOUR_ACTUAL_KEY_HERE
sdk.dir=/path/to/your/android/sdk
```

> ⚠️ **SECURITY WARNING**: Jangan pernah commit `local.properties` ke repository! File ini sudah ada di `.gitignore`.

### Step 4 — Sync Gradle

Di Android Studio, klik **"Sync Now"** di notification bar, atau jalankan:

```bash
./gradlew build
```

### Step 5 — Jalankan Aplikasi

Di Android Studio, pilih device/emulator Android lalu tekan **Run** (▶️).

Atau via terminal:
```bash
./gradlew :composeApp:installDebug
```

---

## 📦 Dependencies yang Ditambahkan

### `gradle/libs.versions.toml`

```toml
[versions]
ktor = "3.1.3"
kotlinx-serialization = "1.8.1"
kotlinx-coroutines = "1.10.2"

[libraries]
ktor-client-core = { module = "io.ktor:ktor-client-core", version.ref = "ktor" }
ktor-client-android = { module = "io.ktor:ktor-client-android", version.ref = "ktor" }
ktor-client-darwin = { module = "io.ktor:ktor-client-darwin", version.ref = "ktor" }
ktor-client-content-negotiation = { module = "io.ktor:ktor-client-content-negotiation", version.ref = "ktor" }
ktor-client-logging = { module = "io.ktor:ktor-client-logging", version.ref = "ktor" }
ktor-serialization-kotlinx-json = { module = "io.ktor:ktor-serialization-kotlinx-json", version.ref = "ktor" }
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "kotlinx-serialization" }
kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version.ref = "kotlinx-coroutines" }
kotlinx-coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "kotlinx-coroutines" }

[plugins]
kotlinSerialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

### `composeApp/build.gradle.kts` — bagian yang ditambahkan

```kotlin
plugins {
    // ... plugin yang sudah ada ...
    alias(libs.plugins.kotlinSerialization)   // ← TAMBAH INI
}

sourceSets {
    androidMain.dependencies {
        // ... dependencies yang sudah ada ...
        implementation(libs.ktor.client.android)           // ← TAMBAH
        implementation(libs.kotlinx.coroutines.android)    // ← TAMBAH
    }
    commonMain.dependencies {
        // ... dependencies yang sudah ada ...
        implementation(libs.ktor.client.core)                    // ← TAMBAH
        implementation(libs.ktor.client.content.negotiation)     // ← TAMBAH
        implementation(libs.ktor.client.logging)                 // ← TAMBAH
        implementation(libs.ktor.serialization.kotlinx.json)     // ← TAMBAH
        implementation(libs.kotlinx.serialization.json)          // ← TAMBAH
        implementation(libs.kotlinx.coroutines.core)             // ← TAMBAH
    }
    iosMain.dependencies {
        implementation(libs.ktor.client.darwin)            // ← TAMBAH
    }
}

android {
    defaultConfig {
        // ... config yang sudah ada ...
        // ← TAMBAH blok buildConfigField berikut:
        val localPropsFile = rootProject.file("local.properties")
        val localProps = java.util.Properties()
        if (localPropsFile.exists()) localProps.load(localPropsFile.inputStream())
        buildConfigField("String", "GEMINI_API_KEY",
            "\"${localProps.getProperty("GEMINI_API_KEY", "")}\"")
    }
    buildFeatures {
        buildConfig = true    // ← TAMBAH INI
    }
}
```

### `AndroidManifest.xml` — permission yang ditambahkan

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

---

## 🔧 Arsitektur

```
UI (ChatScreen) 
    ↓ collectAsState
ChatViewModel 
    ↓ suspend fun chat()
AIRepository (interface) 
    ↓ impl
AIRepositoryImpl 
    ↓ HTTP POST
GeminiService 
    ↓ Ktor HttpClient
Google Gemini API
```

### Pola yang Digunakan

| Pola | Implementasi |
|------|-------------|
| MVVM | `ChatViewModel` + `ChatUiState` |
| Repository | `AIRepository` interface + `AIRepositoryImpl` |
| Expect/Actual | `ApiConfig`, `HttpEngine`, `currentTimeMillis` |
| Sealed Result | `Result<T>` + `onSuccess/onFailure` |
| Coroutines | `viewModelScope.launch` + `suspend fun` |

---

## 💡 Prompt Engineering

System prompt yang digunakan (di `GeminiService.kt`):

```
Kamu adalah asisten AI yang cerdas, ramah, dan helpful bernama GeminiBot.

Rules:
- Jawab dalam Bahasa Indonesia kecuali user menulis dalam bahasa lain
- Berikan jawaban yang akurat, jelas, dan informatif
- Jika tidak tahu, katakan dengan jujur
- Hindari jawaban yang terlalu panjang; fokus pada poin utama
- Gunakan emoji secara wajar untuk membuat percakapan lebih menarik
- Selalu bersikap sopan dan profesional
```

---

## 🛡️ Error Handling

| Error | Kode | Penanganan |
|-------|------|-----------|
| Invalid API Key | 401/403 | Snackbar dengan pesan jelas |
| Rate Limited | 429 | Snackbar "Tunggu sebentar" |
| Server Error | 5xx | Snackbar "Server bermasalah" |
| Network Error | IOException | Snackbar "Periksa koneksi" |
| Empty Response | — | Exception dengan pesan deskriptif |

---

## 🌟 Bonus yang Diimplementasikan

- ✅ **Multi-turn conversation** (+5%) — Conversation history dikirim ke API setiap request
- ✅ **Responsive UI** — Typing indicator animasi 3 titik saat AI memproses

---

## 📋 Rubrik Penilaian

| Kriteria | Bobot | Status |
|----------|-------|--------|
| AI Integration | 30% | ✅ Gemini API + proper service layer |
| Prompt Engineering | 25% | ✅ System prompt Bahasa Indonesia |
| Error Handling | 20% | ✅ Sealed errors + Snackbar |
| UI/UX | 15% | ✅ Loading states + responsive |
| Code Quality | 10% | ✅ Clean MVVM + Repository pattern |
| Multi-turn conversation | +5% | ✅ Conversation history |

---

## 📚 Referensi

- [Google Gemini API Docs](https://ai.google.dev/docs)
- [Ktor Client Docs](https://ktor.io/docs/client-create-multiplatform-application.html)
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Material3](https://m3.material.io/)
