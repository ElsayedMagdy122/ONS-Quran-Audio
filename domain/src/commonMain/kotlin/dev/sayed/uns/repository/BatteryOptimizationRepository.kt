package dev.sayed.uns.repository

import dev.sayed.uns.entity.DialogContent

interface BatteryOptimizationRepository {
    suspend fun getBatteryOptimizationInstructions(manufacturer: String, languageCode: String): DialogContent
}
