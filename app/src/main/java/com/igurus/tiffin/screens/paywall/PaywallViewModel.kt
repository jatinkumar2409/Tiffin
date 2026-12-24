package com.igurus.tiffin.screens.paywall

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igurus.tiffin.core.Analytics
import com.igurus.tiffin.core.AnalyticsEvents
import com.igurus.tiffin.core.datastore.SessionManager
import com.igurus.tiffin.core.room.entities.Subscription
import com.igurus.tiffin.repos.SubscriptionRepository
import java.util.Calendar
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel driving the simulated ₹1 trial payment and persisting the
 * resulting [Subscription] in Room. Holds payment state across configuration changes.
 */
class PaywallViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val sessionManager: SessionManager,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PaywallUiState(billingDateText = formatNextBillingDate())
    )
    val uiState: StateFlow<PaywallUiState> = _uiState.asStateFlow()

    fun startTrial() {
        val currentState = _uiState.value.paymentState
        if (currentState is PaymentState.Processing || currentState is PaymentState.Success) {
            return
        }

        _uiState.update { it.copy(paymentState = PaymentState.Processing) }

        viewModelScope.launch {
            delay(SIMULATED_PAYMENT_DELAY_DURATION)

            val session = sessionManager.getCurrentSession()
            if (session == null) {
                val message = "No active session found. Please sign in and try again."
                Log.e(TAG, "startTrial failed: $message")
                _uiState.update {
                    it.copy(paymentState = PaymentState.Error(message))
                }
                return@launch
            }

            val now = System.currentTimeMillis()
            val trialExpiry = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.HOUR_OF_DAY, 24)
            }.timeInMillis

            val subscription = Subscription(
                uid = session.uid,
                isActive = true,
                accessedTrialOn = now,
                subscribedOn = null,
                renewedOn = null,
                expiryDate = trialExpiry
            )

            subscriptionRepository.saveSubscription(subscription)
                .onSuccess { savedSubscription ->
                    analytics.logEvent(
                        name = AnalyticsEvents.PURCHASE_SUCCEEDED,
                        properties = mapOf(
                            "uid" to savedSubscription.uid,
                            "subscription_id" to savedSubscription.id,
                            "amount_now" to 1,
                            "recurring_amount" to 249
                        )
                    )
                    _uiState.update { it.copy(paymentState = PaymentState.Success) }
                }
                .onFailure { throwable ->
                    val message = throwable.message?.takeIf { msg -> msg.isNotBlank() }
                        ?: "Payment failed. Please try again."
                    Log.e(TAG, "startTrial failed while saving subscription for uid=${session.uid}: $message", throwable)
                    _uiState.update {
                        it.copy(paymentState = PaymentState.Error(message))
                    }
                }
        }
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(paymentState = PaymentState.Idle) }
    }

    private companion object {
        const val TAG = "PaywallViewModel"
        val SIMULATED_PAYMENT_DELAY_DURATION = 2.seconds
    }
}
