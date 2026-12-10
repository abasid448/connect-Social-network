package com.abcoding.connect.presentation.login

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor() : ViewModel() {
    private val _usernameText = mutableStateOf("")
    val usernameText: State<String> = _usernameText

    private val _passwordText = mutableStateOf("")
    val passwordText: State<String> = _passwordText

    private val _showPassword = mutableStateOf(false)
    val showPassword: State<Boolean> = _showPassword

    /** Set by [login], as Register's errors are: they hold until the next attempt. */
    private val _isUsernameMissing = mutableStateOf(false)
    val isUsernameMissing: State<Boolean> = _isUsernameMissing

    private val _isPasswordMissing = mutableStateOf(false)
    val isPasswordMissing: State<Boolean> = _isPasswordMissing

    fun setUsernameText(username: String) {
        _usernameText.value = username
    }

    fun setPasswordText(passwordText: String) {
        _passwordText.value = passwordText
    }

    fun setShowPassword(showPassword: Boolean) {
        _showPassword.value = showPassword
    }

    /**
     * Whether the user may go on into the app. There's no server to check the password
     * against, so all Login can ask is that both fields are filled.
     */
    fun login(): Boolean {
        _isUsernameMissing.value = usernameText.value.isBlank()
        _isPasswordMissing.value = passwordText.value.isBlank()
        return !isUsernameMissing.value && !isPasswordMissing.value
    }
}
