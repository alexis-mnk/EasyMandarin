package com.chinoisfacile.mandarin.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CollapsedUnitsPersistenceTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun collapsedUnitsDefaultToEmptyAndToggleCleanly() = runTest {
        val prefsFile = File(tempFolder.root, "toggle_test.preferences_pb")
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { prefsFile },
            )
            val store = UserPreferencesDataStore(dataStore)

            assertTrue(store.collapsedUnitIds.first().isEmpty())

            val hsk1Unit1 = UserPreferencesDataStore.collapsedUnitKey(hskLevel = 1, unitId = "hsk1_u1")
            val hsk4Unit1 = UserPreferencesDataStore.collapsedUnitKey(hskLevel = 4, unitId = "hsk4_u1")

            store.toggleUnitCollapsed(hsk4Unit1)
            assertEquals(setOf(hsk4Unit1), store.collapsedUnitIds.first())
            assertFalse(hsk1Unit1 in store.collapsedUnitIds.first())

            store.toggleUnitCollapsed(hsk1Unit1)
            assertEquals(setOf(hsk4Unit1, hsk1Unit1), store.collapsedUnitIds.first())

            store.toggleUnitCollapsed(hsk4Unit1)
            assertEquals(setOf(hsk1Unit1), store.collapsedUnitIds.first())

            store.setUnitCollapsed(hsk4Unit1, collapsed = true)
            assertEquals(setOf(hsk1Unit1, hsk4Unit1), store.collapsedUnitIds.first())

            store.setUnitCollapsed(hsk4Unit1, collapsed = true)
            assertEquals(setOf(hsk1Unit1, hsk4Unit1), store.collapsedUnitIds.first())

            store.setUnitCollapsed(hsk1Unit1, collapsed = false)
            assertEquals(setOf(hsk4Unit1), store.collapsedUnitIds.first())
        } finally {
            scope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun collapsedUnitsPersistAcrossStoreRecreation() = runTest {
        val prefsFile = File(tempFolder.root, "restart_test.preferences_pb")
        val hsk1Unit2 = UserPreferencesDataStore.collapsedUnitKey(hskLevel = 1, unitId = "hsk1_u2")
        val hsk4Unit1 = UserPreferencesDataStore.collapsedUnitKey(hskLevel = 4, unitId = "hsk4_u1")

        val initialScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val initialDataStore = PreferenceDataStoreFactory.create(
                scope = initialScope,
                produceFile = { prefsFile },
            )
            val initialStore = UserPreferencesDataStore(initialDataStore)
            initialStore.toggleUnitCollapsed(hsk1Unit2)
            initialStore.toggleUnitCollapsed(hsk4Unit1)
            assertEquals(setOf(hsk1Unit2, hsk4Unit1), initialStore.collapsedUnitIds.first())
        } finally {
            initialScope.coroutineContext[Job]?.cancelAndJoin()
        }

        val restartedScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val restartedDataStore = PreferenceDataStoreFactory.create(
                scope = restartedScope,
                produceFile = { prefsFile },
            )
            val restartedStore = UserPreferencesDataStore(restartedDataStore)
            val restored = restartedStore.collapsedUnitIds.first()
            assertEquals(setOf(hsk1Unit2, hsk4Unit1), restored)
            assertFalse("hsk1_u1" in restored)
        } finally {
            restartedScope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun collapsedUnitKeyNamespacesByHskLevel() {
        assertEquals("hsk1_u1", UserPreferencesDataStore.collapsedUnitKey(1, "hsk1_u1"))
        val hsk1Generic = UserPreferencesDataStore.collapsedUnitKey(1, "u1")
        val hsk4Generic = UserPreferencesDataStore.collapsedUnitKey(4, "u1")
        assertNotEquals(hsk1Generic, hsk4Generic)
        assertEquals("hsk1_unit_u1", hsk1Generic)
        assertEquals("hsk4_unit_u1", hsk4Generic)
    }
}
