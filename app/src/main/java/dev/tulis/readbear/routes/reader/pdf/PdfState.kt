package dev.tulis.readbear.routes.reader.pdf

import androidx.compose.runtime.Stable
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.db.entities.pdfs.Pdf
import dev.tulis.readbear.settings.PdfReadingLayout

@Stable
data class PdfState(
    val book: Book,
    val pdf: Pdf,
    val readingLayout: PdfReadingLayout,
    val count: Int,
    val splitPages: Boolean,
)