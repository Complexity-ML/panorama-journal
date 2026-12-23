package com.complexity.panoramajournal

import com.complexity.panoramajournal.data.Journal
import org.junit.Assert.assertEquals
import org.junit.Test

class JournalTest {
    @Test
    fun entriesAreSortedNewestFirst() {
        val entries = Journal.parse(
            """[{"id":"a","title":"A","date":"2026-01-01","note":"x"},
                {"id":"b","title":"B","date":"2026-05-01"}]"""
        )
        assertEquals(listOf("b", "a"), entries.map { it.id })
        assertEquals("", entries[0].note)
    }
}
