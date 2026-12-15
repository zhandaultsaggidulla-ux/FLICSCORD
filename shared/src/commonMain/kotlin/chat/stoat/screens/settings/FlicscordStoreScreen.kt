package chat.stoat.screens.settings

import chat.stoat.api.StoatAPI

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import chat.stoat.navigation.Navigator
import chat.stoat.settings.dsl.SettingsPage

@Composable
fun FlicscordStoreScreen(navigator: Navigator) {
    var number by remember { mutableStateOf("") }

    SettingsPage(
        navigator = navigator,
        title = { Text("FLICSCORD STORE") }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        "FLICSCORD WALLET",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "340 COINS",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text("Демонстрационный баланс")
                    Text("ТВОЙ ID: ${StoatAPI.selfId ?: \"не загружен\"}")
                }
            }

            Card {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        "КРАСИВЫЕ НОМЕРА",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = number,
                        onValueChange = {
                            number = it.filter { char -> char.isDigit() }.take(12)
                        },
                        label = { Text("Например, 888") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Проверка номера и покупка будут подключены к серверу.")
                }
            }

            Card {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        "🎁 ПОДАРКИ",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Адвент-подарки")
                    Text("Коллекционные NFT-подарки")
                    Text("Каталог скоро появится")
                }
            }

            Card {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        "OWNER PANEL",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Управление ценами, номерами и койнами будет доступно после подключения защищённого сервера.")
                }
            }
        }
    }
}
