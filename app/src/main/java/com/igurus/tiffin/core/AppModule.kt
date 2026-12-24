package com.igurus.tiffin.core

import com.igurus.tiffin.repos.KitchenRepository
import com.igurus.tiffin.repos.LocalKitchenRepository
import com.igurus.tiffin.screens.kitchenDetails.KitchenDetailsViewModel
import com.igurus.tiffin.screens.kitchens.KitchensViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<KitchenRepository> {
        LocalKitchenRepository(context = androidContext())
    }
    viewModelOf(::KitchensViewModel)
    viewModel { (kitchenId: String) ->
        KitchenDetailsViewModel(
            kitchenId = kitchenId,
            repository = get()
        )
    }
}
