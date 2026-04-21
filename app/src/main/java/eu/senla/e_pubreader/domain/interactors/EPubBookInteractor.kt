package eu.senla.e_pubreader.domain.interactors

import eu.senla.e_pubreader.domain.datasources.BooksDatasource
import eu.senla.e_pubreader.domain.model.BookModel
import javax.inject.Inject

class EPubBookInteractor @Inject constructor(
    val booksDatasource: BooksDatasource
): BookInteractor {

    override suspend fun getBooksFromStore(): List<BookModel> {
        return booksDatasource.getBooks()
    }

    override suspend fun saveBookAtStore(bookModel: BookModel) {
        booksDatasource.saveBook(bookModel = bookModel)
    }
}