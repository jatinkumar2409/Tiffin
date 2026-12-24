package com.igurus.tiffin.screens.kitchens

import com.igurus.tiffin.models.Kitchen

/**
 * Represents the UI state for the Kitchens list screen.
 */
sealed interface KitchensUiState {
    /** Initial or retry loading state while reading and parsing local kitchen data. */
    data object Loading : KitchensUiState

    /** Failure state when kitchens could not be loaded, exposing a retryable message. */
    data class Error(
        val message: String
    ) : KitchensUiState

    /** Loaded state holding both the total count and currently filtered kitchens. */
    data class Success(
        val kitchens: List<Kitchen>,
        val totalCount: Int = kitchens.size,
        val searchQuery: String = "",
        val vegOnly: Boolean = false
    ) : KitchensUiState {
        val isEmpty: Boolean
            get() = kitchens.isEmpty()

        val hasActiveFilters: Boolean
            get() = searchQuery.isNotBlank() || vegOnly
    }
}
