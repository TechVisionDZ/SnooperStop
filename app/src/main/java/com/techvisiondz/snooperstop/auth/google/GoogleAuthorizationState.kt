package com.techvisiondz.snooperstop.auth.google

sealed interface GoogleAuthorizationState {
    data object NotConfigured : GoogleAuthorizationState
    data object NotConnected : GoogleAuthorizationState
    data object Pending : GoogleAuthorizationState
    data class Authorized(val scopes: List<String>) : GoogleAuthorizationState
    data class Error(val message: String) : GoogleAuthorizationState
}
