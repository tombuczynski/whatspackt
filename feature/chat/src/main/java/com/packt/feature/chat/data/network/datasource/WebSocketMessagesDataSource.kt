package com.packt.feature.chat.data.network.datasource

import android.util.Log
import com.packt.feature.chat.data.network.model.WebSocketMessage
import com.packt.feature.chat.di.WebsocketMessagesQ
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.converter
import io.ktor.client.plugins.websocket.sendSerialized
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.url
import io.ktor.serialization.WebsocketConverterNotFoundException
import io.ktor.serialization.deserialize
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readReason
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.retryWhen
import java.io.IOException
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/**
 * Created by Tom Buczynski on 26.10.2026.
 */
private const val TAG = "MessagesSocketDataSource"

class MessagesSocketDataSource @Inject constructor(
    @WebsocketMessagesQ private val httpClient: HttpClient,
    @WebsocketMessagesQ private val websocketUrl: String
) {
    companion object {
        private const val TAG = "MessagesSocketDataSource"
        private const val MAX_RETRIES = 5
        private val RETRY_DELAY = 30.seconds
    }

    private var webSocketSession: DefaultClientWebSocketSession? = null

    private var sendMessageBuffer: WebSocketMessage? = null

    suspend fun connect(chatId: String): Flow<WebSocketMessage> =
        flow {
            httpClient.webSocketSession { url(websocketUrl.format(chatId)) }
                .apply {
                    webSocketSession = this
                    Log.i(TAG, "WebSocket connection established for Chat Id = $chatId")

                    sendMessageBuffer?.let { send(it); sendMessageBuffer = null }
                }
                .incoming
                .receiveAsFlow()
                .mapNotNull { frame -> handleFrame(frame) }
                .collect {
                    emit(it)
                }
        }.retryWhen { cause, attempt ->
            webSocketSession = null

            if (cause is IOException && attempt < MAX_RETRIES) {
                Log.w(TAG, "WebSocket connection error: ${cause.message}, trying retry: ${attempt + 1}")
                delay(RETRY_DELAY)
                true
            } else {
                Log.e(TAG, "WebSocket connection error: ${cause.message}")
                false
            }
        }.catch { cause ->
            emit(
                WebSocketMessage(
                    senderName = cause.message ?: "",
                    senderAvatar = "",
                    isMine = false,
                    contentType = "",
                    content = "",
                    contentDescription = ""
                )
            )
        }


    suspend fun send(msg: WebSocketMessage) {
        webSocketSession?.sendSerialized(msg) ?: run { sendMessageBuffer = msg }
    }

    suspend fun disconnect() {
        webSocketSession?.close(CloseReason(CloseReason.Codes.NORMAL, "Client has disconnected"))

        Log.i(TAG, "WebSocket connection closed")
    }

    private suspend fun handleFrame(frame: Frame): WebSocketMessage? {
        val converter = webSocketSession?.converter
            ?: throw WebsocketConverterNotFoundException("No converter was found for websocket")

        return when (frame) {
//            is Frame.Close -> {
//                Log.d(TAG, "handleFrame: Disconnected ${frame.readReason()?.message ?: ""}")
//                webSocketSession = null;
//                null
//            }
            is Frame.Text -> converter.deserialize(frame)
            else -> {
                Log.d(TAG, "handleFrame: ERROR")
                null
            }
        }
    }
}
