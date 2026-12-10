package com.abcoding.connect.data

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ChatRepositoryTest {

    private val db = testDatabase()
    private val chats = ChatRepository(db)

    @Test
    fun `the first message to someone opens a chat at the top`() {
        val newcomer = db.idOf("kotlin")
        assertThat(chats.chats().map { it.remoteUserId }).doesNotContain(newcomer)

        chats.sendMessage(newcomer, " Hi! ")

        val top = chats.chats().first()
        assertThat(top.remoteUserId).isEqualTo(newcomer)
        assertThat(top.lastMessage).isEqualTo("Hi!")
        assertThat(top.lastMessageIsOwn).isTrue()
        assertThat(chats.messages(newcomer).single().text).isEqualTo("Hi!")
    }

    @Test
    fun `sending a post shows as a post in the inbox`() {
        val friend = db.idOf("abdul_baz")
        assertThat(chats.hasSentPost(friend, "p-ux-dark")).isFalse()

        chats.sendPost(friend, "p-ux-dark")

        val chat = chats.chats().first()
        assertThat(chat.remoteUserId).isEqualTo(friend)
        assertThat(chat.lastMessageIsPost).isTrue()
        assertThat(chats.hasSentPost(friend, "p-ux-dark")).isTrue()
    }

    @Test
    fun `a blank message is ignored`() {
        val before = db.tables.messages
        chats.sendMessage(db.idOf("abdul_baz"), "  ")
        assertThat(db.tables.messages).isEqualTo(before)
    }

    @Test
    fun `posts can go to anyone followed or chatted with`() {
        val targets = chats.shareTargets().map { it.username }
        assertThat(targets).containsAtLeast("abdul_baz", "connect.dev", "ux.vibes", "martha")
        assertThat(chats.shareTargets().map { it.userId }).doesNotContain(ME)
    }
}
