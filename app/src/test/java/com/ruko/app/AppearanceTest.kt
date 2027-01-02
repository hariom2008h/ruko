package com.ruko.app

import com.ruko.app.core.ColorChoice
import com.ruko.app.core.LauncherIcons
import com.ruko.app.core.Logo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Color scheme, the five logos, and the ten launcher icons that make them work. */
class AppearanceTest {

    @Test
    fun colorSchemeFollowsThePhoneOnlyWhenSetToSystem() {
        assertTrue(ColorChoice.SYSTEM.isDark(systemDark = true))
        assertFalse(ColorChoice.SYSTEM.isDark(systemDark = false))
        assertFalse(ColorChoice.LIGHT.isDark(systemDark = true))
        assertFalse(ColorChoice.LIGHT.isDark(systemDark = false))
        assertTrue(ColorChoice.DARK.isDark(systemDark = true))
        assertTrue(ColorChoice.DARK.isDark(systemDark = false))
    }

    @Test
    fun theChoicesAreInTheOrderOfTheButtons() {
        // The Appearance page shows System, Light, Dark and uses the position as the choice.
        assertEquals(listOf(ColorChoice.SYSTEM, ColorChoice.LIGHT, ColorChoice.DARK), ColorChoice.entries)
        assertEquals(listOf(Logo.A, Logo.B, Logo.C, Logo.D, Logo.E), Logo.entries)
    }

    @Test
    fun fiveLogosMakeTenDifferentLauncherAliases() {
        assertEquals(10, LauncherIcons.all.size)
        assertEquals(10, LauncherIcons.all.toSet().size)
        assertEquals("com.ruko.app.LauncherALight", LauncherIcons.aliasName(Logo.A, dark = false))
        assertEquals("com.ruko.app.LauncherEDark", LauncherIcons.aliasName(Logo.E, dark = true))
    }

    // The tests run inside the app/ folder.
    private val manifest get() = File("src/main/AndroidManifest.xml").readText()

    @Test
    fun theManifestDeclaresEveryAliasAndOnlyOneIsOnByDefault() {
        val text = manifest
        val enabledByDefault = mutableListOf<String>()
        LauncherIcons.all.forEach { full ->
            val short = ".${full.removePrefix("com.ruko.app.")}"
            val start = text.indexOf("android:name=\"$short\"")
            assertTrue("$short is not in the manifest", start >= 0)
            val tag = text.substring(start, text.indexOf('>', start))
            assertTrue("$short must point at MainActivity", tag.contains("android:targetActivity=\".MainActivity\""))
            if (tag.contains("android:enabled=\"true\"")) enabledByDefault += short
        }
        assertEquals(listOf(".LauncherALight"), enabledByDefault)
    }

    @Test
    fun mainActivityHasNoLauncherEntryOfItsOwn() {
        // Each alias has the LAUNCHER category once; MainActivity itself would add an eleventh icon.
        val launcherEntries = Regex("android.intent.category.LAUNCHER").findAll(manifest).count()
        assertEquals(10, launcherEntries)
    }

    @Test
    fun everyLogoHasItsDrawableAndItsAdaptiveIcon() {
        Logo.entries.forEach { logo ->
            listOf("light", "dark").forEach { variant ->
                val letter = logo.name.lowercase()
                val drawable = File("src/main/res/drawable/ic_logo_${letter}_$variant.xml")
                val icon = File("src/main/res/mipmap-anydpi-v26/ic_launcher_${letter}_$variant.xml")
                assertTrue("${drawable.name} is missing", drawable.isFile)
                assertTrue("${icon.name} is missing", icon.isFile)
                assertTrue(
                    "${icon.name} must use ${drawable.nameWithoutExtension}",
                    icon.readText().contains("@drawable/${drawable.nameWithoutExtension}")
                )
                // The light variant sits on orange, the dark variant on ink.
                val background = if (variant == "light") "@color/orange" else "@color/ink"
                assertTrue("${icon.name} background", icon.readText().contains("<background android:drawable=\"$background\""))
            }
        }
    }

    @Test
    fun theApplicationIconIsTheDefaultAlias() {
        assertTrue(manifest.contains("android:icon=\"@mipmap/ic_launcher_a_light\""))
    }

    @Test
    fun theDarkLookHasAWindowBackgroundSoThereIsNoWhiteFlash() {
        val night = File("src/main/res/values-night/themes.xml").readText()
        assertTrue(night.contains("Theme.Ruko"))
        assertTrue(night.contains("#0E1512"))
    }
}
