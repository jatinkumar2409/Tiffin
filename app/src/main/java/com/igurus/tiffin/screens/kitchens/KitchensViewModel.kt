package com.igurus.tiffin.screens.kitchens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igurus.tiffin.core.Analytics
import com.igurus.tiffin.core.AnalyticsEvents
import com.igurus.tiffin.core.datastore.SessionManager
import com.igurus.tiffin.models.Kitchen
import com.igurus.tiffin.repos.KitchenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel managing kitchen loading, search/veg filtering, and UI state transitions.
 */
class KitchensViewModel(
    private val repository: KitchenRepository,
    private val sessionManager: SessionManager,
    private val analytics: Analytics,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private sealed interface LoadState {
        data object Loading : LoadState
        data class Loaded(val kitchens: List<Kitchen>) : LoadState
        data class Error(val message: String) : LoadState
    }

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    private val searchQuery = savedStateHandle.getStateFlow(KEY_SEARCH_QUERY, "")
    private val vegOnly = savedStateHandle.getStateFlow(KEY_VEG_ONLY, false)

    val uiState: StateFlow<KitchensUiState> = combine(
        loadState,
        searchQuery,
        vegOnly
    ) { state, query, isVegOnly ->
        when (state) {
            LoadState.Loading -> KitchensUiState.Loading
            is LoadState.Error -> KitchensUiState.Error(state.message)
            is LoadState.Loaded -> {
                val trimmedQuery = query.trim()
                val filtered = state.kitchens.filter { kitchen ->
                    val matchesVeg = !isVegOnly || kitchen.isVeg
                    val matchesQuery = trimmedQuery.isEmpty() ||
                        kitchen.name.contains(trimmedQuery, ignoreCase = true) ||
                        kitchen.cuisine.contains(trimmedQuery, ignoreCase = true)
                    matchesVeg && matchesQuery
                }
                KitchensUiState.Success(
                    kitchens = filtered,
                    totalCount = state.kitchens.size,
                    searchQuery = query,
                    vegOnly = isVegOnly
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KitchensUiState.Loading
    )

    val isLoggedIn: StateFlow<Boolean> = sessionManager.isLoggedInFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    init {
        loadKitchens()
    }

    fun loadKitchens() {
        loadState.value = LoadState.Loading
        viewModelScope.launch {
            repository.getKitchens()
                .onSuccess { kitchens ->
                    loadState.value = LoadState.Loaded(kitchens)
                    analytics.logEvent(
                        name = AnalyticsEvents.KITCHENS_LOADED,
                        properties = mapOf("count" to kitchens.size)
                    )
                }
                .onFailure { throwable ->
                    loadState.value = LoadState.Error(
                        throwable.message?.takeIf { it.isNotBlank() }
                            ?: "Unable to load kitchens. Please try again."
                    )
                }
        }
    }

    fun retry() {
        loadKitchens()
    }

    fun onSearchQueryChange(query: String) {
        savedStateHandle[KEY_SEARCH_QUERY] = query
    }

    fun onVegOnlyChange(onlyVeg: Boolean) {
        savedStateHandle[KEY_VEG_ONLY] = onlyVeg
    }

    fun clearFilters() {
        savedStateHandle[KEY_SEARCH_QUERY] = ""
        savedStateHandle[KEY_VEG_ONLY] = false
    }

    fun signOut() {
        viewModelScope.launch {
            sessionManager.clearSession()
        }
    }

    private companion object {
        const val KEY_SEARCH_QUERY = "kitchens_search_query"
        const val KEY_VEG_ONLY = "kitchens_veg_only"
    }
}
