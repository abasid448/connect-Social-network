package com.abcoding.connect.domain.models

/** One chat message, as the server's `Message`. */
data class Message(
    val id: String,
    val fromId: String,
    val toId: String,
    val text: String,
    val timestamp: Long,
    val chatId: String?,
    /** App-only: server messages are text only; this one carries a post instead. */
    val sharedPostId: String? = null,
)
