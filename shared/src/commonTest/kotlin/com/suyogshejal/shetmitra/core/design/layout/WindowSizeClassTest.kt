package com.suyogshejal.shetmitra.core.design.layout

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WindowSizeClassTest {
    @Test
    fun widthBreakpointsClassifyCompactMediumAndExpanded() {
        val compact = WindowSizeClass.calculate(width = 390.dp, height = 844.dp)
        assertEquals(WindowWidthSizeClass.COMPACT, compact.widthSizeClass)
        assertTrue(compact.isCompact)
        assertFalse(compact.isMedium)
        assertFalse(compact.isExpanded)

        val medium = WindowSizeClass.calculate(width = 600.dp, height = 960.dp)
        assertEquals(WindowWidthSizeClass.MEDIUM, medium.widthSizeClass)
        assertTrue(medium.isMedium)
        assertEquals(WindowHeightSizeClass.EXPANDED, medium.heightSizeClass)

        val expanded = WindowSizeClass.calculate(width = 840.dp, height = 720.dp)
        assertEquals(WindowWidthSizeClass.EXPANDED, expanded.widthSizeClass)
        assertTrue(expanded.isExpanded)
        assertEquals(WindowHeightSizeClass.MEDIUM, expanded.heightSizeClass)
    }
}
