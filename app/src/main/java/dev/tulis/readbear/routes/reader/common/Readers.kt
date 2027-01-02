package dev.tulis.readbear.routes.reader.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import dev.tulis.readbear.db.Settings
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.db.entities.books.BookType
import dev.tulis.readbear.routes.reader.comic.ComicReaderScreen
import dev.tulis.readbear.routes.reader.epub.EpubReaderScreen
import dev.tulis.readbear.routes.reader.pdf.PdfReaderScreen
import dev.tulis.readbear.settings.BottomSettingsSheetTab
import dev.tulis.readbear.settings.PdfSettingsContext
import dev.tulis.readbear.utils.readingClock

@Composable
fun Readers(
    viewModel: ReaderViewModel = hiltViewModel(),
    bookId: Long,
    openAtProgress: Int? = null,
    returnToMenu: () -> Unit
) {
    val flowBook: Book? by viewModel.getBookFlow(bookId).collectAsState(null)
    val book = flowBook ?: return

    val clock = readingClock(book)

    val settingsFlow by Settings.getSettings(LocalContext.current).collectAsState(null)
    val settings = settingsFlow ?: return

    val disableProgress = openAtProgress != null

    val readerState = rememberReaderState(
        openAtProgress ?: book.progress,
        book.additionalProgress,
        book.totalProgress
    ) { progress, additionalProgress, end ->
        topBarVisible = false
        clock()

        if(finished || disableProgress) return@rememberReaderState

        if(end) {
            finished = true

            book.progress = 0
            book.additionalProgress = if(book.additionalProgress == null) null else 0

            book.readAlready++
            viewModel.updateBook(book)
            return@rememberReaderState
        }

        if (!settings.allowReversingProgress) {
            if (book.progress > progress) return@rememberReaderState

            val additionalBookProgress = book.additionalProgress

            if (
                book.progress == progress &&
                (additionalProgress == null || additionalBookProgress == null || additionalBookProgress > additionalProgress)
            ) return@rememberReaderState
        }

        book.progress = progress
        additionalProgress?.let {
            book.additionalProgress = it
        }

        viewModel.updateBook(book)
    }

    when(book.type) {
        BookType.Comic -> {
            ReaderScreen(
                book = book,
                returnToMenu = returnToMenu,
                readerState = readerState,
                content = { viewModel, readerState, book ->
                    ComicReaderScreen(readerViewModel = viewModel, readerState = readerState, book = book)
                },
                settingsOptions = SettingsOptions(BottomSettingsSheetTab.COMIC)
            )
        }

        BookType.Pdf -> {
            ReaderScreen(
                book = book,
                returnToMenu = returnToMenu,
                readerState = readerState,
                content = ::PdfReaderScreen,
                settingsOptions = SettingsOptions(
                    BottomSettingsSheetTab.PDF, PdfSettingsContext(book.id)
                )
            )
        }

        BookType.Epub -> {
            ReaderScreen(
                book = book,
                returnToMenu = returnToMenu,
                readerState = readerState,
                content = ::EpubReaderScreen,
                ignoreTapAndHandleYourself = true
            )
        }
    }
}