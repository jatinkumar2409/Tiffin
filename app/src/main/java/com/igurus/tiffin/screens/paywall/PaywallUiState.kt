package com.igurus.tiffin.screens.paywall

/**
 * Payment lifecycle state managed by [PaywallViewModel] so it survives configuration changes.
 */
sealed interface PaymentState {
    data object Idle : PaymentState
    data object Processing : PaymentState
    data class Error(val message: String) : PaymentState
    data object Success : PaymentState
}

/**
 * UI state for [PaywallScreen].
 */
data class PaywallUiState(
    val billingDateText: String,
    val paymentState: PaymentState = PaymentState.Idle
) {
    val isProcessing: Boolean
        get() = paymentState is PaymentState.Processing
}
