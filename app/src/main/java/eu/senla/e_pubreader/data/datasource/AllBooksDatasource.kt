package eu.senla.e_pubreader.data.datasource

import eu.senla.e_pubreader.data.model.intoModel
import eu.senla.e_pubreader.data.repositories.LocalBookRepository
import eu.senla.e_pubreader.domain.datasources.BooksDatasource
import eu.senla.e_pubreader.domain.model.BookModel
import eu.senla.e_pubreader.domain.model.intoBook
import javax.inject.Inject

class AllBooksDatasource @Inject constructor(
    val localBookRepository: LocalBookRepository,
) : BooksDatasource {

    override fun getBooks(): List<BookModel> {
        return localBookRepository.getBooks().map { it.intoModel() }
    }

    override fun saveBook(bookModel: BookModel) {
        localBookRepository.saveBook(bookModel.intoBook())
    }
}
