package com.techvisiondz.snooperstop.auth.google

class GoogleAuthorizationCoordinator {

    private val grantedScopes = mutableSetOf<String>()

    fun addScope(scope: String) {
        grantedScopes.add(scope)
    }

    fun getGrantedScopes(): List<String> = grantedScopes.toList()

    fun hasScope(scope: String): Boolean = grantedScopes.contains(scope)

    fun clear() {
        grantedScopes.clear()
    }
}
