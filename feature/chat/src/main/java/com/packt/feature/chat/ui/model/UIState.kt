package com.packt.feature.chat.ui.model

import com.packt.feature.chat.domain.model.ChatRoom

/**
 * Created by Tom Buczynski on 10.11.2026.
 */
data class UIState(
    val chatRoom: ChatRoom = ChatRoom(
        senderName = "",
        senderAvatar = "",
        lastMessages = listOf()
    ),
    val isLoaded: Boolean = false,
    val comErrorCnt: Int = 0
)