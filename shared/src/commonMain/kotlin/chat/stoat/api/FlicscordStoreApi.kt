package chat.stoat.api

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class FlicscordStoreItem(
    val code: String,
    val name: String,
    val description: String,
    val category: String,
    val price: String,
    val stock: String)

data class FlicscordStoreData(
    val coins: String,
    val items: List<FlicscordStoreItem>
)

data class FlicscordCollectible(
    val id: String,
    val code: String,
    val name: String,
    val category: String,
    val purchasedAt: String
)

object FlicscordStoreApi {
    private const val BASE_URL = "http://127.0.0.1:3000"

    private val client by lazy {
        HttpClient(StoatAPIHost.platform.createHttpEngine())
    }

    private val json = Json { ignoreUnknownKeys = true }

    private suspend fun requestToken(): String {
        val stoatToken = StoatAPIHost.storage.kvStorage.get("sessionToken")
            ?: error("Сначала войдите в аккаунт Stoat")

        val response = client.post("$BASE_URL/api/auth/stoat") {
            contentType(ContentType.Application.Json)
            setBody(
                buildJsonObject {
                    put("stoatToken", stoatToken)
                }.toString()
            )
        }

        val body = response.bodyAsText()
        if (response.status.value !in 200..299) {
            val message = runCatching {
                json.parseToJsonElement(body).jsonObject["error"]?.jsonPrimitive?.content
            }.getOrNull()
            error(message ?: "Ошибка авторизации магазина: HTTP ${response.status.value}")
        }

        val token = json.parseToJsonElement(body)
            .jsonObject["token"]?.jsonPrimitive?.content
            ?: error("Сервер не выдал токен магазина")

        StoatAPIHost.storage.kvStorage.set("flicscordToken", token)
        return token
    }

    private suspend fun getStore(path: String, token: String) =
        client.get("$BASE_URL/api/store/$path") {
            header("Authorization", "Bearer $token")
        }

    suspend fun load(): FlicscordStoreData {
        val token = requestToken()

        val walletResponse = getStore("wallet", token)
        val walletBody = walletResponse.bodyAsText()
        if (walletResponse.status.value !in 200..299) {
            error("Не удалось загрузить кошелёк: HTTP ${walletResponse.status.value}")
        }

        val coins = json.parseToJsonElement(walletBody)
            .jsonObject["coins"]?.jsonPrimitive?.content ?: "0"

        val catalogResponse = getStore("catalog", token)
        val catalogBody = catalogResponse.bodyAsText()
        if (catalogResponse.status.value !in 200..299) {
            error("Не удалось загрузить каталог: HTTP ${catalogResponse.status.value}")
        }

        val items = json.parseToJsonElement(catalogBody)
            .jsonObject["items"]?.jsonArray?.map { element ->
                val item = element.jsonObject
                FlicscordStoreItem(
                    code = item["code"]?.jsonPrimitive?.content ?: "",
                    name = item["name"]?.jsonPrimitive?.content ?: "",
                    description = item["description"]?.jsonPrimitive?.content ?: "",
                    category = item["category"]?.jsonPrimitive?.content ?: "",
                    price = item["price"]?.jsonPrimitive?.content ?: "0",
                    stock = item["stock"]?.let { if (it == JsonNull) "∞" else it.jsonPrimitive.content } ?: "∞"
                )
            } ?: emptyList()

        return FlicscordStoreData(coins, items)
    }

    suspend fun purchase(code: String): String {
        val token = requestToken()
        val response = client.post("$BASE_URL/api/store/purchase") {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("code", code) }.toString())
        }

        val body = response.bodyAsText()
        val result = runCatching {
            json.parseToJsonElement(body).jsonObject
        }.getOrNull()

        if (response.status.value !in 200..299) {
            error(result?.get("error")?.jsonPrimitive?.content
                ?: "Ошибка покупки: HTTP ${response.status.value}")
        }

        return result?.get("message")?.jsonPrimitive?.content ?: "Покупка выполнена"
    }

    suspend fun loadCollectibles(): List<FlicscordCollectible> {
        val token = requestToken()
        val response = getStore("collectibles", token)
        val body = response.bodyAsText()

        if (response.status.value !in 200..299) {
            error("Не удалось загрузить инвентарь: HTTP ${response.status.value}")
        }

        return json.parseToJsonElement(body)
            .jsonObject["collectibles"]?.jsonArray?.map { element ->
                val item = element.jsonObject
                val data = item["collectible_data"]?.jsonObject

                FlicscordCollectible(
                    id = item["id"]?.jsonPrimitive?.content ?: "",
                    code = data?.get("code")?.jsonPrimitive?.content ?: "",
                    name = data?.get("name")?.jsonPrimitive?.content ?: "Неизвестный предмет",
                    category = data?.get("category")?.jsonPrimitive?.content ?: "",
                    purchasedAt = item["created_at"]?.jsonPrimitive?.content ?: ""
                )
            } ?: emptyList()
    }
}
