package dev.tulis.readbear.routes.reader.pdf

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import dev.nucleusframework.pdfium.rememberPdfReaderState
import dev.tulis.readbear.db.Settings
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.routes.reader.common.ReaderState
import dev.tulis.readbear.routes.reader.common.ReaderViewModel
import dev.tulis.readbear.settings.PdfReadingLayout
import kotlin.time.Clock

@Composable
fun PdfReaderScreen(
    viewModel: ReaderViewModel,
    readerState: ReaderState,
    book: Book
) {
    val context = LocalContext.current
    val booksDir = LocalContext.current.filesDir.resolve("books")

    val settingsFlow by Settings.getSettings(context).collectAsState(null)
    val settings = settingsFlow ?: return

    val reader = rememberPdfReaderState()

    val flowPdf by viewModel
        .getPdfByBookId(book.id)
        .collectAsState(null)

    val pdf = flowPdf ?: return // TODO() loading state

    LaunchedEffect(Unit) {
        reader.open(booksDir.resolve(book.path).resolve("book.pdf").readBytes())

        book.lastReadAt = Clock.System.now()
        viewModel.updateBook(book)
    }

    val splitPages = pdf.splitPages
    val readingLayout = if(splitPages) {
        PdfReadingLayout.PAGED
    } else {
        settings.pdfReadingLayout
    }

    val pdfState = PdfState(
        book = book,
        pdf = pdf,
        readingLayout = readingLayout,
        count = reader.pageCount,
        splitPages = splitPages
    )

    if (readingLayout == PdfReadingLayout.PAGED || readingLayout == PdfReadingLayout.SPREAD) {
        PagerReader(reader, readerState, pdfState)
        return
    }

    LazyReader(reader, readerState, pdfState)
}