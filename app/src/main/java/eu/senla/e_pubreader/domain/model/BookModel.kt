package eu.senla.e_pubreader.domain.model

import eu.senla.e_pubreader.data.model.Book
import kotlinx.serialization.Serializable

@Serializable
data class BookModel(
    val name: String,
    val path: String,
    val lastPage: String,
    val bookMarks: List<String> = emptyList(),
    val content: String = "",
    val cover: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as BookModel

        if (lastPage != other.lastPage) return false
        if (name != other.name) return false
        if (path != other.path) return false
        if (bookMarks != other.bookMarks) return false
        if (!cover.contentEquals(other.cover)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + path.hashCode()
        result = 31 * result + lastPage.hashCode()
        result = 31 * result + bookMarks.hashCode()
        result = 31 * result + cover.contentHashCode()
        return result
    }

}

fun BookModel.intoBook(): Book {
    return with(this) {
        Book(
            name = name,
            path = path,
            lastPage = lastPage,
            bookMarks = bookMarks,
            content = content,
            cover = cover
        )
    }
}
