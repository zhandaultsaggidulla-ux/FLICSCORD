package chat.stoat.screens.settings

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
import chat.stoat.api.FlicscordStoreApi
import chat.stoat.api.FlicscordStoreData
import chat.stoat.api.StoatAPI
import chat.stoat.navigation.Navigator
import chat.stoat.settings.dsl.SettingsPage
import kotlinx.coroutines.launch

@Composable
fun FlicscordStoreScreen(navigator: Navigator) {
    var store by remember { mutableStateOf<FlicscordStoreData?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun refreshStore() {
        loading = true
        error = null
        try {
            store = FlicscordStoreApi.load()
        } catch (e: Exception) {
            error = e.message ?: "Не удалось загрузить магазин"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        refreshStore()
    }

    SettingsPage(
        navigator = navigator,
        title = { Text("FLICSCORD STORE") }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card {
                Column(Modifier.padding(18.dp)) {
                    Text("FLICSCORD WALLET", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${store?.coins ?: "—"} COINS",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text("Баланс загружается с сервера")
                    Text("ТВОЙ ID: " + (StoatAPI.selfId ?: "не загружен"))
                }
            }

            if (loading && store == null) {
                CircularProgressIndicator()
            }

            error?.let { errorText ->
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Ошибка магазина: $errorText")
                        Button(onClick = { scope.launch { refreshStore() } }) {
                            Text("Повторить")
                        }
                    }
                }
            }

            message?.let { messageText ->
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text(messageText)
                    }
                }
            }

            store?.let { data ->
                Text("КАТАЛОГ МАГАЗИНА", style = MaterialTheme.typography.titleLarge)
                if (data.items.isEmpty()) {
                    Text("В магазине пока нет товаров.")
                }

                data.items.forEach { item ->
                    Card {
                        Column(
                            Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text(item.description)
                            Text("Категория: ${item.category}")
                            Text("Цена: ${item.price} Coins")
                            Text(if (item.stock == "∞") "Остаток: не ограничен" else "Остаток: ${item.stock}")
                            Button(
                                enabled = !loading &&
                                    (item.stock.toIntOrNull()?.let { it > 0 } ?: true),
                                onClick = {
                                    scope.launch {
                                        loading = true
                                        error = null
                                        message = null
                                        try {
                                            message = FlicscordStoreApi.purchase(item.code)
                                            store = FlicscordStoreApi.load()
                                        } catch (e: Exception) {
                                            error = e.message ?: "Покупка не выполнена"
                                        } finally {
                                            loading = false
                                        }
                                    }
                                }
                            ) {
                                Text("Купить за ${item.price} Coins")
                            }
                        }
                    }
                }
            }

            Button(
                enabled = !loading,
                onClick = { scope.launch { refreshStore() } }
            ) {
                Text("Обновить магазин")
            }
        }
    }
}
