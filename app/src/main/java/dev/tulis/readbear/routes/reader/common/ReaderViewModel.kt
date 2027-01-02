package dev.tulis.readbear.routes.reader.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.db.entities.books.BookRepository
import dev.tulis.readbear.db.entities.comics.Comic
import dev.tulis.readbear.db.entities.comics.ComicDao
import dev.tulis.readbear.db.entities.pdfs.Pdf
import dev.tulis.readbear.db.entities.pdfs.PdfDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor (
    private val pdfDao: PdfDao,
    private val bookRepository: BookRepository,
    private val comicDao: ComicDao,
    private val filesDir: File
) : ViewModel() {
    fun getBookFlow(bookId: Long): Flow<Book> {
        return bookRepository.getBookFlow(bookId)
    }

    fun updateBook(book: Book) {
        viewModelScope.launch {
            bookRepository.updateBook(book)
        }
    }

    suspend fun getBook(bookId: Long): Book {
        return bookRepository.getBook(bookId)
    }

    fun getPdfByBookId(bookId: Long): Flow<Pdf> {
        return pdfDao.getFlowPdfByBookId(bookId)
    }

    fun getComicByBookId(bookId: Long): Flow<Comic> {
        return comicDao.getFlowComicByBookId(bookId)
    }
}
