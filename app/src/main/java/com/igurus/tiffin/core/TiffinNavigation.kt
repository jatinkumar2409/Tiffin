package com.igurus.tiffin.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.igurus.tiffin.core.datastore.SessionManager
import com.igurus.tiffin.repos.SubscriptionRepository
import com.igurus.tiffin.screens.auth.AuthRoute
import com.igurus.tiffin.screens.bookSlot.BookSlotScreen
import com.igurus.tiffin.screens.kitchenDetails.KitchenDetailsRoute
import com.igurus.tiffin.screens.kitchens.KitchensRoute
import com.igurus.tiffin.screens.paywall.PaywallRoute
import com.igurus.tiffin.screens.splash.LaunchDestination
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable
data class AuthKey(
    val redirectAfterAuth: Boolean = false,
    val kitchenId: String? = null
) : NavKey

@Serializable
data object KitchensListKey : NavKey

@Serializable
data class KitchenDetailsKey(val kitchenId: String) : NavKey

@Serializable
data class PaywallKey(val kitchenId: String? = null) : NavKey

@Serializable
data class BookSlotKey(val kitchenId: String) : NavKey

/**
 * Top-level Navigation 3 host with a saveable back stack that survives
 * configuration changes and process death.
 *
 * Initial back stack based on [launchDestination]:
 * - [LaunchDestination.KITCHENS]: `[KitchensListKey]`
 * - [LaunchDestination.AUTH]: `[KitchensListKey, AuthKey]`
 * - [LaunchDestination.PAYWALL]: `[KitchensListKey, PaywallKey]`
 */
@Composable
fun TiffinNavDisplay(
    launchDestination: LaunchDestination = LaunchDestination.KITCHENS,
    sessionManager: SessionManager = koinInject(),
    subscriptionRepository: SubscriptionRepository = koinInject(),
    analytics: Analytics = koinInject()
) {
    val initialStack = when (launchDestination) {
        LaunchDestination.KITCHENS -> arrayOf<NavKey>(KitchensListKey)
        LaunchDestination.AUTH -> arrayOf(KitchensListKey, AuthKey(redirectAfterAuth = true))
        LaunchDestination.PAYWALL -> arrayOf(KitchensListKey, PaywallKey())
    }
    val backStack = rememberNavBackStack(*initialStack)
    val scope = rememberCoroutineScope()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is KitchensListKey -> NavEntry(key) {
                    KitchensRoute(
                        onKitchenClick = { kitchen ->
                            backStack.add(KitchenDetailsKey(kitchenId = kitchen.id))
                        },
                        onSignInClick = {
                            backStack.add(AuthKey(redirectAfterAuth = false))
                        }
                    )
                }

                is KitchenDetailsKey -> NavEntry(key) {
                    KitchenDetailsRoute(
                        kitchenId = key.kitchenId,
                        onBackClick = dropUnlessResumed {
                            backStack.removeLastOrNull()
                        },
                        onNavigateToAuth = {
                            backStack.add(
                                AuthKey(
                                    redirectAfterAuth = true,
                                    kitchenId = key.kitchenId
                                )
                            )
                        },
                        onNavigateToPaywall = {
                            backStack.add(PaywallKey(kitchenId = key.kitchenId))
                        },
                        onNavigateToBookSlot = {
                            backStack.add(BookSlotKey(kitchenId = key.kitchenId))
                        }
                    )
                }

                is AuthKey -> NavEntry(key) {
                    AuthRoute(
                        onAuthSuccess = {
                            backStack.removeLastOrNull()
                            if (key.redirectAfterAuth) {
                                val targetKitchenId = key.kitchenId
                                scope.launch {
                                    val session = sessionManager.getCurrentSession()
                                    val hasActiveSub = session != null &&
                                        subscriptionRepository.hasActiveSubscription(session.uid)
                                    if (hasActiveSub) {
                                        analytics.logEvent(
                                            name = AnalyticsEvents.PAYWALL_SKIPPED_ACTIVE_SUBSCRIPTION,
                                            properties = mapOf(
                                                "uid" to session.uid,
                                                "kitchen_id" to targetKitchenId,
                                                "source" to "post_auth"
                                            )
                                        )
                                        if (targetKitchenId != null) {
                                            backStack.add(BookSlotKey(kitchenId = targetKitchenId))
                                        }
                                    } else {
                                        backStack.add(PaywallKey(kitchenId = targetKitchenId))
                                    }
                                }
                            }
                        }
                    )
                }

                is PaywallKey -> NavEntry(key) {
                    PaywallRoute(
                        onBackClick = dropUnlessResumed {
                            backStack.removeLastOrNull()
                        },
                        onSubscriptionSuccess = {
                            backStack.removeLastOrNull()
                            val targetKitchenId = key.kitchenId
                            if (targetKitchenId != null) {
                                backStack.add(BookSlotKey(kitchenId = targetKitchenId))
                            }
                        }
                    )
                }

                is BookSlotKey -> NavEntry(key) {
                    BookSlotScreen(
                        kitchenId = key.kitchenId,
                        onBackClick = dropUnlessResumed {
                            backStack.removeLastOrNull()
                        }
                    )
                }

                else -> error("Unknown navigation key: $key")
            }
        }
    )
}
