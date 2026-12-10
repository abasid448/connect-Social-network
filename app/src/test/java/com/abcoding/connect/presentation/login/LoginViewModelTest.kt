package com.abcoding.connect.presentation.login

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LoginViewModelTest {

    private val viewModel = LoginViewModel()

    @Test
    fun `empty fields don't log in and both are flagged`() {
        assertThat(viewModel.login()).isFalse()
        assertThat(viewModel.isUsernameMissing.value).isTrue()
        assertThat(viewModel.isPasswordMissing.value).isTrue()
    }

    @Test
    fun `a username of only spaces counts as missing`() {
        viewModel.setUsernameText("   ")
        viewModel.setPasswordText("Secret1")
        assertThat(viewModel.login()).isFalse()
        assertThat(viewModel.isUsernameMissing.value).isTrue()
        assertThat(viewModel.isPasswordMissing.value).isFalse()
    }

    @Test
    fun `both fields filled logs in and clears the earlier flags`() {
        viewModel.login()
        viewModel.setUsernameText("abdul")
        viewModel.setPasswordText("Secret1")
        assertThat(viewModel.login()).isTrue()
        assertThat(viewModel.isUsernameMissing.value).isFalse()
        assertThat(viewModel.isPasswordMissing.value).isFalse()
    }
}
