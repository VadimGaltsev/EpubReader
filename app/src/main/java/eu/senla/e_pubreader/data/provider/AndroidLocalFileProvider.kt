package eu.senla.e_pubreader.data.provider

import android.content.Context
import androidx.core.net.toUri
import eu.senla.e_pubreader.data.model.Book
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.cbor.Cbor
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import java.io.File
import javax.inject.Inject
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readBytes

class AndroidLocalFileProvider @Inject constructor(val context: Context) : LocalFileProvider {

    @OptIn(ExperimentalSerializationApi::class)
    override fun loadFiles(path: String): List<Book> {
        return with(context.cacheDir.resolve(path)) {
            if (!exists()) return emptyList()
            this.toPath().listDirectoryEntries().filter { it.name.endsWith(".cbor") }
                .map {
                    val bytes = it.readBytes()
                    Cbor.decodeFromByteArray<Book>(bytes)
                }
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    override fun saveFile(directory: String, book: Book): Boolean {
        return with(context.cacheDir.resolve(directory)) {
            val newBook = File(this, "${book.name.replace(" ", "_")}.epub")
            if (newBook.parentFile?.exists() == false) newBook.parentFile?.mkdirs()
            if (newBook.exists()) {
                saveBookState(book, path = directory)
                return false
            }
            val isFileCreated = newBook.createNewFile()
            val size = context.contentResolver.openInputStream(book.path.toUri()).use { input ->
                newBook.outputStream().use { output -> input?.copyTo(output) }
            }
            if (size == 0L) {
                newBook.delete()
                return false
            }
            saveBookState(book, directory)
            isFileCreated
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    private fun saveBookState(book: Book, path: String) {
        with(context.cacheDir.resolve(path)) {
            if (!exists()) mkdirs()
            val newBookData = File(this, "${book.name.replace(" ", "_")}_metadata.cbor")
            runCatching {
                val bytes = Cbor.encodeToByteArray(book)

                newBookData.outputStream().buffered().use {
                    it.write(bytes)
                }
            }.onFailure { newBookData.delete() }
        }
    }
}