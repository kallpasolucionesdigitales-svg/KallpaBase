package com.kallpa.base.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.kallpa.base.data.BusinessSettingsRepository
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.BusinessSettingsInput

@Composable
fun rememberSettingsState(
    repository: BusinessSettingsRepository,
    onSaved: (BusinessSettings) -> Unit = {},
): SettingsState {
    val scope = rememberCoroutineScope()
    var savedInput by rememberSaveable { mutableStateOf<BusinessSettingsInput?>(null) }
    val state = remember(repository, scope) {
        SettingsState(
            repository = repository,
            scope = scope,
            initialInput = savedInput,
            onInputChange = { savedInput = it },
            onSaved = onSaved,
        )
    }
    LaunchedEffect(state) { state.load() }
    return state
}
