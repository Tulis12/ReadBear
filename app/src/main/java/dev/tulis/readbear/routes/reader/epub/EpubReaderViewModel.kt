package dev.tulis.readbear.routes.reader.epub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.db.entities.books.BookRepository
import dev.tulis.readbear.db.entities.epubs.EpubDao
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EpubReaderViewModel @Inject constructor (
    private val epubDao: EpubDao,
    private val bookRepository: BookRepository
) : ViewModel() {
    fun updateBook(book: Book) {
        viewModelScope.launch {
            bookRepository.updateBook(book)
        }
    }

    suspend fun getBook(bookId: Long): Book {
        return bookRepository.getBook(bookId)
    }
}
