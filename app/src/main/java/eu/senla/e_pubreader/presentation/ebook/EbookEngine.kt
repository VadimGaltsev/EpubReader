package eu.senla.e_pubreader.presentation.ebook

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.util.Size
import androidx.core.graphics.createBitmap
import eu.senla.e_pubreader.presentation.model.BookOnShelfModel
import eu.senla.epub_readium.epub.ReadiumEngine
import org.json.JSONArray
import org.json.JSONObject
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.Locator
import org.readium.r2.shared.publication.services.coverFitting
import org.readium.r2.shared.toJSON
import org.readium.r2.shared.util.getOrElse
import org.readium.r2.shared.util.mediatype.MediaType
import org.readium.r2.shared.util.toAbsoluteUrl
import javax.inject.Inject

class EbookEngine @Inject constructor(val context: Context) {

    val readiumEngine by lazy { ReadiumEngine(context) }

    val defaultCover by lazy {
        createBitmap(200, 300).apply {
            Canvas(this).apply { drawColor(Color.GRAY) }
        }
    }

    fun getContentTable(rawContent: String): List<Link> {
        if (rawContent.isBlank()) return emptyList()
        return Link.fromJSONArray(JSONArray(rawContent))
    }

    fun getBookmarks(rawContent: List<String>): List<Locator> {
        if (rawContent.isEmpty()) return emptyList()
        return rawContent.mapNotNull { Locator.fromJSON(JSONObject(it)) }
    }

    suspend fun readBookMetadata(book: Uri): BookOnShelfModel {
        context.contentResolver.takePersistableUriPermission(
            book,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        val asset = readiumEngine.assetRetriever.retrieve(book.toAbsoluteUrl()!!, MediaType.EPUB)
            .getOrElse { error("Open failed: $it") }
        return readiumEngine.publicationOpener.open(asset, allowUserInteraction = false).map {
            BookOnShelfModel(
                path = book.toString(),
                name = it.metadata.title ?: "Unknown book",
                cover = it.coverFitting(Size(200, 300)) ?: defaultCover,
                contentTable = it.tableOfContents.toJSON().toString(),
            )
        }.getOrNull() ?: BookOnShelfModel(path = book.toString())
    }


}