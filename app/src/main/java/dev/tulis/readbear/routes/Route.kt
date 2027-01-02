package dev.tulis.readbear.routes

import kotlinx.serialization.Serializable
@Serializable
sealed interface Route {

    @Serializable
    data object Menu : Route

    @Serializable
    data object Settings : Route


    @Serializable
    data class Reader(
        val bookId: Long,
        val progress: Int? = null
    ) : Route


    @Serializable
    data class BookDetails(
        val bookId: Long
    ) : Route

    @Serializable
    data class EditBookDetails(
        val bookId: Long
    ) : Route


    @Serializable
    data class FolderDetails(
        val folderId: Long
    ) : Route

    @Serializable
    data class EditFolderDetails(
        val folderId: Long
    ) : Route
}