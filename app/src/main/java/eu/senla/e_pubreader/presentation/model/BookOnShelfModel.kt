package eu.senla.e_pubreader.presentation.model

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import eu.senla.e_pubreader.domain.model.BookModel
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.io.ByteArrayOutputStream

@Serializable
data class BookOnShelfModel(
    val name: String = "",
    val path: String,
    val lastPage: String = "",
    val bookMarks: List<String> = emptyList(),
    val contentTable: String = "",
    @Contextual
    val cover: Bitmap? = null,
)

fun BookOnShelfModel.intoModel(): BookModel {
    return with(this) {
        BookModel(
            name = name,
            path = path,
            lastPage = lastPage,
            bookMarks = bookMarks,
            content = contentTable,
            cover = ByteArrayOutputStream().use {
                cover?.compress(Bitmap.CompressFormat.JPEG, 100, it)
                it.toByteArray()
            }
        )
    }
}

fun BookModel.intoModel(): BookOnShelfModel {
    return with(this) {
        BookOnShelfModel(
            name = name,
            path = path,
            lastPage = lastPage,
            bookMarks = bookMarks,
            contentTable = content,
            cover = BitmapFactory.decodeByteArray(cover, 0, cover.size)
        )
    }
}