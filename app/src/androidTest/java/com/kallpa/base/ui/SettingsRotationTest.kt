package com.kallpa.base.ui

import android.content.pm.ActivityInfo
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
        val tax = composeTestRule.onNodeWithContentDescription("Impuesto")
        tax.performScrollTo()
        tax.performTextClearance()
        tax.performTextInput("21")

        composeTestRule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                editableText("Nombre o razón social") == "Negocio rotado"
            }.getOrDefault(false)
        }

        assertEquals("Negocio rotado", editableText("Nombre o razón social"))
        assertEquals("20-999", editableText("Identificación fiscal"))
        assertEquals("21", editableText("Impuesto"))
    }

    private fun editableText(contentDescription: String): String = composeTestRule
        .onNodeWithContentDescription(contentDescription)
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text
}
