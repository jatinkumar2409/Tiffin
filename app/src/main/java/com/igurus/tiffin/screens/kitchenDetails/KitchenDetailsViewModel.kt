package com.igurus.tiffin.screens.kitchenDetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igurus.tiffin.core.Analytics
import com.igurus.tiffin.core.AnalyticsEvents
import com.igurus.tiffin.core.datastore.SessionManager
import com.igurus.tiffin.repos.KitchenRepository
import com.igurus.tiffin.repos.SubscriptionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Target destination after evaluating session and subscription status on "Book Slot".
 */
sealed interface BookSlotDestination {
    data object Auth : BookSlotDestination
    data object Paywall : BookSlotDestination
    data object BookSlot : BookSlotDestination
}

/**
 * ViewModel responsible for loading a single kitchen's details and weekly menu,
 * and gating slot booking on active session + active subscription.
 */
class KitchenDetailsViewModel(
    private val kitchenId: String,
    private val repository: KitchenRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val sessionManager: SessionManager,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow<KitchenDetailsUiState>(KitchenDetailsUiState.Loading)
    val uiState: StateFlow<KitchenDetailsUiState> = _uiState.asStateFlow()

    private val _bookSlotDestination = MutableStateFlow<BookSlotDestination?>(null)
    val bookSlotDestination: StateFlow<BookSlotDestination?> = _bookSlotDestination.asStateFlow()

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

    fun onBookSlotRequested() {
        viewModelScope.launch {
            val session = sessionManager.getCurrentSession()
            val destination = when {
                session == null -> BookSlotDestination.Auth
                subscriptionRepository.hasActiveSubscription(session.uid) -> {
                    analytics.logEvent(
                        name = AnalyticsEvents.PAYWALL_SKIPPED_ACTIVE_SUBSCRIPTION,
                        properties = mapOf(
                            "uid" to session.uid,
                            "kitchen_id" to kitchenId,
                            "source" to "kitchen_details"
                        )
                    )
                    BookSlotDestination.BookSlot
                }
                else -> BookSlotDestination.Paywall
            }
            _bookSlotDestination.value = destination
        }
    }

    fun consumeBookSlotDestination() {
        _bookSlotDestination.value = null
    }

    fun retry() {
        loadKitchenDetails()
    }
}
