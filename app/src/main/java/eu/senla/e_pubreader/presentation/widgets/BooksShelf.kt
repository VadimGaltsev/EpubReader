package eu.senla.e_pubreader.presentation.widgets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import eu.senla.e_pubreader.presentation.state.ReaderState
import eu.senla.e_pubreader.presentation.viewmodels.ReaderViewModel
import eu.senla.e_pubreader.ui.compose.appViewModel
import eu.senla.e_pubreader.ui.navigation.AppRoutes
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun BookShelf(navigator: NavHostController) {
    val readerViewModel = appViewModel<ReaderViewModel>()

    val state = readerViewModel.readerState.collectAsState()
    val navigationEffect = readerViewModel.navigationEffects

    LaunchedEffect(Unit) {
        navigationEffect.distinctUntilChanged().collect {
            when(it) {
                AppRoutes.BookShelf -> navigator.navigate(it)
                AppRoutes.BookReader -> navigator.navigate(it)
            }
        }
    }
    Box(modifier = Modifier.padding(16.dp)) {
        when (state.value) {
            ReaderState.Error -> ShowError()
            is ReaderState.ShowBookShelf -> BookShelfWidget(state.value as ReaderState.ShowBookShelf)
            else -> {}
        }
    }
}

@Composable
fun BookShelfWidget(readerState: ReaderState.ShowBookShelf) {
    val viewModel = appViewModel<ReaderViewModel>()
    LaunchedEffect(viewModel) {
        viewModel.syncBooks()
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(viewModel::importBook)
    }
    val coverColor = remember { Color.Gray.copy(alpha = 0.5f) }

    val booksState = remember(readerState) { readerState.books.toMutableStateList() }
    LazyVerticalGrid(columns = GridCells.Adaptive(100.dp), modifier = Modifier.fillMaxSize()) {
        items(booksState) {
            Column(
                verticalArrangement = Arrangement.Top,
                modifier = Modifier
                    .height(170.dp)
                    .width(100.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp, 140.dp)
                        .background(coverColor)
                        .clickable(onClick = {
                            viewModel.openBook(it)
                        }),
                    contentAlignment = Alignment.Center
                ) {
                    this@Column.AnimatedVisibility(it.cover != null) {
                        Image(
                            it.cover!!.asImageBitmap(),
                            modifier = Modifier.size(100.dp, 140.dp),
                            contentDescription = "Cover"
                        )
                    }
                }
                Text(
                    modifier = Modifier.width(100.dp),
                    text = it.name,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 12.sp),
                    maxLines = 3,
                    softWrap = true
                )
            }
        }
        item {
            Column(
                verticalArrangement = Arrangement.Top,
                modifier = Modifier
                    .height(170.dp)
                    .width(100.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp, 140.dp)
                        .background(coverColor)
                        .clickable(onClick = {
                            launcher.launch(arrayOf("application/epub+zip"))
                        }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add book")
                }
                Text(
                    modifier = Modifier.width(100.dp),
                    text = "Add new book",
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    autoSize = TextAutoSize.StepBased(minFontSize = 8.sp),
                    maxLines = 3,
                    softWrap = true
                )
            }
        }
    }
}

@Composable
fun ShowError() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Error during app work")
    }
}