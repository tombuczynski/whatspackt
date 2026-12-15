package com.packt.feature.chat.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.packt.feature.chat.domain.usecases.DisconnectMessages
import com.packt.feature.chat.domain.usecases.GetInitialChatRoom
import com.packt.feature.chat.domain.usecases.RetrieveMessages
import com.packt.feature.chat.domain.usecases.SendMessage
import com.packt.feature.chat.ui.model.Message
import com.packt.feature.chat.ui.model.MessageContent
import com.packt.feature.chat.ui.model.UIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import com.packt.feature.chat.domain.model.Message as DomainMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor (
    private val getInitialChatRoom: GetInitialChatRoom,
    private val retrieveMessages: RetrieveMessages,
    private val sendMessage: SendMessage,
    private val disconnectMessages: DisconnectMessages
) : ViewModel() {

    private val _messages: MutableStateFlow<List<Message>> = MutableStateFlow(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _uiState: MutableStateFlow<UIState> = MutableStateFlow(UIState())
    val uiState: StateFlow<UIState> = _uiState

    private var updateMessagesJob: Job? = null

    fun loadChatRoom(chatId: String) {
        updateMessagesJob = viewModelScope.launch(Dispatchers.IO) {
            val room = getInitialChatRoom(chatId)

            _messages.value = room.lastMessages.map { it.toUI() }
            _uiState.value = UIState(room, true)

            retrieveMessages(chatId)
                .map { it.toUI() }
                .collect { msg ->
                    _messages.update { it + msg }
                }
        }
    }

    fun sendTextMessage(text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            sendMessage(
                DomainMessage(
                    senderName = _uiState.value.chatRoom.senderName,
                    senderAvatar = _uiState.value.chatRoom.senderAvatar,
                    isMine = true,
                    contentType = DomainMessage.ContentType.TEXT,
                    content = text,
                    contentDescription = ""
                )
            )
        }
    }

    override fun onCleared() {
        updateMessagesJob?.cancel()

        CoroutineScope(Dispatchers.IO).launch {
            disconnectMessages()
        }
    }
}

private fun DomainMessage.toUI() =
    Message(
        id = id ?: "",
        senderName = senderName,
        senderAvatar = senderAvatar,
        timestamp = timestamp ?: "",
        isMine = isMine,
        content = toMessageContentUI()
    )

private fun DomainMessage.toMessageContentUI() =
    when(contentType) {
        DomainMessage.ContentType.TEXT -> MessageContent.TextMessage(content)
        DomainMessage.ContentType.IMAGE -> MessageContent.ImageMessage(content, contentDescription)
    }


