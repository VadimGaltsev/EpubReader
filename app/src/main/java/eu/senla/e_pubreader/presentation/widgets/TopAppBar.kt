package eu.senla.e_pubreader.presentation.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import eu.senla.e_pubreader.presentation.viewmodels.ReaderViewModel
import eu.senla.e_pubreader.ui.compose.appViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderTopAppBar() {
    val viewModel = appViewModel<ReaderViewModel>()
    AnimatedVisibility(viewModel.isAppBarVisible.value) {
        TopAppBar(title = {
            Text("Senla Epub Reader")
        })
    }

}