package com.igurus.tiffin.core

import android.util.Log

/**
 * Single analytics contract instrumented at the 4 key moments of the Tiffin user journey:
 * 1. `user_signed_in` — Logged in `AuthViewModel` when a user successfully signs in.
 * 2. `purchase_succeeded` — Logged in `PaywallViewModel` when a trial/subscription purchase is saved.
 * 3. `kitchens_loaded` — Logged in `KitchensViewModel` when local kitchens JSON loads successfully.
 * 4. `paywall_skipped_active_subscription` — Logged in `KitchenDetailsViewModel` / `TiffinNavigation`
 *    when a user with an active subscription skips the paywall and proceeds directly to booking.
 */
interface Analytics {
    fun logEvent(name: String, properties: Map<String, Any?> = emptyMap())
}

/**
 * Logcat-backed implementation of [Analytics].
 */
class LogcatAnalytics(
    private val tag: String = DEFAULT_TAG
) : Analytics {

    override fun logEvent(name: String, properties: Map<String, Any?>) {
        val propsFormatted = if (properties.isEmpty()) {
            "{}"
        } else {
            properties.entries.joinToString(prefix = "{", postfix = "}", separator = ", ") { (k, v) ->
                "$k=$v"
            }
        }
        Log.d(tag, "event=$name | props=$propsFormatted")
    }

    private companion object {
        const val DEFAULT_TAG = "TiffinAnalytics"
    }
}

/**
 * Canonical event names for the 4 tracked moments.
 */
object AnalyticsEvents {
    const val USER_SIGNED_IN = "user_signed_in"
    const val PURCHASE_SUCCEEDED = "purchase_succeeded"
    const val KITCHENS_LOADED = "kitchens_loaded"
    const val PAYWALL_SKIPPED_ACTIVE_SUBSCRIPTION = "paywall_skipped_active_subscription"
}
