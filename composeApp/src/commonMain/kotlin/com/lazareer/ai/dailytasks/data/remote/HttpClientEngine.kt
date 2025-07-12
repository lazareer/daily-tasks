package com.lazareer.ai.dailytasks.data.remote

import io.ktor.client.engine.HttpClientEngine

// Oczekujemy, że każda platforma (android, desktop) dostarczy swoją implementację silnika HTTP.
expect fun httpClientEngine(): HttpClientEngine