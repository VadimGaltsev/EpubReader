package eu.senla.e_pubreader.di.modules

import dagger.Binds
import dagger.Module
import eu.senla.e_pubreader.data.datasource.AllBooksDatasource
import eu.senla.e_pubreader.data.provider.AndroidLocalFileProvider
import eu.senla.e_pubreader.data.provider.LocalFileProvider
import eu.senla.e_pubreader.domain.datasources.BooksDatasource

@Module
interface DataModule {

    @Binds
    fun bindFileProvider(androidLocalFileProvider: AndroidLocalFileProvider): LocalFileProvider

    @Binds
    fun bindBookDatasource(allBooksDatasource: AllBooksDatasource): BooksDatasource
}