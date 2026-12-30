package com.kallpa.base

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.kallpa.base.data.RoomBudgetRepository
import com.kallpa.base.data.RoomBusinessSettingsRepository
import com.kallpa.base.data.RoomCatalogRepository
import com.kallpa.base.data.RoomClientRepository
import com.kallpa.base.data.local.JsonLegacyBudgetBackup
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.data.local.Migration4To5
import com.kallpa.base.domain.SystemBudgetClock
import com.kallpa.base.share.AndroidBudgetSharer
import com.kallpa.base.ui.MainScreen

class MainActivity : ComponentActivity() {
    private lateinit var database: KallpaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database = Room.databaseBuilder(
            applicationContext,
            KallpaDatabase::class.java,
            KallpaDatabase.DATABASE_NAME,
        )
            .addMigrations(
                KallpaDatabase.MIGRATION_1_2,
                KallpaDatabase.MIGRATION_2_3,
                KallpaDatabase.MIGRATION_3_4,
                Migration4To5(JsonLegacyBudgetBackup(applicationContext)),
            )
            .build()
        val repository = RoomClientRepository(database.clientDao())
        val catalogRepository = RoomCatalogRepository(database.catalogDao())
        val budgetRepository = RoomBudgetRepository(database.budgetDao(), SystemBudgetClock)
        val settingsRepository = RoomBusinessSettingsRepository(
            database.businessSettingsDao(),
            database.budgetDao(),
        )
        val budgetSharer = AndroidBudgetSharer(applicationContext)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        repository = repository,
                        catalogRepository = catalogRepository,
                        budgetRepository = budgetRepository,
                        settingsRepository = settingsRepository,
                        budgetSharer = budgetSharer,
                        clock = SystemBudgetClock,
                        startOnHome = true,
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }
}

@Composable
fun CounterScreen() {
    var count by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Greeting("KallpaBase")
        Text(text = "Clics: $count")
        Button(onClick = { count++ }) {
            Text(text = "Incrementar")
        }
    }
}

@Composable
fun Greeting(name: String) {
    Text(text = "Hola, $name!")
}

@Preview(showBackground = true)
@Composable
private fun CounterScreenPreview() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            CounterScreen()
        }
    }
}
