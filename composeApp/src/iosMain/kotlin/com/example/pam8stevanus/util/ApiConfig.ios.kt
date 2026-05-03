package com.example.pam8stevanus.util

import platform.Foundation.NSBundle

actual object ApiConfig {
    actual val geminiApiKey: String
        get() = NSBundle.mainBundle.objectForInfoDictionaryKey("GEMINI_API_KEY") as? String ?: ""
}
