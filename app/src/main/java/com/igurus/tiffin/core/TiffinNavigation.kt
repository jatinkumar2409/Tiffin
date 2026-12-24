package com.igurus.tiffin.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.igurus.tiffin.core.datastore.SessionManager
import com.igurus.tiffin.screens.auth.AuthRoute
import com.igurus.tiffin.screens.kitchenDetails.KitchenDetailsRoute
import com.igurus.tiffin.screens.kitchens.KitchensRoute
import com.igurus.tiffin.screens.paywall.PaywallScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable
data class AuthKey(
    val redirectToPaywall: Boolean = false,
    val kitchenId: String? = null
) : NavKey

@Serializable
data object KitchensListKey : NavKey

@Serializable
data class KitchenDetailsKey(val kitchenId: String) : NavKey

@Serializable
data class PaywallKey(val kitchenId: String? = null) : NavKey

/**
 * Top-level Navigation 3 host with a saveable back stack that survives
 * configuration changes and process death. Always starts on [KitchensListKey].
 */
@Composable
fun TiffinNavDisplay(
    sessionManager: SessionManager = koinInject()
) {
    val backStack = rememberNavBackStack(KitchensListKey)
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
                        }
                    )
                }

                is KitchenDetailsKey -> NavEntry(key) {
                    KitchenDetailsRoute(
                        kitchenId = key.kitchenId,
                        onBackClick = dropUnlessResumed {
                            backStack.removeLastOrNull()
                        },
                        onBookSlotClick = { kitchen ->
                            scope.launch {
                                val hasActiveSession = sessionManager.getCurrentSession() != null
                                if (hasActiveSession) {
                                    backStack.add(PaywallKey(kitchenId = kitchen.id))
                                } else {
                                    backStack.add(
                                        AuthKey(
                                            redirectToPaywall = true,
                                            kitchenId = kitchen.id
                                        )
                                    )
                                }
                            }
                        }
                    )
                }

                is AuthKey -> NavEntry(key) {
                    AuthRoute(
                        onAuthSuccess = {
                            backStack.removeLastOrNull()
                            if (key.redirectToPaywall) {
                                backStack.add(PaywallKey(kitchenId = key.kitchenId))
                            }
                        }
                    )
                }

                is PaywallKey -> NavEntry(key) {
                    PaywallScreen(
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
