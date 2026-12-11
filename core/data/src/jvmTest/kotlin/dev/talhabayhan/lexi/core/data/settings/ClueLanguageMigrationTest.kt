package dev.talhabayhan.lexi.core.data.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.talhabayhan.lexi.core.data.content.ClueLanguageRepositoryImpl
import dev.talhabayhan.lexi.core.data.testing.ContentFixture.FixtureCard
import dev.talhabayhan.lexi.core.data.testing.TestDatabases
import dev.talhabayhan.lexi.core.domain.config.FeatureFlags
import dev.talhabayhan.lexi.core.domain.game.GameConfig
import dev.talhabayhan.lexi.core.domain.platform.DeviceLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Phase 2 task 2.17 (ADR 0029 "Existing users"): installs from before 1.2 keep Turkish clues, no new onboarding. */
class ClueLanguageMigrationTest {
    private val dir: File = createTempDirectory("lexi-clue-language-").toFile()
    private val path = File(dir, "datastore/settings.preferences_pb").path

    @AfterTest
    fun cleanUp() {
        dir.deleteRecursively()
    }

    private fun TestScope.repositories(): Pair<SettingsRepositoryImpl, OnboardingRepositoryImpl> {
        val dataStore = createSettingsDataStore(path, backgroundScope)
        return SettingsRepositoryImpl(dataStore, GameConfig(), backgroundScope) to OnboardingRepositoryImpl(dataStore)
    }

    @Test
    fun `an old settings file without a clue language and a finished onboarding reads as Turkish`() = runTest {
        val dataStore = createSettingsDataStore(path, backgroundScope)
        // A 1.1 file of a player who never opened Settings: onboarding done, no clue_language key.
        dataStore.edit {
            it[booleanPreferencesKey("onboarding_completed")] = true
            it[stringPreferencesKey("selected_level")] = "B1"
            it[intPreferencesKey("daily_goal_wheels")] = 2
        }
        val settings = SettingsRepositoryImpl(dataStore, GameConfig(), backgroundScope)
        val onboarding = OnboardingRepositoryImpl(dataStore)

        assertEquals(ClueLanguage.TR, settings.settings.first().clueLanguage)
        assertTrue(onboarding.onboardingCompleted.first(), "the onboarding must not run again")
        assertEquals(2, settings.settings.first().dailyGoalWheels)
    }

    @Test
    fun `a 1_1_5 player on an English phone keeps Turkish clues in the 1_2 release that ships English`() = runTest {
        val dataStore = createSettingsDataStore(path, backgroundScope)
        dataStore.edit {
            it[booleanPreferencesKey("onboarding_completed")] = true
            it[stringPreferencesKey("selected_level")] = "B1"
        }
        val settings = SettingsRepositoryImpl(dataStore, GameConfig(), backgroundScope)
        val io = StandardTestDispatcher(testScheduler)
        val content = TestDatabases(
            io = io,
            cards = listOf(FixtureCard("a1-kitchen", "KITCHEN", otherClues = mapOf("en" to ("a room" to null)))),
            clueLanguages = mapOf("tr" to true, "en" to true),
        )
        val release = ClueLanguageRepositoryImpl(
            content.databases,
            io,
            settings,
            FeatureFlags(devClueLanguages = false),
            DeviceLanguage { "en-US" },
        )

        // English is offered, yet the old install keeps Turkish: no onboarding and no forced sheet (stored is offered).
        assertEquals(listOf(ClueLanguage.EN, ClueLanguage.TR).toSet(), release.available().toSet())
        assertEquals(ClueLanguage.TR, release.current())
        assertTrue(OnboardingRepositoryImpl(dataStore).onboardingCompleted.first())
        content.close()
    }

    @Test
    fun `the value 1_1 stored with every settings update reads as Turkish`() = runTest {
        val dataStore = createSettingsDataStore(path, backgroundScope)
        dataStore.edit { it[stringPreferencesKey("clue_language")] = "TR" }

        val settings = SettingsRepositoryImpl(dataStore, GameConfig(), backgroundScope)

        assertEquals(ClueLanguage.TR, settings.settings.first().clueLanguage)
    }

    @Test
    fun `a new install has no clue language until one is stored`() = runTest {
        val (settings, onboarding) = repositories()

        assertNull(settings.settings.first().clueLanguage)
        assertFalse(onboarding.onboardingCompleted.first())

        settings.update { it.copy(dailyGoalWheels = 3) }
        assertNull(settings.settings.first().clueLanguage, "writing other settings must not store a clue language")

        settings.update { it.copy(clueLanguage = ClueLanguage.EN) }
        assertEquals(ClueLanguage.EN, settings.settings.first().clueLanguage)
    }

    @Test
    fun `a stored language is kept as its code and wins over the migration`() = runTest {
        val dataStore = createSettingsDataStore(path, backgroundScope)
        dataStore.edit {
            it[booleanPreferencesKey("onboarding_completed")] = true
            it[stringPreferencesKey("clue_language")] = "en"
        }
        val settings = SettingsRepositoryImpl(dataStore, GameConfig(), backgroundScope)

        assertEquals(ClueLanguage.EN, settings.settings.first().clueLanguage)
        settings.update { it.copy(clueLanguage = ClueLanguage("de")) }
        assertEquals("de", dataStore.data.first()[stringPreferencesKey("clue_language")])
    }
}
