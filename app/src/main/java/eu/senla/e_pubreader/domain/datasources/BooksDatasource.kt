package eu.senla.e_pubreader.domain.datasources

import eu.senla.e_pubreader.domain.model.BookModel

interface BooksDatasource {

    fun getBooks(): List<BookModel>

    fun saveBook(bookModel: BookModel)
}