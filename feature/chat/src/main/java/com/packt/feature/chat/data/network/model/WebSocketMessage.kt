package com.packt.feature.chat.data.network.model

import com.packt.feature.chat.data.network.model.WebSocketMessage.Companion.IMAGE_CONTENT_TYPE
import com.packt.feature.chat.domain.model.Message
import kotlinx.serialization.Serializable

/**
 * Created by Tom Buczynski on 02.11.2026.
 */
@Serializable
data class WebSocketMessage(
    val id: String? = null,
    val senderName: String,
    val senderAvatar: String,
    val timestamp: String? = null,
    val isMine: Boolean,
    val contentType: String,
    val content: String,
    val contentDescription: String,
) {

    companion object {
        const val TEXT_CONTENT_TYPE = "TEXT"
        const val IMAGE_CONTENT_TYPE = "IMAGE"
    }
}

fun WebSocketMessage.toDomain() = Message(
    id = id,
    senderName = senderName,
    senderAvatar = senderAvatar,
    timestamp = timestamp,
    isMine = isMine,
    contentType = toMessageType(),
    content = content,
    contentDescription = contentDescription
)

fun Message.fromDomain(): WebSocketMessage = WebSocketMessage(
    id = id,
    senderName = senderName,
    senderAvatar = senderAvatar,
    timestamp = timestamp,
    isMine = isMine,
    contentType = fromMessageType(),
    content = content,
    contentDescription = contentDescription
)


private fun Message.fromMessageType(): String = when (contentType) {
    Message.ContentType.IMAGE -> IMAGE_CONTENT_TYPE
    else -> WebSocketMessage.TEXT_CONTENT_TYPE
}

private fun WebSocketMessage.toMessageType(): Message.ContentType = when (contentType) {
    IMAGE_CONTENT_TYPE -> Message.ContentType.IMAGE
    else -> Message.ContentType.TEXT
}
