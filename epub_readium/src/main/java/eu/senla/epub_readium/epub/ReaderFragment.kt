package eu.senla.epub_readium.epub

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import eu.senla.epub_readium.R
import kotlinx.coroutines.launch
import org.readium.r2.navigator.VisualNavigator
import org.readium.r2.navigator.epub.EpubNavigatorFactory
import org.readium.r2.navigator.epub.EpubNavigatorFragment
import org.readium.r2.navigator.epub.EpubPreferences
import org.readium.r2.navigator.input.InputListener
import org.readium.r2.navigator.input.TapEvent
import org.readium.r2.shared.ExperimentalReadiumApi
import org.readium.r2.shared.publication.Publication
import org.readium.r2.shared.publication.services.isRestricted
import org.readium.r2.shared.publication.services.protectionError
import org.readium.r2.shared.util.getOrElse
import org.readium.r2.shared.util.mediatype.MediaType
import org.readium.r2.shared.util.toAbsoluteUrl

private const val NAVIGATOR_TAG = "epub-navigator"

class ReaderFragment : Fragment(R.layout.fragment_reader), VisualNavigator.Listener {

    companion object {
        const val ARG_URI = "arg_uri"

    }

    private lateinit var readium: ReadiumEngine
    private var publication: Publication? = null
    private var epubNavigatorFragment: EpubNavigatorFragment? = null

    var readerController: ReaderController? = null

    override fun onDetach() {
        super.onDetach()
        readerController = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        childFragmentManager.fragmentFactory = EpubNavigatorFragment.createDummyFactory()
        super.onCreate(savedInstanceState)
        childFragmentManager.findFragmentByTag(NAVIGATOR_TAG)?.let {
            childFragmentManager.beginTransaction().remove(it).commitNow()
        }
        val window = requireActivity().window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        readium = ReadiumEngine(requireContext())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (childFragmentManager.findFragmentByTag(NAVIGATOR_TAG) != null) return

        viewLifecycleOwner.lifecycleScope.launch {
            openBook()
        }
    }

    @OptIn(ExperimentalReadiumApi::class)
    private suspend fun openBook() {
        val uri = requireArguments().getString(ARG_URI)?.let(Uri::parse) ?: error("Missing uri")

        val asset = readium.assetRetriever.retrieve(uri.toAbsoluteUrl()!!, MediaType.EPUB)
            .getOrElse { error ->
                throw IllegalStateException("Asset retrieve failed: $error")
            }

        val publication =
            readium.publicationOpener.open(asset, allowUserInteraction = true).getOrElse { error ->
                throw IllegalStateException("Publication open failed: $error")
            }

        if (publication.isRestricted) {
            throw IllegalStateException(
                publication.protectionError?.toString() ?: "Publication is restricted"
            )
        }

        this.publication = publication

        val navigatorFactory = EpubNavigatorFactory(publication)

        childFragmentManager.fragmentFactory = navigatorFactory.createFragmentFactory(
            initialPreferences = EpubPreferences(
                scroll = false
            ),
            initialLocator = readerController?.savedLocator(),
            listener = null,
            configuration = EpubNavigatorFragment.Configuration()
        )

        childFragmentManager.findFragmentByTag(NAVIGATOR_TAG)?.apply {
            childFragmentManager.beginTransaction().remove(this).commitNow()
        }

        childFragmentManager.beginTransaction().replace(
            R.id.readerHost, EpubNavigatorFragment::class.java, Bundle(), NAVIGATOR_TAG
        ).commitNow()

        epubNavigatorFragment =
            childFragmentManager.findFragmentByTag(NAVIGATOR_TAG) as EpubNavigatorFragment

        readerController?.onNavigate { link, locator ->
            if (link != null)
                epubNavigatorFragment!!.go(link = link, true)
            if (locator != null)
                epubNavigatorFragment!!.go(locator = locator, true)
        }

        epubNavigatorFragment!!.addInputListener(object : InputListener {
            override fun onTap(event: TapEvent): Boolean {
                val isCenterTap = isCenterTap(event.point.x, width = view?.width ?: 0)
                return if (isCenterTap) {
                    readerController?.onCenterClicked()
                    true
                } else {
                    false
                }
            }
        })

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                epubNavigatorFragment!!.currentLocator.collect { locator ->
                    readerController?.saveLocation(locator)
                }
            }
        }
    }

    fun isCenterTap(
        x: Float,
        width: Int,
        centerRatio: Float = 0.5f
    ): Boolean {
        val side = (1f - centerRatio) / 2f
        val leftBound = width * side
        val rightBound = width * (1f - side)
        return x in leftBound..rightBound
    }

    override fun onDestroyView() {
        super.onDestroyView()
        epubNavigatorFragment = null
        publication?.close()
    }
}