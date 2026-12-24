package com.igurus.tiffin.models

import kotlinx.serialization.Serializable

/**
 * Top-level container matching `res/raw/kitchens.json`.
 */
@Serializable
data class KitchensResponse(
    val kitchens: List<Kitchen>
)

/**
 * Represents a tiffin kitchen near the user along with its 7-day menu.
 */
@Serializable
data class Kitchen(
    val id: String,
    val name: String,
    val cuisine: String,
    val pricePerTiffin: Int,
    val isVeg: Boolean,
    val rating: Double,
    val kitchenImageUrl: String,
    val cuisineImageUrl: String,
    val weeklyMenu: List<DailyMenu>
)

/**
 * Represents a single day's lunch and dinner menu for a kitchen.
 */
@Serializable
data class DailyMenu(
    val day: String,
    val lunch: String,
    val dinner: String,
    val dishImageUrl: String
)
