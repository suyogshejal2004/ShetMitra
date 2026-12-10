package com.suyogshejal.shetmitra.core.design

import com.suyogshejal.shetmitra.core.design.theme.AppearanceMode
import com.suyogshejal.shetmitra.core.design.theme.InMemoryThemeStorage
import com.suyogshejal.shetmitra.core.design.theme.ThemeId
import com.suyogshejal.shetmitra.core.design.theme.ThemeManager
import com.suyogshejal.shetmitra.core.design.theme.ThemeRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ThemeSystemTest {
    @Test
    fun registryValidatesAllThemesWithoutErrors() {
        val errors = ThemeRegistry.validateAll()
        assertEquals(emptyList(), errors)
        assertEquals(2, ThemeRegistry.allThemes.size)
        ThemeRegistry.allThemes.forEach { registered ->
            assertTrue(registered.supportsLight)
            assertTrue(registered.supportsDark)
        }
    }

    @Test
    fun themeAndAppearancePersistAcrossRestart() {
        val storage = InMemoryThemeStorage()
        val manager = ThemeManager(storage)

        assertEquals(ThemeId.HARVEST, manager.config.value.themeId)
        assertEquals(AppearanceMode.SYSTEM, manager.config.value.appearanceMode)

        manager.selectTheme(ThemeId.FARM_GREEN)
        manager.selectAppearanceMode(AppearanceMode.DARK)

        assertEquals("farm_green", storage.readThemeId())
        assertEquals("dark", storage.readAppearanceMode())

        // Simulate app restart
        val restarted = ThemeManager(storage)
        assertEquals(ThemeId.FARM_GREEN, restarted.config.value.themeId)
        assertEquals(AppearanceMode.DARK, restarted.config.value.appearanceMode)
        val scheme = restarted.resolveScheme(isSystemDark = false)
        assertEquals(ThemeId.FARM_GREEN, scheme.themeId)
        assertTrue(scheme.isDark)
    }

    @Test
    fun appearanceModeSystemFollowsPlatformDarkFlag() {
        val storage = InMemoryThemeStorage()
        val manager = ThemeManager(storage)

        manager.selectTheme(ThemeId.HARVEST)
        manager.selectAppearanceMode(AppearanceMode.SYSTEM)

        val lightResolved = manager.resolveScheme(isSystemDark = false)
        val darkResolved = manager.resolveScheme(isSystemDark = true)
        assertFalse(lightResolved.isDark)
        assertTrue(darkResolved.isDark)
        assertEquals(ThemeId.HARVEST, lightResolved.themeId)
        assertEquals(ThemeId.HARVEST, darkResolved.themeId)
    }

    @Test
    fun themesHaveDistinctVisualIdentities() {
        val harvestLight = ThemeRegistry.get(ThemeId.HARVEST).resolve(preferDark = false)
        val farmGreenLight = ThemeRegistry.get(ThemeId.FARM_GREEN).resolve(preferDark = false)
        val harvestDark = ThemeRegistry.get(ThemeId.HARVEST).resolve(preferDark = true)
        val farmGreenDark = ThemeRegistry.get(ThemeId.FARM_GREEN).resolve(preferDark = true)

        assertNotEquals(harvestLight.colors.primary, farmGreenLight.colors.primary)
        assertNotEquals(harvestLight.colors.background, farmGreenLight.colors.background)
        assertNotEquals(harvestDark.colors.primary, farmGreenDark.colors.primary)
        assertNotEquals(harvestDark.colors.background, farmGreenDark.colors.background)
    }
}
