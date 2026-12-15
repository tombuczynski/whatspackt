package com.packt.feature.chat.data.network.repository

import com.packt.feature.chat.data.network.datasource.RestChatRoomDataSource
import com.packt.feature.chat.data.network.model.toDomain
import com.packt.feature.chat.domain.IChatRoomRepository
import com.packt.feature.chat.domain.model.ChatRoom
import javax.inject.Inject

/**
 * Created by Tom Buczynski on 09.11.2026.
 */
class RestChatRoomRepository @Inject constructor (
    private val source: RestChatRoomDataSource
) : IChatRoomRepository {
    override suspend fun fetchInitialChatRoom(chatId: String): ChatRoom = source.fetchInitialChatRoom(chatId).toDomain()
}

