package eu.senla.e_pubreader

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import eu.senla.e_pubreader.di.components.DaggerActivityComponent
import eu.senla.e_pubreader.presentation.widgets.BookShelf
import eu.senla.e_pubreader.presentation.widgets.EPubWidget
import eu.senla.e_pubreader.presentation.widgets.ReaderTopAppBar
import eu.senla.e_pubreader.ui.compose.LocalViewModelFactory
import eu.senla.e_pubreader.ui.navigation.AppRoutes
import eu.senla.e_pubreader.ui.theme.EpubReaderTheme
import javax.inject.Inject


class MainActivity : AppCompatActivity() {

    @set:Inject
    var viewModelFactory: ViewModelProvider.Factory? = null

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DaggerActivityComponent.builder().bindContext(applicationContext)
            .build().inject(this)

        enableEdgeToEdge()
        setContent {

            EpubReaderTheme {
                CompositionLocalProvider(LocalViewModelFactory provides viewModelFactory!!) {
                    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
                        ReaderTopAppBar()
                    }) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            val navigator = rememberNavController()

                            NavHost(navigator, startDestination = AppRoutes.BookShelf) {
                                composable<AppRoutes.BookShelf> {
                                    BookShelf(navigator)
                                }
                                composable<AppRoutes.BookReader> {
                                    EPubWidget(navigator)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EpubReaderTheme {
        Greeting("Android")
    }
}