package eu.senla.epub_readium.epub

import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.Locator

interface ReaderController {

    fun saveLocation(location: Locator)

    fun onNavigate(onNavigate: (Link?, Locator?) -> Unit)

    fun savedLocator(): Locator?

    fun onCenterClicked()
}