package com.abcoding.connect.presentation.edit_profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.ProfileRepository
import com.abcoding.connect.data.ProfileUpdate
import com.abcoding.connect.domain.models.Skill
import com.abcoding.connect.domain.util.normalizeWebLink
import com.abcoding.connect.presentation.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Why a field can't be saved; the screen words it. */
enum class FieldError { Empty, TooShort, InvalidUrl }

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val saved = checkNotNull(profileRepository.profile(profileRepository.currentUserId))

    /** Every skill on offer; at most [Constants.MAX_TOP_SKILLS] of them can be picked. */
    val skills: List<Skill> = profileRepository.skills

    var username by mutableStateOf(saved.username)
        private set
    var bio by mutableStateOf(saved.bio)
        private set
    var gitHub by mutableStateOf(saved.gitHubUrl.orEmpty())
        private set
    var instagram by mutableStateOf(saved.instagramUrl.orEmpty())
        private set
    var linkedIn by mutableStateOf(saved.linkedInUrl.orEmpty())
        private set
    var selectedSkills by mutableStateOf(saved.topSkills.map { it.name })
        private set
    var profilePictureUrl by mutableStateOf(saved.profilePictureUrl)
        private set
    var bannerUrl by mutableStateOf(saved.bannerUrl)
        private set

    var usernameError by mutableStateOf<FieldError?>(null)
        private set
    var gitHubError by mutableStateOf<FieldError?>(null)
        private set
    var instagramError by mutableStateOf<FieldError?>(null)
        private set
    var linkedInError by mutableStateOf<FieldError?>(null)
        private set

    val skillsFull: Boolean get() = selectedSkills.size >= Constants.MAX_TOP_SKILLS

    fun onUsernameChange(value: String) {
        username = value
        usernameError = null
    }

    fun onBioChange(value: String) {
        bio = value
    }

    fun onGitHubChange(value: String) {
        gitHub = value
        gitHubError = null
    }

    fun onInstagramChange(value: String) {
        instagram = value
        instagramError = null
    }

    fun onLinkedInChange(value: String) {
        linkedIn = value
        linkedInError = null
    }

    /** Picks or drops a skill. Once the top skills are full, only dropping works. */
    fun toggleSkill(name: String) {
        selectedSkills = when {
            name in selectedSkills -> selectedSkills - name
            skillsFull -> selectedSkills
            else -> selectedSkills + name
        }
    }

    fun setProfilePicture(url: String) {
        profilePictureUrl = url
    }

    fun setBanner(url: String) {
        bannerUrl = url
    }

    /** Saves and returns true, or marks what's wrong and returns false. */
    fun save(): Boolean {
        val name = username.trim()
        usernameError = when {
            name.isEmpty() -> FieldError.Empty
            name.length < Constants.MIN_USERNAME_LENGTH -> FieldError.TooShort
            else -> null
        }
        val gitHubUrl = normalizeWebLink(gitHub)
        val instagramUrl = normalizeWebLink(instagram)
        val linkedInUrl = normalizeWebLink(linkedIn)
        gitHubError = linkError(gitHub, gitHubUrl)
        instagramError = linkError(instagram, instagramUrl)
        linkedInError = linkError(linkedIn, linkedInUrl)
        if (listOf(usernameError, gitHubError, instagramError, linkedInError).any { it != null }) {
            return false
        }
        profileRepository.updateProfile(
            ProfileUpdate(
                username = name,
                bio = bio,
                gitHubUrl = gitHubUrl,
                instagramUrl = instagramUrl,
                linkedInUrl = linkedInUrl,
                skills = selectedSkills,
                profilePictureUrl = profilePictureUrl,
                bannerUrl = bannerUrl,
            )
        )
        return true
    }

    /** A blank link is fine — it's simply not set. Anything else has to be a web link. */
    private fun linkError(typed: String, normalized: String?): FieldError? =
        if (typed.isNotBlank() && normalized == null) FieldError.InvalidUrl else null
}
