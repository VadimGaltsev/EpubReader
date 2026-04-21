package eu.senla.e_pubreader.data.repositories

import eu.senla.e_pubreader.data.model.Book
import eu.senla.e_pubreader.data.provider.LocalFileProvider
import javax.inject.Inject
import javax.inject.Singleton

private const val BOOKS_PATH = "books"

@Singleton
class LocalBookRepository @Inject constructor(val localFileProvider: LocalFileProvider) {

    fun getBooks(): List<Book> {
        return localFileProvider.loadFiles(BOOKS_PATH)
    }

    fun saveBook(book: Book): Boolean {
        return localFileProvider.saveFile(BOOKS_PATH, book = book)
    }
}