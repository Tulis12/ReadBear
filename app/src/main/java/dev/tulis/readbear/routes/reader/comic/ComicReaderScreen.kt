package dev.tulis.readbear.routes.reader.comic

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import dev.tulis.readbear.db.Settings
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.routes.reader.common.ReaderState
import dev.tulis.readbear.routes.reader.common.ReaderViewModel
import dev.tulis.readbear.settings.ComicReadingLayout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicReaderScreen(
    viewModel: WebtoonReaderViewModel = hiltViewModel(),
    readerViewModel: ReaderViewModel,
    readerState: ReaderState,
    book: Book
) {
    val context = LocalContext.current
    val settings = Settings.getSettings(context).collectAsState(null).value ?: return

    val flowComic by readerViewModel
        .getComicByBookId(book.id)
        .collectAsState(null)

    val comic = flowComic ?: return

    LaunchedEffect(comic.id, book) {
        viewModel.getPanels(book, comic.id) // this is potentially really bad in case of memory if there are gazillion panels TODO()
    }

    if(settings.comicReadingLayout == ComicReadingLayout.CONTINUOUS) {
        LazyReader(viewModel, readerState)
        return
    }

    PagerReader(viewModel, readerState)
}