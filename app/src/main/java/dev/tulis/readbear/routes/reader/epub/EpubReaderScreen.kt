package dev.tulis.readbear.routes.reader.epub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import dev.tulis.readbear.R
import dev.tulis.readbear.db.Settings
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.routes.reader.common.ReaderState
import dev.tulis.readbear.routes.reader.common.ReaderViewModel
import java.io.FileInputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpubReaderScreen(
    readerViewModel: ReaderViewModel,
    readerState: ReaderState,
    book: Book
) {
    val context = LocalContext.current
    val settingsFlow by Settings.getSettings(context).collectAsState(null)
    val settings = settingsFlow ?: return


    val booksDir = LocalContext.current.filesDir.resolve("books")


    val epubState = rememberEpubReaderState(
        page = book.progress,
        pagePercentage = -(book.additionalProgress ?: 0) / 100f // TODO() this is old and I need to rewrite this, but not now tho
    )

    LaunchedEffect(Unit) {
        epubState.load(FileInputStream(booksDir.resolve(book.path).resolve("book.epub")))
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LaunchedEffect(epubState.currentPage, epubState.currentPercentage) {
            readerState.updateProgress(
                readerState,
                epubState.currentPage,
                -(epubState.currentPercentage * 100).toInt(),
                epubState.currentPage >= readerState.totalProgress - 1
            )
        }

        EpubPageReader(
            epubState,
            onTap = {
                readerState.topBarVisible = !readerState.topBarVisible
            }
        )

        AnimatedVisibility(
            modifier = Modifier.align(Alignment.BottomCenter),
            visible = readerState.topBarVisible,
            enter = slideInVertically(
                initialOffsetY = { it }
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it }
            ) + fadeOut()
        ) {
            BottomAppBar(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.chapter_x, epubState.currentPage+1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = {
                            epubState.previousPage()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.previous_chapter))
                        }

                        IconButton(onClick = {
                            if(epubState.currentPage != readerState.totalProgress - 1) epubState.nextPage()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.next_chapter))
                        }
                    }
                }
            }
        }
    }
}