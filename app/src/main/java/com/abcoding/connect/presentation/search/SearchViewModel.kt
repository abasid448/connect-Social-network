package com.abcoding.connect.presentation.search

import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.ProfileRepository
import com.abcoding.connect.domain.models.UserItem
import com.abcoding.connect.presentation.util.states.StandardTextFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val _searchState = mutableStateOf(StandardTextFieldState())
    val searchState: State<StandardTextFieldState> = _searchState

    /** Everyone whose name matches what's typed; everyone, before anything is. */
    val results: List<UserItem> by derivedStateOf {
        profileRepository.searchUsers(_searchState.value.text)
    }

    fun setSearchState(state: StandardTextFieldState) {
        _searchState.value = state
    }

    fun toggleFollow(user: UserItem) = profileRepository.setFollowing(user.userId, !user.isFollowing)
}
