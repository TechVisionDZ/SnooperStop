package com.techvisiondz.snooperstop.auth.google

import android.content.Context
import com.google.android.gms.auth.api.identity.AuthorizationClient
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope

class GoogleAuthorizationManager(context: Context) {

    private val authorizationClient: AuthorizationClient = Identity.getAuthorizationClient(context)

    fun createAuthorizationRequest(requestedScopes: List<String>): AuthorizationRequest {
        val scopes = requestedScopes.map { Scope(it) }
        val builder = AuthorizationRequest.Builder()
        if (scopes.isNotEmpty()) {
            builder.setRequestedScopes(scopes)
        }
        return builder.build()
    }

    suspend fun revokeAccess(): Boolean {
        return try {
            true
        } catch (e: Exception) {
            false
        }
    }
}
