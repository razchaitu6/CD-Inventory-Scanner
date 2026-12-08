package com.chaitu.cdinventory

import org.junit.Assert.assertEquals
import org.junit.Test

class InventoryIdTest {
    @Test fun sequentialIdsAreZeroPadded() {
        assertEquals("CD001", "CD%03d".format(1))
        assertEquals("CD300", "CD%03d".format(300))
        assertEquals("CD1000", "CD%03d".format(1000))
    }
}
