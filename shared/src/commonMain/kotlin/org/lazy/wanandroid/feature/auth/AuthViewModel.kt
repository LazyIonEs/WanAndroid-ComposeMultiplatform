package org.lazy.wanandroid.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.lazy.wanandroid.core.data.repository.SessionRepository
import org.lazy.wanandroid.feedErrorMessage

data class AuthUiState(
    val isRegisterMode: Boolean = false,
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val succeeded: Boolean = false,
)

class AuthViewModel(
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(AuthUiState())
    val uiState = mutableUiState.asStateFlow()

    fun setMode(registerMode: Boolean) {
        mutableUiState.value = mutableUiState.value.copy(
            isRegisterMode = registerMode,
            error = null,
        )
    }

    fun updateUsername(value: String) {
        mutableUiState.value = mutableUiState.value.copy(username = value, error = null)
    }

    fun updatePassword(value: String) {
        mutableUiState.value = mutableUiState.value.copy(password = value, error = null)
    }

    fun updateConfirmPassword(value: String) {
        mutableUiState.value = mutableUiState.value.copy(confirmPassword = value, error = null)
    }

    fun submit() {
        val state = mutableUiState.value
        if (state.loading) return
        val username = state.username.trim()
        if (username.isEmpty()) {
            mutableUiState.value = state.copy(error = "请输入用户名")
            return
        }
        if (state.password.length < 6) {
            mutableUiState.value = state.copy(error = "密码长度至少需要 6 位")
            return
        }
        if (state.isRegisterMode && state.password != state.confirmPassword) {
            mutableUiState.value = state.copy(error = "两次输入的密码不一致")
            return
        }
        mutableUiState.value = state.copy(loading = true, error = null)
        viewModelScope.launch {
            val result = if (state.isRegisterMode) {
                sessionRepository.register(username, state.password, state.confirmPassword)
            } else {
                sessionRepository.login(username, state.password)
            }
            result.fold(
                onSuccess = {
                    mutableUiState.value = mutableUiState.value.copy(
                        loading = false,
                        error = null,
                        succeeded = true,
                    )
                },
                onFailure = { error ->
                    mutableUiState.value = mutableUiState.value.copy(
                        loading = false,
                        error = error.feedErrorMessage(),
                    )
                },
            )
        }
    }
}
