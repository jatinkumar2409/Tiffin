package com.igurus.tiffin.core

import com.igurus.tiffin.core.datastore.SessionManager
import com.igurus.tiffin.core.room.TiffinDatabase
import com.igurus.tiffin.repos.AuthRepository
import com.igurus.tiffin.repos.KitchenRepository
import com.igurus.tiffin.repos.LocalAuthRepository
import com.igurus.tiffin.repos.LocalKitchenRepository
import com.igurus.tiffin.repos.LocalSubscriptionRepository
import com.igurus.tiffin.repos.SubscriptionRepository
import com.igurus.tiffin.screens.auth.AuthViewModel
import com.igurus.tiffin.screens.kitchenDetails.KitchenDetailsViewModel
import com.igurus.tiffin.screens.kitchens.KitchensViewModel
import com.igurus.tiffin.screens.paywall.PaywallViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<Analytics> { LogcatAnalytics() }
    single { TiffinDatabase.build(androidContext()) }
    single { get<TiffinDatabase>().userDao() }
    single { get<TiffinDatabase>().subscriptionDao() }
    single { SessionManager(context = androidContext()) }
    single<AuthRepository> {
        LocalAuthRepository(userDao = get())
    }
    single<KitchenRepository> {
        LocalKitchenRepository(context = androidContext())
    }
    single<SubscriptionRepository> {
        LocalSubscriptionRepository(subscriptionDao = get())
    }
    viewModelOf(::AuthViewModel)
    viewModelOf(::KitchensViewModel)
    viewModelOf(::PaywallViewModel)
    viewModel { (kitchenId: String) ->
        KitchenDetailsViewModel(
            kitchenId = kitchenId,
            repository = get(),
            subscriptionRepository = get(),
            sessionManager = get(),
            analytics = get()
        )
    }
}
