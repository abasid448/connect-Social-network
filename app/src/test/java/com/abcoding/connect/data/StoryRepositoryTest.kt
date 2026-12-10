package com.abcoding.connect.data

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class StoryRepositoryTest {

    private val db = testDatabase()
    private val stories = StoryRepository(db)

    @Test
    fun `the current user comes first, even with no story`() {
        val first = stories.stories().first()
        assertThat(first.userId).isEqualTo(ME)
        assertThat(first.items).isEmpty()
    }

    @Test
    fun `seeing every item clears the unseen ring`() {
        val baz = stories.stories().single { it.username == "abdul_baz" }
        assertThat(baz.hasUnseen).isTrue()

        baz.items.forEach { stories.markSeen(it.id) }

        assertThat(stories.stories().single { it.username == "abdul_baz" }.hasUnseen).isFalse()
    }

    @Test
    fun `adding a story gives the current user an item`() {
        stories.addStory("content://picked/2")

        val mine = stories.stories().first()
        assertThat(mine.userId).isEqualTo(ME)
        assertThat(mine.items.single().imageUrl).isEqualTo("content://picked/2")
    }
}
