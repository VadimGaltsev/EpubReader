package eu.senla.e_pubreader.di.modules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap
import eu.senla.e_pubreader.di.annotations.ViewModelKey
import eu.senla.e_pubreader.di.factories.ViewModelDaggerFactory
import eu.senla.e_pubreader.presentation.viewmodels.ReaderViewModel

@Module
interface ViewModelModule {

    @Binds
    @IntoMap
    @ViewModelKey(ReaderViewModel::class)
    fun bindReaderViewModel(
        booksViewModel: ReaderViewModel
    ): ViewModel

    @Binds
    fun bindViewModelFactory(daggerFactory: ViewModelDaggerFactory): ViewModelProvider.Factory
}