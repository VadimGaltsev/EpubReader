package eu.senla.e_pubreader.domain.interactors

import eu.senla.e_pubreader.domain.model.BookModel

interface BookInteractor {

    suspend fun getBooksFromStore(): List<BookModel>

    suspend fun saveBookAtStore(bookModel: BookModel)
}