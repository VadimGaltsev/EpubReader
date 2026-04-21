package eu.senla.e_pubreader.presentation.widgets

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.compose.AndroidFragment
import androidx.navigation.NavHostController
import eu.senla.e_pubreader.presentation.state.ReaderState
import eu.senla.e_pubreader.presentation.viewmodels.ReaderViewModel
import eu.senla.e_pubreader.ui.compose.appViewModel
import eu.senla.epub_readium.epub.ReaderFragment
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.Locator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EPubWidget(navigator: NavHostController) {
    val readerViewModel = appViewModel<ReaderViewModel>()
    val readerState = readerViewModel.openedBookState.collectAsState()
    BackHandler {
        readerViewModel.onCloseBook()
        navigator.popBackStack()
    }
    when (readerState.value) {
        is ReaderState.OpenBook -> Reader(
            navigator = navigator,
            readerState = readerState.value,
            isDrawerOpened = { readerState.value.isDrawerOpened },
            isOverlayVisible = { readerState.value.isOverlayVisible }
        )
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Reader(
    navigator: NavHostController,
    readerState: ReaderState.OpenBook,
    isOverlayVisible: () -> Boolean,
    isDrawerOpened: () -> Boolean
) {
    val readerViewModel = appViewModel<ReaderViewModel>()
    val openedBook = remember(readerViewModel) { readerViewModel.openedBook } ?: return

    Box(modifier = Modifier.fillMaxSize()) {
        val drawerState = rememberDrawerState(DrawerValue.Closed)

        LaunchedEffect(readerState) {
            if (isDrawerOpened() && isOverlayVisible()) drawerState.open() else drawerState.close()
        }

        ModalNavigationDrawer(
            gesturesEnabled = isOverlayVisible(),
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Text(openedBook.name, modifier = Modifier.padding(16.dp))
                    val links = readerState.contentTable
                    val bookmarks = readerState.bookmarks
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            Text("Bookmarks")
                            HorizontalDivider()
                        }

                        items(bookmarks) {
                            BookmarkItem(it)
                        }
                        item {
                            Text("Content")
                            HorizontalDivider()
                        }

                        items(links) {
                            NavigationItem(it)
                        }
                    }
                }
            }
        ) {
            AndroidFragment<ReaderFragment>(
                modifier = Modifier.fillMaxSize(),
                arguments = Bundle().apply { putString(ReaderFragment.ARG_URI, openedBook.path) }
            ) {
                it.readerController = readerViewModel
            }
            AnimatedVisibility(isOverlayVisible()) {
                TopAppBar(
                    windowInsets = WindowInsets(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp), title = {},
                    navigationIcon = {
                        IconButton(onClick = { readerViewModel.openDrawer() }) {
                            Icon(Icons.Default.Menu, contentDescription = "")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            readerViewModel.addBookMark()
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "bookmark")
                        }
                        IconButton(onClick = {
                            readerViewModel.onCloseBook()
                            navigator.popBackStack()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "close")
                        }
                    })
            }
        }
    }
}

@Composable
fun BookmarkItem(locator: Locator) {
    val viewModel = appViewModel<ReaderViewModel>()
    NavigationDrawerItem(
        label = { Text(text = locator.title ?: "Unknown bookmark") },
        selected = false,
        onClick = { viewModel.jumpAction(null, locator) }
    )
}

@Composable
fun NavigationItem(link: Link) {
    val viewModel = appViewModel<ReaderViewModel>()
    NavigationDrawerItem(
        label = { Text(text = link.title ?: "Unknown chapter") },
        selected = false,
        onClick = { viewModel.jumpAction(link, null) }
    )
}
