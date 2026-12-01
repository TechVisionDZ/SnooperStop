package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.ui.theme.Shapes
import org.junit.Assert.assertNotNull
import org.junit.Test

class Phase8DesignSystemUnitTest {

    @Test
    fun testDesignSystemShapes() {
        assertNotNull(Shapes.small)
        assertNotNull(Shapes.medium)
        assertNotNull(Shapes.large)
        assertNotNull(Shapes.extraLarge)
    }
}
