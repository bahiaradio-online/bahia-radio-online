package com.bahiaradio.online.data

import org.junit.Assert.assertEquals
import org.junit.Test

class RadioStyleTest {
    @Test fun existingImagesKeepTheirPosition() {
        for (index in 0..5) assertEquals(index, restoredCover(index))
    }

    @Test fun retiredVideosAndInvalidPreferencesUseTheDefaultImage() {
        for (index in listOf(6, 7, 8, 9, -1, Int.MAX_VALUE)) {
            assertEquals(RadioStyle().cover, restoredCover(index))
        }
    }
}
