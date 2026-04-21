package eu.senla.e_pubreader.presentation.viewmodels

import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.senla.e_pubreader.domain.interactors.BookInteractor
import eu.senla.e_pubreader.presentation.ebook.EbookEngine
import eu.senla.e_pubreader.presentation.model.BookOnShelfModel
import eu.senla.e_pubreader.presentation.model.intoModel
import eu.senla.e_pubreader.presentation.state.ReaderState
import eu.senla.e_pubreader.ui.navigation.AppRoutes
import eu.senla.epub_readium.epub.ReaderController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.Locator
import javax.inject.Inject

class ReaderViewModel @Inject constructor(
    val bookInteractor: BookInteractor,
    val ebookEngine: EbookEngine
) : ViewModel(), ReaderController {

    val isAppBarVisible = mutableStateOf(true)
    val readerState: MutableStateFlow<ReaderState> =
        MutableStateFlow(ReaderState.ShowBookShelf(emptyList()))

    val openedBookState: MutableStateFlow<ReaderState.OpenBook> =
        MutableStateFlow(ReaderState.OpenBook())
    val navigationEffects = MutableSharedFlow<AppRoutes>()

    var openedBook: BookOnShelfModel? = null
    var jumpAction: (Link?, Locator?) -> Unit = { _, _ -> }

    override fun saveLocation(location: Locator) {
        openedBook = openedBook?.copy(lastPage = location.toJSON().toString())
    }

    override fun onNavigate(onNavigate: (Link?, Locator?) -> Unit) {
        jumpAction = onNavigate
    }

    fun getContentTable(): List<Link> {
        return ebookEngine.getContentTable(openedBook?.contentTable ?: "")
    }

    override fun savedLocator(): Locator? {
        if (openedBook?.lastPage.isNullOrBlank()) return null
        return Locator.fromJSON(JSONObject(openedBook?.lastPage))
    }

    override fun onCenterClicked() {
        openedBookState.update { it.copy(isOverlayVisible = !it.isOverlayVisible) }
    }

    fun onCloseBook() {
        readerState.update { ReaderState.OpenBook() }
        viewModelScope.launch(Dispatchers.IO) {
            if (openedBook != null) bookInteractor.saveBookAtStore(openedBook!!.intoModel())
            openedBook = null
            readerState.update { ReaderState.ShowBookShelf(emptyList()) }
        }
        jumpAction = { _, _ -> }
    }

    fun syncBooks() {
        isAppBarVisible.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val books = bookInteractor.getBooksFromStore().map { it.intoModel() }
            readerState.update { ReaderState.ShowBookShelf(books = books) }
        }
    }

    fun importBook(uri: Uri) {
        isAppBarVisible.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val book = ebookEngine.readBookMetadata(uri)
            bookInteractor.saveBookAtStore(bookModel = book.intoModel())
            syncBooks()
        }
    }

    fun addBookMark() {
        openedBook?.let { book ->
            openedBook = book.copy(bookMarks = book.bookMarks + book.lastPage)
            openedBookState.update { it.copy(bookmarks = getBookMarks()) }
        }
    }

    fun getBookMarks(): List<Locator> {
        return ebookEngine.getBookmarks(openedBook?.bookMarks ?: emptyList())
    }

    fun openBook(bookOnShelfModel: BookOnShelfModel) {
        openedBook = bookOnShelfModel
        isAppBarVisible.value = false
        openedBookState.update {
            it.copy(
                contentTable = getContentTable(),
                bookmarks = getBookMarks()
            )
        }
        viewModelScope.launch {
            navigationEffects.emit(AppRoutes.BookReader)
        }
    }

    fun openDrawer() {
        openedBookState.update { it.copy(isDrawerOpened = !it.isDrawerOpened) }
    }
}