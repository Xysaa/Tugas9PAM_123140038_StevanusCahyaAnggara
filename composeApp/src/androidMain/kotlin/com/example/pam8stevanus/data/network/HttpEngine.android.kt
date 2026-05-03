package com.example.pam8stevanus.data.network

import io.ktor.client.engine.*
import io.ktor.client.engine.android.*

actual fun getHttpEngine(): HttpClientEngineFactory<*> = Android
