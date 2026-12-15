package com.packt.feature.chat.domain.usecases

import com.packt.feature.chat.domain.IChatRoomRepository
import com.packt.feature.chat.domain.model.ChatRoom
import javax.inject.Inject

/**
 * Created by Tom Buczynski on 10.11.2026.
 */
class GetInitialChatRoom @Inject constructor (
    private val repo: IChatRoomRepository
) {
    suspend operator fun invoke(chatId: String): ChatRoom {
        return repo.fetchInitialChatRoom(chatId)
    }
}