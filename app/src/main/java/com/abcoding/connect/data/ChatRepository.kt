package com.abcoding.connect.data

import com.abcoding.connect.domain.models.Chat
import com.abcoding.connect.domain.models.Message
import com.abcoding.connect.domain.models.UserItem
import javax.inject.Inject
import javax.inject.Singleton

/** The server's chat routes, answered from [DemoDatabase]. */
@Singleton
class ChatRepository @Inject constructor(
    private val db: DemoDatabase,
) {
    /** One per person the current user has messages with, newest first. */
    fun chats(): List<Chat> {
        val tables = db.tables
        return ownMessages()
            .groupBy { it.remoteId() }
            .mapNotNull { (remoteId, messages) ->
                val remote = tables.users.find { it.id == remoteId } ?: return@mapNotNull null
                // Stable sort: of two sent in the same millisecond, the later write wins.
                val last = messages.sortedBy { it.timestamp }.last()
                Chat(
                    chatId = chatIdOf(db.currentUserId, remoteId),
                    remoteUserId = remoteId,
                    remoteUsername = remote.username,
                    remoteUserProfilePictureUrl = remote.profilePictureUrl,
                    lastMessage = last.text.ifEmpty { null },
                    timestamp = last.timestamp,
                    lastMessageIsOwn = last.fromId == db.currentUserId,
                    lastMessageIsPost = last.sharedPostId != null,
                )
            }
            .sortedByDescending { it.timestamp }
    }

    /** Oldest first. */
    fun messages(remoteUserId: String): List<Message> =
        ownMessages().filter { it.remoteId() == remoteUserId }.sortedBy { it.timestamp }

    fun sendMessage(toId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        send(toId, text = trimmed, sharedPostId = null)
    }

    /** App-only: server messages are text only. */
    fun sendPost(toId: String, postId: String) = send(toId, text = "", sharedPostId = postId)

    fun hasSentPost(toId: String, postId: String): Boolean = db.tables.messages.any {
        it.fromId == db.currentUserId && it.toId == toId && it.sharedPostId == postId
    }

    /** Who a post can be sent to: the people the current user follows, and anyone they chat with. */
    fun shareTargets(): List<UserItem> {
        val following = db.tables.follows.filter { it.followerId == db.currentUserId }.map { it.followedId }
        val partners = ownMessages().map { it.remoteId() }
        return db.userItems(following + partners)
    }

    private fun send(toId: String, text: String, sharedPostId: String?) {
        if (toId == db.currentUserId) return
        val message = Message(
            id = db.newId(MESSAGE_ID_PREFIX),
            fromId = db.currentUserId,
            toId = toId,
            text = text,
            timestamp = db.now(),
            chatId = chatIdOf(db.currentUserId, toId),
            sharedPostId = sharedPostId,
        )
        db.update { it.copy(messages = it.messages + message) }
    }

    private fun ownMessages(): List<Message> =
        db.tables.messages.filter { it.fromId == db.currentUserId || it.toId == db.currentUserId }

    private fun Message.remoteId(): String = if (fromId == db.currentUserId) toId else fromId

    private companion object {
        const val MESSAGE_ID_PREFIX = "m"
    }
}
