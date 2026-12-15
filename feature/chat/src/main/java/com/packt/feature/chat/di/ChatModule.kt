package com.packt.feature.chat.di

import com.packt.feature.chat.data.network.RestClient
import com.packt.feature.chat.data.network.WebSocketClient
import com.packt.feature.chat.data.network.repository.MessagesSocketRepository
import com.packt.feature.chat.data.network.repository.RestChatRoomRepository
import com.packt.feature.chat.domain.IChatRoomRepository
import com.packt.feature.chat.domain.IMessagesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

/**
 * Created by Tom Buczynski on 28.11.2026.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class WebsocketMessagesQ

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RestChatRoomQ

@Module
@InstallIn(SingletonComponent::class)
object ChatModule {
    const val REST_CHAT_ROOM_URL = "http://192.168.0.210:8080/chatroom/%s"
    const val WEBSOCKET_MESSAGES_URL = "ws://192.168.0.210:8080/messages/%s"

    @Provides
    @WebsocketMessagesQ
    fun provideWebSocketMessagesUrl() = WEBSOCKET_MESSAGES_URL

    @Provides
    @RestChatRoomQ
    fun provideRestChatRoomUrl() = REST_CHAT_ROOM_URL

    @Provides
    @WebsocketMessagesQ
    fun provideWebSocketMessagesHttpClient() = WebSocketClient.client

    @Provides
    @RestChatRoomQ
    fun provideRestChatRoomHttpClient() = RestClient.client

}

@Module
@InstallIn(SingletonComponent::class)
abstract class ChatRepoModule {

    @Binds
    @Singleton
    abstract fun provideMessagesSocketRepo(repo: MessagesSocketRepository): IMessagesRepository

    @Binds
    @Singleton
    abstract fun provideChatRoomRepo(repo: RestChatRoomRepository): IChatRoomRepository
}
