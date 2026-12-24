package com.igurus.tiffin.screens.kitchenDetails

import com.igurus.tiffin.models.Kitchen

/**
 * Represents the UI state for the Kitchen Details screen.
 */
sealed interface KitchenDetailsUiState {
    /** Loading state while fetching kitchen details and weekly menu. */
    data object Loading : KitchenDetailsUiState

    /** Failure state when the kitchen could not be loaded. */
    data class Error(
        val message: String
    ) : KitchenDetailsUiState

    /** Loaded state holding the selected kitchen and its 7-day menu. */
    data class Success(
        val kitchen: Kitchen
    ) : KitchenDetailsUiState
}
