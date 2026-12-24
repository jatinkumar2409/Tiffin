package com.igurus.tiffin.models

/**
 * Top-level container matching `res/raw/kitchens.json`.
 */
data class KitchensResponse(
    val kitchens: List<Kitchen>
)

/**
 * Represents a tiffin kitchen near the user along with its 7-day menu.
 */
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
data class DailyMenu(
    val day: String,
    val lunch: String,
    val dinner: String,
    val dishImageUrl: String
)
