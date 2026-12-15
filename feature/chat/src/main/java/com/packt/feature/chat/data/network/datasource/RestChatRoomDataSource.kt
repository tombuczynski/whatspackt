package com.packt.feature.chat.data.network.datasource

import com.packt.feature.chat.data.network.model.RestChatRoom
import com.packt.feature.chat.di.RestChatRoomQ
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject

/**
 * Created by Tom Buczynski on 18.11.2026.
 */
private const val TAG = "RestChatRoomDataSource"

class RestChatRoomDataSource @Inject constructor (
    @RestChatRoomQ private val httpClient: HttpClient,
    @RestChatRoomQ private val restUrl: String
) {
    suspend fun fetchInitialChatRoom(chatId: String): RestChatRoom {
        return httpClient
            .get(restUrl.format(chatId))
            .body()
    }
}