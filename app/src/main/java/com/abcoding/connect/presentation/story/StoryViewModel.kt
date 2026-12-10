package com.abcoding.connect.presentation.story

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.StoryRepository
import com.abcoding.connect.domain.models.StoryItem
import com.abcoding.connect.domain.models.UserStories
import com.abcoding.connect.presentation.util.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class StoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val storyRepository: StoryRepository,
) : ViewModel() {

    /**
     * Everyone with a story, from the one tapped onward, taken once when the viewer
     * opens: marking items seen mustn't reshuffle what is being watched.
     */
    val queue: List<UserStories> = run {
        val startUserId: String? = savedStateHandle[Screen.ARG_USER_ID]
        val withItems = storyRepository.stories().filter { it.items.isNotEmpty() }
        val start = withItems.indexOfFirst { it.userId == startUserId }.coerceAtLeast(0)
        withItems.drop(start)
    }

    var userIndex by mutableIntStateOf(0)
        private set
    var itemIndex by mutableIntStateOf(queue.firstOrNull()?.firstUnseenIndex() ?: 0)
        private set

    val currentUser: UserStories? get() = queue.getOrNull(userIndex)
    val currentItem: StoryItem? get() = currentUser?.items?.getOrNull(itemIndex)

    fun markCurrentSeen() {
        currentItem?.let { storyRepository.markSeen(it.id) }
    }

    /** False once there is nothing after the current item: the viewer should close. */
    fun next(): Boolean {
        val user = currentUser ?: return false
        when {
            itemIndex < user.items.lastIndex -> itemIndex++
            userIndex < queue.lastIndex -> {
                userIndex++
                itemIndex = queue[userIndex].firstUnseenIndex()
            }
            else -> return false
        }
        return true
    }

    /** Back one item, into the previous person's last; at the very start, the item restarts. */
    fun previous() {
        when {
            itemIndex > 0 -> itemIndex--
            userIndex > 0 -> {
                userIndex--
                itemIndex = queue[userIndex].items.lastIndex
            }
        }
    }

    /** Where someone's story picks up: their first unseen item, or the start if all are seen. */
    private fun UserStories.firstUnseenIndex(): Int =
        items.indexOfFirst { !it.isSeen }.coerceAtLeast(0)
}
