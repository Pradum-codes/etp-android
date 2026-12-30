package com.pradumcodes.practical.apps.u2.repository.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradumcodes.practical.apps.u2.repository.data.model.User
import com.pradumcodes.practical.apps.u2.repository.data.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserUiState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState())

    val uiState = _uiState.asStateFlow()

    fun loadUsers() {
        viewModelScope.launch {

            _uiState.value = UserUiState(
                isLoading = true
            )

            try {
                val users = repository.getUsers()

                _uiState.value = UserUiState(
                    users = users
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.value = UserUiState(
                    error = "Failed to load users"
                )
            }
        }
    }
}