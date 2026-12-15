package com.packt.feature.chat.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Created by Tom Buczynski on 26.10.2026.
 */
object WebSocketClient {
    val client = HttpClient(OkHttp) {
        val jsonWithOptions = Json {
            explicitNulls = false
        }

        install(WebSockets) {
            contentConverter = KotlinxWebsocketSerializationConverter(jsonWithOptions)
        }
    }
}

object RestClient {
    val client = HttpClient(OkHttp) {
        val jsonWithOptions = Json {
            explicitNulls = false
        }

        install(ContentNegotiation) {
            json(jsonWithOptions)
        }
    }
}