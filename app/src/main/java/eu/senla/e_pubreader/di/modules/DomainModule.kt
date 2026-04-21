package eu.senla.e_pubreader.di.modules

import dagger.Binds
import dagger.Module
import eu.senla.e_pubreader.domain.interactors.BookInteractor
import eu.senla.e_pubreader.domain.interactors.EPubBookInteractor

@Module
interface DomainModule {

    @Binds
    fun bindBooksInteractor(ePubBookInteractor: EPubBookInteractor): BookInteractor
}