package com.example.pam8stevanus.data.network

import io.ktor.client.engine.*
import io.ktor.client.engine.darwin.*

actual fun getHttpEngine(): HttpClientEngineFactory<*> = Darwin
