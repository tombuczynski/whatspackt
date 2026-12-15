package com.packt.feature.chat.domain

import com.packt.feature.chat.domain.model.ChatRoom

/**
 * Created by Tom Buczynski on 20.11.2026.
 */
interface IChatRoomRepository {
    suspend fun fetchInitialChatRoom(chatId: String): ChatRoom
}