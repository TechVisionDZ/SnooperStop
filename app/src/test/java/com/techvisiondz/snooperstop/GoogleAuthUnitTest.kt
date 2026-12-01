package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.auth.google.GoogleAuthorizationCoordinator
import com.techvisiondz.snooperstop.auth.google.GoogleOAuthConfig
import org.junit.Assert.*
import org.junit.Test

class GoogleAuthUnitTest {

    @Test
    fun testCoordinatorScopeManagement() {
        val coordinator = GoogleAuthorizationCoordinator()
        assertFalse(coordinator.hasScope(GoogleOAuthConfig.SCOPE_GMAIL_SEND))

        coordinator.addScope(GoogleOAuthConfig.SCOPE_GMAIL_SEND)
        assertTrue(coordinator.hasScope(GoogleOAuthConfig.SCOPE_GMAIL_SEND))
        assertFalse(coordinator.hasScope(GoogleOAuthConfig.SCOPE_DRIVE_FILE))

        assertEquals(1, coordinator.getGrantedScopes().size)

        coordinator.clear()
        assertFalse(coordinator.hasScope(GoogleOAuthConfig.SCOPE_GMAIL_SEND))
        assertEquals(0, coordinator.getGrantedScopes().size)
    }
}
