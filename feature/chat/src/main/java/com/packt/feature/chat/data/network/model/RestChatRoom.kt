package com.packt.feature.chat.data.network.model

import com.packt.feature.chat.domain.model.ChatRoom
import kotlinx.serialization.Serializable

/**
 * Created by Tom Buczynski on 02.11.2026.
 */
@Serializable
data class RestChatRoom(
    val id: String? = null,
    val senderName: String,
    val senderAvatar: String,
    val lastMessages: List<WebSocketMessage>,
)

fun RestChatRoom.toDomain() = ChatRoom(
    id = id,
    senderName = senderName,
    senderAvatar = senderAvatar,
    lastMessages = lastMessages.map { it.toDomain() },
)

fun ChatRoom.fromDomain() = RestChatRoom(
    id = id,
    senderName = senderName,
    senderAvatar = senderAvatar,
    lastMessages = lastMessages.map { it.fromDomain() },
)
