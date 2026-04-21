package eu.senla.e_pubreader.ui.compose

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel


val LocalViewModelFactory = staticCompositionLocalOf<ViewModelProvider.Factory> {
    error("Could not find ViewModelProvider.Factory, are you sure added it?")
}

@Composable
inline fun <reified VM : ViewModel> appViewModel() =
    viewModel<VM>(
        factory = LocalViewModelFactory.current,
        viewModelStoreOwner = LocalActivity.current as ViewModelStoreOwner
    )