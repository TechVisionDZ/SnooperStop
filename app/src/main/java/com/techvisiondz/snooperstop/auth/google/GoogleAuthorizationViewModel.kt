package com.techvisiondz.snooperstop.auth.google

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GoogleAuthorizationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GoogleAuthorizationRepository(application)

    val authState: StateFlow<GoogleAuthorizationState> = repository.authState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GoogleAuthorizationState.NotConnected
    )

    fun simulateAuthorizationSuccess() {
        repository.setAuthorized(emptyList())
    }

    fun disconnect() {
        viewModelScope.launch {
            repository.disconnect()
        }
    }
}
