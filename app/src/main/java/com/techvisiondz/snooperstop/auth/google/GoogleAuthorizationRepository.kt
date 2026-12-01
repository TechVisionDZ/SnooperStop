package com.techvisiondz.snooperstop.auth.google

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GoogleAuthorizationRepository(context: Context) {

    private val authorizationManager = GoogleAuthorizationManager(context)
    private val coordinator = GoogleAuthorizationCoordinator()

    private val _authState = MutableStateFlow<GoogleAuthorizationState>(GoogleAuthorizationState.NotConnected)
    val authState: StateFlow<GoogleAuthorizationState> = _authState.asStateFlow()

    fun setAuthorized(scopes: List<String>) {
        scopes.forEach { coordinator.addScope(it) }
        _authState.value = GoogleAuthorizationState.Authorized(coordinator.getGrantedScopes())
    }

    suspend fun disconnect(): Boolean {
        val success = authorizationManager.revokeAccess()
        coordinator.clear()
        _authState.value = GoogleAuthorizationState.NotConnected
        return success
    }

    fun setPending() {
        _authState.value = GoogleAuthorizationState.Pending
    }

    fun setError(message: String) {
        _authState.value = GoogleAuthorizationState.Error(message)
    }
}
