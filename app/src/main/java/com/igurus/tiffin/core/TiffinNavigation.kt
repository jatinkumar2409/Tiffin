package com.igurus.tiffin.core

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.igurus.tiffin.screens.kitchenDetails.KitchenDetailsRoute
import com.igurus.tiffin.screens.kitchens.KitchensRoute
import kotlinx.serialization.Serializable

@Serializable
data object KitchensListKey : NavKey

@Serializable
data class KitchenDetailsKey(val kitchenId: String) : NavKey

/**
 * Top-level Navigation 3 host with a saveable back stack that survives
 * configuration changes and process death.
 */
@Composable
fun TiffinNavDisplay() {
    val backStack = rememberNavBackStack(KitchensListKey)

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
                        onSubscribeClick = {
                            // Paywall flow will be connected here later.
                        }
                    )
                }

                else -> error("Unknown navigation key: $key")
            }
        }
    )
}
