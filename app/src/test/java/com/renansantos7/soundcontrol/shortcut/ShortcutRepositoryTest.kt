package com.renansantos7.soundcontrol.shortcut

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ShortcutRepositoryTest {
    private val backend = HashMap<Int, String>()

    private fun repository() = ShortcutRepository(
        read = { slot -> backend[slot] },
        write = { slot, packageName ->
            if (packageName == null) backend.remove(slot) else backend[slot] = packageName
        },
    )

    @Test
    fun emptyGridHasSixEmptySlots() {
        assertEquals(List(ShortcutRepository.SLOT_COUNT) { null }, repository().load())
    }

    @Test
    fun savedShortcutIsLoadedInItsSlot() {
        repository().save(slot = 4, packageName = "com.example.maps")

        assertEquals(
            listOf(null, null, null, null, "com.example.maps", null),
            repository().load(),
        )
    }

    @Test
    fun assignmentSurvivesRepositoryRecreation() {
        repository().save(slot = 0, packageName = "com.example.player")

        val afterRestart = repository()

        assertEquals("com.example.player", afterRestart.load()[0])
    }

    @Test
    fun clearEmptiesOnlyTheRequestedSlot() {
        val repository = repository()
        repository.save(0, "com.example.a")
        repository.save(1, "com.example.b")

        repository.clear(0)

        assertEquals(listOf<String?>(null, "com.example.b", null, null, null, null), repository.load())
    }

    @Test
    fun slotOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            repository().save(ShortcutRepository.SLOT_COUNT, "com.example.a")
        }
    }

    @Test
    fun uninstalledAppClearsItsSlotWhenGridIsLoaded() {
        val repository = repository()
        repository.save(0, "com.example.installed")
        repository.save(1, "com.example.removed")

        val loaded = repository.loadClearingMissing { it == "com.example.installed" }

        assertEquals("com.example.installed", loaded[0])
        assertEquals(null, loaded[1])
        assertEquals(null, backend[1])
    }

    @Test
    fun onlySavedSlotsAreCheckedForInstallation() {
        val repository = repository()
        repository.save(2, "com.example.saved")
        val checked = mutableListOf<String>()

        repository.loadClearingMissing { packageName ->
            checked += packageName
            true
        }

        assertEquals(listOf("com.example.saved"), checked)
    }
}
