package com.example.pam8stevanus.data.network

import io.ktor.client.engine.*

expect fun getHttpEngine(): HttpClientEngineFactory<*>
