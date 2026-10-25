package dev.sayed.uns.presentation.repository

import dev.sayed.uns.entity.DontKillAppConfig
import dev.sayed.uns.entity.DialogContent
import dev.sayed.uns.repository.BatteryOptimizationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi
import uns.presentation.generated.resources.Res

class BatteryOptimizationRepositoryImpl : BatteryOptimizationRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private var cachedConfig: DontKillAppConfig? = null

    @OptIn(ExperimentalResourceApi::class)
    override suspend fun getBatteryOptimizationInstructions(manufacturer: String, languageCode: String): DialogContent {
        if (cachedConfig == null) {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    Res.readBytes("files/dont_kill_app.json")
                }
                val content = bytes.decodeToString()
                cachedConfig = json.decodeFromString<DontKillAppConfig>(content)
            } catch (_: Exception) {
                // Ignored
            }
        }

        val brands = cachedConfig?.brands ?: emptyList()
        val targetManufacturer = manufacturer.lowercase()
        val brand = brands.find { it.manufacturer.lowercase() == targetManufacturer }
            ?: brands.find { it.manufacturer.lowercase() == "default" }
            ?: brands.firstOrNull()

        val dialogMap = brand?.dialog ?: emptyMap()
        val langKey = if (languageCode.startsWith("ar")) "ar" else "en"
        return dialogMap[langKey] ?: dialogMap["en"] ?: DialogContent(
            title = "Check App Settings",
            message = "Make sure background activity is allowed for the app.",
            steps = listOf("Settings → Battery → Battery optimization")
        )
    }
}
