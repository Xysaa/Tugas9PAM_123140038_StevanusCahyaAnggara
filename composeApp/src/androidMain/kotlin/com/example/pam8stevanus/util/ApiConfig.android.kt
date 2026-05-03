package com.example.pam8stevanus.util

import com.example.pam8stevanus.BuildConfig

actual object ApiConfig {
    actual val geminiApiKey: String = BuildConfig.GEMINI_API_KEY
}
