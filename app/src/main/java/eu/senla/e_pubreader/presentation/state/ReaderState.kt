package eu.senla.e_pubreader.presentation.state

import eu.senla.e_pubreader.presentation.model.BookOnShelfModel
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.Locator

sealed interface ReaderState {

    object Error : ReaderState

    data class ShowBookShelf(val books: List<BookOnShelfModel>) : ReaderState

    data class OpenBook(
        val isOverlayVisible: Boolean = false,
        val isDrawerOpened: Boolean = false,
        val contentTable: List<Link> = emptyList(),
        val bookmarks: List<Locator> = emptyList()
    ) : ReaderState
}