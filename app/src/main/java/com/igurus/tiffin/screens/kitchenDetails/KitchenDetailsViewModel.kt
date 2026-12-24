package com.igurus.tiffin.screens.kitchenDetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igurus.tiffin.repos.KitchenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for loading a single kitchen's details and weekly menu.
 */
class KitchenDetailsViewModel(
    private val kitchenId: String,
    private val repository: KitchenRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<KitchenDetailsUiState>(KitchenDetailsUiState.Loading)
    val uiState: StateFlow<KitchenDetailsUiState> = _uiState.asStateFlow()

    init {
        loadKitchenDetails()
    }

    fun loadKitchenDetails() {
        _uiState.value = KitchenDetailsUiState.Loading
        viewModelScope.launch {
            repository.getKitchenById(kitchenId)
                .onSuccess { kitchen ->
                    _uiState.value = KitchenDetailsUiState.Success(kitchen)
                }
                .onFailure { throwable ->
                    _uiState.value = KitchenDetailsUiState.Error(
                        throwable.message?.takeIf { it.isNotBlank() }
                            ?: "Unable to load kitchen details. Please try again."
                    )
                }
        }
    }

    fun retry() {
        loadKitchenDetails()
    }
}
