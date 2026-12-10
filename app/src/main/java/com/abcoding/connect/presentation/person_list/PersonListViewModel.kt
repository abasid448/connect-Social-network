package com.abcoding.connect.presentation.person_list

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.data.ProfileRepository
import com.abcoding.connect.domain.models.UserItem
import com.abcoding.connect.presentation.util.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PersonListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val profileRepository: ProfileRepository,
    private val postRepository: PostRepository,
) : ViewModel() {

    val kind: PersonListKind =
        PersonListKind.valueOf(checkNotNull(savedStateHandle[Screen.ARG_LIST_KIND]))
    private val subjectId: String = checkNotNull(savedStateHandle[Screen.ARG_SUBJECT_ID])

    val people: List<UserItem> by derivedStateOf {
        when (kind) {
            PersonListKind.Followers -> profileRepository.followers(subjectId)
            PersonListKind.Following -> profileRepository.following(subjectId)
            PersonListKind.Likes -> postRepository.likes(subjectId)
        }
    }

    val currentUserId: String get() = profileRepository.currentUserId

    fun toggleFollow(user: UserItem) = profileRepository.setFollowing(user.userId, !user.isFollowing)
}
