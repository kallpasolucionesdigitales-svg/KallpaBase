package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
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
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SettingsFormTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val saved = BusinessSettings(
        nombre = "Kallpa Soluciones",
        identificacionFiscal = "20-12345678-9",
        telefono = "999888777",
        email = "ana@example.com",
        gananciaBps = 3_000,
        descuentoBps = 1_000,
        umbralDescuento = 10,
        horasDefaultCents = 50L,
        tarifaHoraDefaultCents = 1_800_000L,
        insumoPapeleriaDefaultCents = 350_000L,
        vigenciaDias = 10,
        numeroPrefijo = "P",
        siguienteNumero = 8,
    )

    private lateinit var repository: FakeBusinessSettingsRepository

    @Test
    fun nombreInvalidoBloqueaGuardado() {
        render()

        composeTestRule
            .onNodeWithContentDescription("Nombre o razón social")
            .performTextClearance()
        save()

        composeTestRule
            .onNodeWithText("El nombre del negocio es obligatorio")
            .performScrollTo()
            .assertIsDisplayed()
        assertNull(repository.savedSettings)
        assertEquals("Kallpa Soluciones", repository.settings.nombre)
    }

    @Test
    fun emailInvalidoBloqueaGuardado() {
        render()

        composeTestRule
            .onNodeWithContentDescription("Email")
            .performTextClearance()
        composeTestRule
            .onNodeWithContentDescription("Email")
            .performTextInput("sin-arroba")
        save()

        composeTestRule
            .onNodeWithText("El email no es válido")
            .performScrollTo()
            .assertIsDisplayed()
        assertNull(repository.savedSettings)

        composeTestRule
            .onNodeWithContentDescription("Email")
            .performTextClearance()
        save()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            repository.savedSettings != null
        }
        assertEquals("", repository.savedSettings?.email)
    }

    @Test
    fun gananciaInvalidaBloqueaGuardado() {
        render()

        setField("Ganancia", "21.999")
        save()

        composeTestRule
            .onNodeWithText("La ganancia debe estar entre 0 y 100")
            .performScrollTo()
            .assertIsDisplayed()
        assertNull(repository.savedSettings)

        setField("Ganancia", "21.5")
        save()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            repository.savedSettings != null
        }
        assertEquals(2150, repository.savedSettings?.gananciaBps)
    }

    @Test
    fun descuentoUmbralYCostosFijosValidos() {
        render()

        setField("Umbral de descuento", "0")
        setField("Horas", "-1")
        setField("Insumo papelería", "abc")
        save()

        composeTestRule
            .onNodeWithText("El umbral debe ser mayor a cero")
            .performScrollTo()
            .assertIsDisplayed()
        assertNull(repository.savedSettings)

        setField("Umbral de descuento", "12")
        setField("Horas", "0.75")
        setField("Tarifa por hora", "20000")
        setField("Insumo papelería", "3500")
        save()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            repository.savedSettings != null
        }
        assertEquals(12, repository.savedSettings?.umbralDescuento)
        assertEquals(75L, repository.savedSettings?.horasDefaultCents)
        assertEquals(2_000_000L, repository.savedSettings?.tarifaHoraDefaultCents)
        assertEquals(350_000L, repository.savedSettings?.insumoPapeleriaDefaultCents)
    }

    @Test
    fun vigenciaInvalidaBloqueaGuardado() {
        render()

        setField("Vigencia", "366")
        save()

        composeTestRule
            .onNodeWithText("La vigencia debe estar entre 1 y 365 días")
            .performScrollTo()
            .assertIsDisplayed()
        assertNull(repository.savedSettings)

        setField("Vigencia", "365")
        save()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            repository.savedSettings != null
        }
        assertEquals(365, repository.savedSettings?.vigenciaDias)
    }

    @Test
    fun prefijoInvalidoBloqueaGuardado() {
        render()

        setField("Prefijo", "p-1")
        save()

        composeTestRule
            .onNodeWithText("El prefijo debe tener entre 1 y 8 letras o números")
            .performScrollTo()
            .assertIsDisplayed()
        assertNull(repository.savedSettings)

        setField("Prefijo", "PRES")
        save()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            repository.savedSettings != null
        }
        assertEquals("PRES", repository.savedSettings?.numeroPrefijo)
    }

    @Test
    fun siguienteNumeroInvalidoBloqueaGuardado() {
        render(maxSequence = 7)

        setField("Siguiente número", "7")
        save()

        composeTestRule
            .onNodeWithText("El siguiente número debe ser mayor al último asignado")
            .performScrollTo()
            .assertIsDisplayed()
        assertNull(repository.savedSettings)

        setField("Siguiente número", "8")
        save()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            repository.savedSettings != null
        }
        assertEquals(8, repository.savedSettings?.siguienteNumero)
    }

    private fun render(maxSequence: Int = 0) {
        repository = FakeBusinessSettingsRepository(settings = saved, maxSequence = maxSequence)
        composeTestRule.setContent {
            MaterialTheme {
                SettingsScreen(repository = repository)
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun setField(description: String, value: String) {
        val field = composeTestRule.onNodeWithContentDescription(description)
        field.performScrollTo()
        field.performTextClearance()
        field.performTextInput(value)
    }

    private fun save() {
        composeTestRule
            .onNodeWithContentDescription("Guardar configuración")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
    }
}
