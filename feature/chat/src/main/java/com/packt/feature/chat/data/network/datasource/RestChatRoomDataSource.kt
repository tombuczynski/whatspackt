package com.packt.feature.chat.data.network.datasource

import android.util.Log
import com.packt.feature.chat.data.network.model.RestChatRoom
import com.packt.feature.chat.di.RestChatRoomQ
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject

/**
 * Created by Tom Buczynski on 18.11.2026.
 */

class RestChatRoomDataSource @Inject constructor (
    @RestChatRoomQ private val httpClient: HttpClient,
    @RestChatRoomQ private val restUrl: String
) {
    companion object {
        private const val TAG = "RestChatRoomDataSource"
    }

    suspend fun fetchInitialChatRoom(chatId: String): RestChatRoom {
        return try {
            val chatRoom: RestChatRoom = httpClient
                .get(restUrl.format(chatId))
                .body()

            Log.i(TAG, "Chat Room succesfully retrieved by HTTP Rest for Chat Id = $chatId")

            chatRoom
        } catch (e: Exception) {
            Log.e(TAG, "HTTP Rest connection error: ${e.message}")

            RestChatRoom(
                senderName = e.message ?: "",
                senderAvatar = "",
                lastMessages = listOf()
            )
        }
    }
}