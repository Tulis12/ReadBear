package dev.tulis.readbear

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.routes.Route
import dev.tulis.readbear.routes.edit.EditBookDetails
import dev.tulis.readbear.routes.info.BookDetails
import dev.tulis.readbear.routes.menu.Menu
import dev.tulis.readbear.routes.reader.common.Readers
import dev.tulis.readbear.routes.reader.epub.CreateEpubCover
import java.io.FileInputStream
import java.util.UUID

var renderEpubCover: Book? by mutableStateOf(null)

@Composable
fun App(
    viewModel: AppViewModel
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val renderEpubCoverCopy = renderEpubCover
    if(renderEpubCoverCopy != null) {
        RenderEpubCover(renderEpubCoverCopy)
    }

    fun goBack() {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Route.Menu
    ) {
        composable<Route.Menu> {
            Menu(
                appViewModel = viewModel,
                onOpenBook = {
                    navController.navigate(Route.Reader(it))
                },
                onEditBook = {
                    navController.navigate(Route.EditBookDetails(it))
                },
                onBookDetails = {
                    navController.navigate(Route.BookDetails(it))
                },

                onEditFolder = {
                    navController.navigate(Route.EditFolderDetails(it))
                },
                onFolderDetails = {
                    navController.navigate(Route.FolderDetails(it))
                },
                onOpenBookOnProgress = { bookId, progress ->
                    navController.navigate(Route.Reader(bookId, progress))
                }
            )
        }

        composable<Route.Reader> { entry ->
            val args = entry.toRoute<Route.Reader>()

            Readers(
                bookId = args.bookId,
                openAtProgress = args.progress,
                returnToMenu = ::goBack
            )
        }


        composable<Route.BookDetails> { entry ->
            val args = entry.toRoute<Route.BookDetails>()

            BookDetails(bookId = args.bookId, returnToMenu = ::goBack)
        }

        composable<Route.EditBookDetails> { entry ->
            val args = entry.toRoute<Route.EditBookDetails>()

            EditBookDetails(bookId = args.bookId, onPopBack = ::goBack)
        }



        composable<Route.FolderDetails> { entry ->
            val args = entry.toRoute<Route.FolderDetails>()

            TODO()
//            BookDetails(bookId = args.bookId, returnToMenu = ::goBack)
        }

        composable<Route.EditFolderDetails> { entry ->
            val args = entry.toRoute<Route.EditFolderDetails>()

            TODO()
//            EditBookDetails(bookId = args.bookId, onPopBack = ::goBack)
        }
    }
}

@Composable
fun RenderEpubCover(
    book: Book,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val booksDir = context.filesDir.resolve("books")

    val bookDir = booksDir.resolve(book.path)

    val cover = "cover_${UUID.randomUUID()}.jpeg"
    val coverFile = bookDir.resolve(cover)

    val reader = nl.siegmann.epublib.epub.EpubReader()

    val input = FileInputStream(bookDir.resolve("book.epub"))
    val bookEpub = reader.readEpub(input)

    val spine = bookEpub.spine

    spine.spineReferences[0].let { element ->
        val resource = element.resource

        val xhtml = resource.inputStream
            .bufferedReader()
            .readText()

        CreateEpubCover(xhtml, bookEpub.resources, coverFile, onFinish = {
            renderEpubCover = null
            viewModel.updateBookCover(book.id, cover)
        })
    }
}