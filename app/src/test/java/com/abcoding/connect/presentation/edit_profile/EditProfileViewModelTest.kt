package com.abcoding.connect.presentation.edit_profile

import com.abcoding.connect.data.ME
import com.abcoding.connect.data.ProfileRepository
import com.abcoding.connect.data.testDatabase
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class EditProfileViewModelTest {

    private val profiles = ProfileRepository(testDatabase())
    private val viewModel = EditProfileViewModel(profiles)

    @Test
    fun `the form opens on the saved profile`() {
        val saved = profiles.profile(ME)!!
        assertThat(viewModel.username).isEqualTo(saved.username)
        assertThat(viewModel.bio).isEqualTo(saved.bio)
        assertThat(viewModel.selectedSkills).isEqualTo(saved.topSkills.map { it.name })
    }

    @Test
    fun `an empty or short username isn't saved`() {
        viewModel.onUsernameChange("  ")
        assertThat(viewModel.save()).isFalse()
        assertThat(viewModel.usernameError).isEqualTo(FieldError.Empty)

        viewModel.onUsernameChange("ab")
        assertThat(viewModel.save()).isFalse()
        assertThat(viewModel.usernameError).isEqualTo(FieldError.TooShort)

        assertThat(profiles.profile(ME)!!.username).isNotEqualTo("ab")
    }

    @Test
    fun `a link that isn't a web link isn't saved`() {
        viewModel.onGitHubChange("not a link")
        assertThat(viewModel.save()).isFalse()
        assertThat(viewModel.gitHubError).isEqualTo(FieldError.InvalidUrl)
        assertThat(profiles.profile(ME)!!.gitHubUrl).isNull()
    }

    @Test
    fun `a fourth skill can't be added, but one can be swapped`() {
        assertThat(viewModel.selectedSkills).hasSize(3)
        assertThat(viewModel.skillsFull).isTrue()

        viewModel.toggleSkill("Dart")
        assertThat(viewModel.selectedSkills).doesNotContain("Dart")

        val dropped = viewModel.selectedSkills.first()
        viewModel.toggleSkill(dropped)
        viewModel.toggleSkill("Dart")
        assertThat(viewModel.selectedSkills).contains("Dart")
        assertThat(viewModel.selectedSkills).doesNotContain(dropped)
    }

    @Test
    fun `a valid form saves, with its links made whole`() {
        viewModel.onUsernameChange("basid")
        viewModel.onGitHubChange("github.com/basid")
        viewModel.setProfilePicture("content://picked/3")

        assertThat(viewModel.save()).isTrue()

        val saved = profiles.profile(ME)!!
        assertThat(saved.username).isEqualTo("basid")
        assertThat(saved.gitHubUrl).isEqualTo("https://github.com/basid")
        assertThat(saved.profilePictureUrl).isEqualTo("content://picked/3")
    }
}
