package com.packt.feature.chat.domain.model

import com.packt.feature.chat.ui.model.MessageContent

/**
 * Created by Tom Buczynski on 06.06.2026.
 */
class ChatRoom(
    val id: String? = null,
    val senderName: String,
    val senderAvatar: String,
    val lastMessages: List<Message>,
)
