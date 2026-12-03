package org.lazy.wanandroid.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.lazy.wanandroid.core.data.repository.SessionRepository

class ProfileViewModel(
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    val sessionState = sessionRepository.state

    fun refreshProfile() {
        viewModelScope.launch {
            sessionRepository.refreshUserInfo()
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionRepository.logout()
        }
    }
}
