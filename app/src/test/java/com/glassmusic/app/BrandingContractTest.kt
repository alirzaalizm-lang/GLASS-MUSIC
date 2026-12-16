package com.glassmusic.app

import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandingContractTest {
    @Test fun englishCreditIsExact() {
        assertEquals("Created & Designed by Alireza", AppStrings(AppLanguage.ENGLISH).aboutCredit)
    }

    @Test fun persianCreditExists() {
        assertTrue(AppStrings(AppLanguage.PERSIAN).aboutCredit.contains("علیرضا"))
    }

    @Test fun signatureTaglineIsPresentInBothLanguages() {
        assertTrue(AppStrings(AppLanguage.ENGLISH).signatureTagline.isNotBlank())
        assertTrue(AppStrings(AppLanguage.PERSIAN).signatureTagline.isNotBlank())
    }
}
