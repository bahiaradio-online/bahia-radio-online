package com.bahiaradio.online.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class StationNavigationTest {
    @Test fun destinationsHaveOneParent() {
        assertEquals(RadioTab.STATION, RadioTab.SCHEDULE.section)
        assertEquals(RadioTab.STATION, RadioTab.ARTISTS.section)
        assertEquals(RadioTab.FAVORITES, RadioTab.REQUESTS.section)
        assertEquals(RadioTab.FAVORITES, RadioTab.HEARD.section)
        RadioTab.entries.forEach { assertEquals(it.section, it.section.section) }
    }

    @Test fun repeatsReturnToFrontWithoutMergingDifferentArtists() {
        val first = recentSessionTracks(emptyList(), "Mar", "Luz")
        val second = recentSessionTracks(first, "Mar", "Sol")
        val latest = recentSessionTracks(second, "MAR", "Luz")
        assertEquals(listOf("Luz", "Sol"), latest.map { it.artist })
        assertEquals(latest, recentSessionTracks(latest, " ", "Sin título"))
    }

    @Test fun sessionIsBoundedAndMostRecentFirst() {
        val tracks = (1..100).fold(emptyList<com.bahiaradio.online.data.HistoryTrack>()) { seen, i ->
            recentSessionTracks(seen, "Tema $i", "Bahía")
        }
        assertEquals(50, tracks.size)
        assertEquals("Tema 100", tracks.first().title)
        assertEquals("Tema 51", tracks.last().title)
    }
}
