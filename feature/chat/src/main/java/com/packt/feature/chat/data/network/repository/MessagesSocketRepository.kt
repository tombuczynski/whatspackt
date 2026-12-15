package com.packt.feature.chat.data.network.repository

import com.packt.feature.chat.data.network.datasource.MessagesSocketDataSource
import com.packt.feature.chat.data.network.model.WebSocketMessage
import com.packt.feature.chat.data.network.model.WebSocketMessage.Companion.IMAGE_CONTENT_TYPE
import com.packt.feature.chat.data.network.model.fromDomain
import com.packt.feature.chat.data.network.model.toDomain
import com.packt.feature.chat.domain.IMessagesRepository
import com.packt.feature.chat.domain.model.Message
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Created by Tom Buczynski on 09.11.2026.
 */
class MessagesSocketRepository @Inject constructor (
    private val source: MessagesSocketDataSource
) : IMessagesRepository {
    override suspend fun retrieveMessages(chatId: String): Flow<Message> {
       return source.connect(chatId).map { it.toDomain() }
    }

    override suspend fun sendMessage(msg: Message) {
        source.send(msg.fromDomain())
    }

    override suspend fun disconnect() {
        source.disconnect()
    }
}

