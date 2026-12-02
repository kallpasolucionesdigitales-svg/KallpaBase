package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.testing.FakeBusinessSettingsRepository
import com.kallpa.base.ui.settings.SettingsScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun abreConValoresPorDefecto() {
        render(FakeBusinessSettingsRepository())

        composeTestRule.onNodeWithText("Configuración").assertIsDisplayed()
        composeTestRule.onNodeWithText("Datos del negocio").assertIsDisplayed()
        composeTestRule.onNodeWithText("Moneda: USD (\$)").assertIsDisplayed()
        assertEquals("", editableText("Nombre o razón social"))
        assertEquals("0", editableText("Impuesto"))
        assertEquals("7", editableText("Vigencia"))
        assertEquals("P", editableText("Prefijo"))
        assertEquals("1", editableText("Siguiente número"))
        composeTestRule.onNodeWithText("Impuesto por defecto").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Vigencia por defecto").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Numeración").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun semanticaAccesible() {
        render(FakeBusinessSettingsRepository())

        listOf(
            "Nombre o razón social",
            "Identificación fiscal",
            "Dirección",
            "Teléfono",
            "Email",
            "Impuesto",
            "Vigencia",
            "Prefijo",
            "Siguiente número",
        ).forEach { description ->
            composeTestRule.onNodeWithContentDescription(description).assertExists()
        }
        composeTestRule
            .onNodeWithContentDescription("Guardar configuración")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription("Cancelar configuración")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription("Moneda")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun cancelarDescartaCambios() {
        val repository = FakeBusinessSettingsRepository(
            settings = BusinessSettings(nombre = "Negocio original", vigenciaDias = 10),
        )
        render(repository)

        composeTestRule
            .onNodeWithContentDescription("Nombre o razón social")
            .performTextClearance()
        composeTestRule
            .onNodeWithContentDescription("Nombre o razón social")
            .performTextInput("Negocio cambiado")
        composeTestRule
            .onNodeWithContentDescription("Cancelar configuración")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        assertEquals("Negocio original", editableText("Nombre o razón social"))
        assertEquals("Negocio original", repository.settings.nombre)
        assertEquals(null, repository.savedSettings)
    }

    private fun render(repository: FakeBusinessSettingsRepository) {
        composeTestRule.setContent {
            MaterialTheme {
                SettingsScreen(repository = repository)
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun editableText(contentDescription: String): String = composeTestRule
        .onNodeWithContentDescription(contentDescription)
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text
}
