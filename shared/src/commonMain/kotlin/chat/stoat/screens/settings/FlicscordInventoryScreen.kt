package chat.stoat.screens.settings

import chat.stoat.api.FlicscordStoreApi
import chat.stoat.api.FlicscordCollectible
import chat.stoat.navigation.Navigator
import chat.stoat.settings.dsl.SettingsPage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun FlicscordInventoryScreen(navigator: Navigator) {
    var items by remember { mutableStateOf<List<FlicscordCollectible>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun refresh() {
        loading = true
        error = null
        try {
            items = FlicscordStoreApi.loadCollectibles()
        } catch (e: Exception) {
            error = e.message ?: "Не удалось загрузить инвентарь"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        refresh()
    }

    SettingsPage(
        navigator = navigator,
        title = { Text("FLICSCORD INVENTORY") }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("МОЯ КОЛЛЕКЦИЯ", style = MaterialTheme.typography.titleLarge)

            if (loading && items.isEmpty()) {
                CircularProgressIndicator()
            }

            error?.let { errorText ->
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Ошибка: $errorText")
                        Button(
                            onClick = {
                                scope.launch { refresh() }
                            }
                        ) {
                            Text("Повторить")
                        }
                    }
                }
            }

            if (!loading && error == null && items.isEmpty()) {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Инвентарь пока пуст")
                        Spacer(Modifier.height(6.dp))
                        Text("Купленные предметы появятся здесь.")
                    }
                }
            }

            items.forEach { item ->
                Card {
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        Text("Категория: ${item.category}")
                        Text("Код: ${item.code}")
                        Text("ID предмета: ${item.id}")
                    }
                }
            }

            Button(
                enabled = !loading,
                onClick = {
                    scope.launch { refresh() }
                }
            ) {
                Text(if (loading) "Загрузка..." else "Обновить инвентарь")
            }
        }
    }
}
