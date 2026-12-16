package com.glassmusic.app.ui.localization

import com.glassmusic.app.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStringsTest {
    @Test fun persianIsRtlAndEnglishIsLtr() {
        assertTrue(AppStrings(AppLanguage.PERSIAN).isRtl)
        assertFalse(AppStrings(AppLanguage.ENGLISH).isRtl)
    }

    @Test fun creditMatchesRequirement() {
        assertEquals("Created & Designed by Alireza", AppStrings(AppLanguage.ENGLISH).aboutCredit)
        assertTrue(AppStrings(AppLanguage.PERSIAN).aboutCredit.contains("علیرضا"))
    }

    @Test fun signatureStringsAreLocalized() {
        assertEquals("SIGNATURE", AppStrings(AppLanguage.ENGLISH).signatureLabel)
        assertEquals("امضا", AppStrings(AppLanguage.PERSIAN).signatureLabel)
        assertTrue(AppStrings(AppLanguage.ENGLISH).signatureTagline.contains("Frosted Glass"))
    }

    @Test fun localizedSongCountUsesProperLanguage() {
        assertEquals("3 songs", AppStrings(AppLanguage.ENGLISH).songCount(3))
        assertEquals("3 آهنگ", AppStrings(AppLanguage.PERSIAN).songCount(3))
    }
}
