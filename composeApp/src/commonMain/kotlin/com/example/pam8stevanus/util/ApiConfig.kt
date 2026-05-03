package com.example.pam8stevanus.util

/**
 * Platform-specific API configuration.
 * Uses expect/actual pattern so each platform provides its own implementation.
 */
expect object ApiConfig {
    val geminiApiKey: String
}
