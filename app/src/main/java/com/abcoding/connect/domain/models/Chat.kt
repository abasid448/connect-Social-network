package com.abcoding.connect.domain.models

/** One conversation in the inbox, as the server's `ChatDto`. */
data class Chat(
    val chatId: String,
    val remoteUserId: String,
    val remoteUsername: String,
    val remoteUserProfilePictureUrl: String,
    val lastMessage: String?,
    val timestamp: Long?,
    /** App-only: `ChatDto` doesn't say who sent the last message. */
    val lastMessageIsOwn: Boolean,
    /** App-only: server messages are text only, so a shared post has no text to preview. */
    val lastMessageIsPost: Boolean,
)
