package eu.senla.e_pubreader.data.provider

import eu.senla.e_pubreader.data.model.Book

interface LocalFileProvider {

    fun loadFiles(path: String): List<Book>

    fun saveFile(directory: String, book: Book): Boolean
}