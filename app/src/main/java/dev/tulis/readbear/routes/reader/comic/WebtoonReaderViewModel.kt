package dev.tulis.readbear.routes.reader.comic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.db.entities.comics.ComicDao
import dev.tulis.readbear.db.entities.comics.pages.ComicPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipFile
import javax.inject.Inject

@HiltViewModel
class WebtoonReaderViewModel @Inject constructor (
    private val comicDao: ComicDao,
    private val filesDir: File
) : ViewModel() {
    var zipFile: ZipFile? = null

    override fun onCleared() {
        super.onCleared()
        zipFile?.close()
    }

    var panels by mutableStateOf<List<ComicPage>>(emptyList())
        private set

    suspend fun getPanels(book: Book, comicId: Long) {
        val comicWithPages = comicDao.getComicWithPages(comicId)

        // This is important, don't remove it future me!
        zipFile = withContext(Dispatchers.IO) {
            ZipFile(
                filesDir
                    .resolve(book.path)
                    .resolve("book.cbz")
            )
        }

        panels = comicWithPages.panels
    }
}
