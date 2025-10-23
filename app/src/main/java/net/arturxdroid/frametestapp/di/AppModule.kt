package net.arturxdroid.frametestapp.di

import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import net.arturxdroid.frametestapp.data.FavoritesDataSource
import net.arturxdroid.frametestapp.data.LocalDataSource
import net.arturxdroid.frametestapp.data.MediaRepository
import net.arturxdroid.frametestapp.ui.viewmodel.CatalogViewModel
import net.arturxdroid.frametestapp.ui.viewmodel.DetailViewModel

val dataModule = module {
    // Data Sources
    single { FavoritesDataSource(androidContext()) }
    single { LocalDataSource() }
    
    // Repositories
    single { MediaRepository(get(), get()) }
}

val viewModelModule = module {
    // ViewModels
    viewModel { CatalogViewModel(get()) }
    
    // DetailViewModel with parameter
    viewModel { (mediaId: Int) -> DetailViewModel(get(), mediaId) }
}

val appModules = listOf(
    dataModule,
    viewModelModule
)
