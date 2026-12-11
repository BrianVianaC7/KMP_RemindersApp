package org.bavc.kpm.feature.analysis

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertTrue
import org.bavc.kpm.core.data.locale.getAppLanguageTag
import org.bavc.kpm.feature.analysis.data.provider.AnalysisPromptProvider

class AnalysisLanguageTest {
    @Test
    fun followsLanguageRatherThanCountryAndReadsChangesForTheNextAnalysis() {
        val originalLocale = Locale.getDefault()
        try {
            // English in Mexico must remain English; the country does not choose the language.
            Locale.setDefault(Locale.forLanguageTag("en-MX"))
            assertTrue(promptForDevice().contains("Write every headline, commentary and scenario in English."))

            Locale.setDefault(Locale.forLanguageTag("es-US"))
            assertTrue(promptForDevice().contains("Write every headline, commentary and scenario in Spanish."))
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun unsupportedLanguagesUseEnglishAndSpanishTagsAcceptBothSeparators() {
        assertTrue(AnalysisPromptProvider.instructions("fr-CA").contains("scenario in English."))
        assertTrue(AnalysisPromptProvider.instructions("es_MX").contains("scenario in Spanish."))
        assertTrue(AnalysisPromptProvider.instructions("ES-es").contains("scenario in Spanish."))
    }

    private fun promptForDevice(): String = AnalysisPromptProvider.instructions(getAppLanguageTag())
}
