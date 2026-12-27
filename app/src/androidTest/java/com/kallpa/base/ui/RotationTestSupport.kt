package com.kallpa.base.ui

import android.content.pm.ActivityInfo
import android.os.SystemClock
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.kallpa.base.MainActivity
import org.junit.Assert.fail

private const val ACTIVITY_RECREATION_TIMEOUT_MS = 10_000L
private const val ACTIVITY_POLL_INTERVAL_MS = 25L

private typealias MainActivityRule =
    AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

/**
 * Rota la actividad a horizontal de forma determinista.
 *
 * Oculta primero el teclado virtual y espera a que la actividad se recree antes
 * de llamar a `waitForIdle`. Llamarlo mientras la actividad anterior aún está
 * viva puede dejar un callback `postOnAnimation` sobre una vista que se destruye
 * en la rotación; entonces `waitForIdle` espera para siempre al siguiente frame
 * y el test agota el timeout.
 */
internal fun MainActivityRule.rotarALandscape() {
    ocultarTeclado()
    val actividadAnterior = activity
    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    esperarActividadRecreada(actividadAnterior)
    waitForIdle()
}

private fun MainActivityRule.ocultarTeclado() {
    runOnUiThread {
        val inputMethodManager = activity.getSystemService(InputMethodManager::class.java)
        inputMethodManager.hideSoftInputFromWindow(activity.window.decorView.windowToken, 0)
    }
    waitForIdle()
}

private fun MainActivityRule.esperarActividadRecreada(actividadAnterior: MainActivity) {
    val scenario = activityRule.scenario
    val limite = SystemClock.uptimeMillis() + ACTIVITY_RECREATION_TIMEOUT_MS
    while (SystemClock.uptimeMillis() < limite) {
        var actividadActual: MainActivity? = null
        runCatching {
            scenario.onActivity { actividadActual = it }
        }
        val recreada = actividadActual != null &&
            actividadActual !== actividadAnterior &&
            scenario.state == Lifecycle.State.RESUMED
        if (recreada) return
        Thread.sleep(ACTIVITY_POLL_INTERVAL_MS)
    }
    fail("La actividad no se recreó al rotar a horizontal")
}
