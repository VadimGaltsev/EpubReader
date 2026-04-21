package eu.senla.e_pubreader.ui.navigation

import kotlinx.serialization.Serializable

interface AppRoutes {

    @Serializable
    object BookShelf : AppRoutes

    @Serializable
    object BookReader : AppRoutes
}