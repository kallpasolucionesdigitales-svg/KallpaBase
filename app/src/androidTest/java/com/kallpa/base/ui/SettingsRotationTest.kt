package com.kallpa.base.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.kallpa.base.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsRotationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun estadoSobreviveRotacion() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Comenzar").performClick()
        composeTestRule
            .onNodeWithContentDescription("Configuración, disponible")
            .performClick()
        composeTestRule.waitForIdle()

        val name = composeTestRule.onNodeWithContentDescription("Nombre o razón social")
        name.performTextClearance()
        name.performTextInput("Negocio rotado")
        val taxId = composeTestRule.onNodeWithContentDescription("Identificación fiscal")
        taxId.performScrollTo()
        taxId.performTextInput("20-999")
        val ganancia = composeTestRule.onNodeWithContentDescription("Ganancia")
        ganancia.performScrollTo()
        ganancia.performTextClearance()
        ganancia.performTextInput("21")

        composeTestRule.rotarALandscape()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                editableText("Nombre o razón social") == "Negocio rotado"
            }.getOrDefault(false)
        }

        assertEquals("Negocio rotado", editableText("Nombre o razón social"))
        assertEquals("20-999", editableText("Identificación fiscal"))
        assertEquals("21", editableText("Ganancia"))
    }

    private fun editableText(contentDescription: String): String = composeTestRule
        .onNodeWithContentDescription(contentDescription)
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text
}
