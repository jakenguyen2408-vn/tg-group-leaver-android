package com.jakenguyen2408vn.telegramgroupleaver.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jakenguyen2408vn.telegramgroupleaver.data.SecureStorage
import com.jakenguyen2408vn.telegramgroupleaver.data.TdlibClient
import com.jakenguyen2408vn.telegramgroupleaver.data.TelegramRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi

sealed class AuthScreen {
    object ApiSetup : AuthScreen()
    object PhoneInput : AuthScreen()
    object CodeInput : AuthScreen()
    object PasswordInput : AuthScreen()
    object Authorized : AuthScreen()
}

data class AuthUiState(
    val screen: AuthScreen = AuthScreen.ApiSetup,
    val isLoading: Boolean = false,
    val error: String? = null,
    val phone: String = "",
    val userDisplayName: String = "",
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val secureStorage = SecureStorage(app)
    val tdlib = TdlibClient(app)
    private val repo = TelegramRepository(tdlib)

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    init {
        if (secureStorage.hasCredentials()) {
            val apiId = secureStorage.apiId!!.toIntOrNull() ?: 0
            val apiHash = secureStorage.apiHash!!
            tdlib.init(apiId, apiHash)
            listenAuthState()
        }
        // else stays on ApiSetup
    }

    fun saveApiCredentials(apiId: String, apiHash: String) {
        if (apiId.isBlank() || apiHash.isBlank()) {
            _state.value = _state.value.copy(error = "API ID and API Hash are required")
            return
        }
        val id = apiId.toIntOrNull()
        if (id == null || id <= 0) {
            _state.value = _state.value.copy(error = "API ID must be a valid number")
            return
        }
        secureStorage.apiId = apiId
        secureStorage.apiHash = apiHash
        tdlib.init(id, apiHash)
        listenAuthState()
    }

    private fun listenAuthState() {
        viewModelScope.launch {
            for (state in tdlib.authStateChannel) {
                when (state) {
                    is TdApi.AuthorizationStateWaitPhoneNumber ->
                        _state.value = _state.value.copy(screen = AuthScreen.PhoneInput, isLoading = false, error = null)
                    is TdApi.AuthorizationStateWaitCode ->
                        _state.value = _state.value.copy(screen = AuthScreen.CodeInput, isLoading = false, error = null)
                    is TdApi.AuthorizationStateWaitPassword ->
                        _state.value = _state.value.copy(screen = AuthScreen.PasswordInput, isLoading = false, error = null)
                    is TdApi.AuthorizationStateReady -> {
                        viewModelScope.launch {
                            val me = repo.getMe().getOrNull()
                            val name = listOfNotNull(me?.firstName, me?.lastName).joinToString(" ")
                            _state.value = _state.value.copy(
                                screen = AuthScreen.Authorized,
                                isLoading = false,
                                error = null,
                                userDisplayName = name
                            )
                        }
                    }
                    is TdApi.AuthorizationStateLoggingOut, is TdApi.AuthorizationStateClosed ->
                        _state.value = AuthUiState(screen = AuthScreen.PhoneInput)
                    else -> Unit
                }
            }
        }
    }

    fun sendPhone(phone: String) {
        _state.value = _state.value.copy(isLoading = true, error = null, phone = phone)
        viewModelScope.launch {
            repo.sendPhoneNumber(phone)
                .onFailure { _state.value = _state.value.copy(isLoading = false, error = it.message) }
        }
    }

    fun checkCode(code: String) {
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            repo.checkCode(code)
                .onFailure { _state.value = _state.value.copy(isLoading = false, error = it.message) }
        }
    }

    fun checkPassword(password: String) {
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            repo.checkPassword(password)
                .onFailure { _state.value = _state.value.copy(isLoading = false, error = it.message) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            secureStorage.clearAll()
            _state.value = AuthUiState(screen = AuthScreen.ApiSetup)
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
