package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.help.helpArticles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingUnitTest {

    @Test
    fun testHelpCenterArticlesCount() {
        assertNotNull(helpArticles)
        assertEquals(10, helpArticles.size)
        assertTrue(helpArticles.any { it.title == "Getting Started" })
        assertTrue(helpArticles.any { it.title == "Evidence Vault" })
    }
}
