package dev.sayed.uns.entity

import kotlinx.serialization.Serializable

@Serializable
data class DontKillAppConfig(
    val brands: List<BrandConfig>
)

@Serializable
data class BrandConfig(
    val manufacturer: String,
    val name: String,
    val dialog: Map<String, DialogContent>
)

@Serializable
data class DialogContent(
    val title: String,
    val message: String,
    val steps: List<String>
)
