package dev.tulis.readbear.routes.reader.pdf

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import dev.nucleusframework.pdfium.PdfPage
import dev.nucleusframework.pdfium.PdfReaderState
import dev.tulis.readbear.routes.reader.common.ReaderState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun LazyReader(
    reader: PdfReaderState,
    readerState: ReaderState,
    pdfState: PdfState
) {
    // This check WAS relevant when switching from spread to continuous, TODO()
    // but it has been rewritten. This is still a bug tho

    //    LaunchedEffect(Unit) {
    //        if (bookmark.page < book.progress) bookmark.page = book.progress
    //        viewModel.updateBookmark(bookmark)
    //    }

    val listState = rememberLazyListState(
        readerState.progress,
        readerState.additionalProgress ?: 0
    )

    val scope = rememberCoroutineScope()

    LaunchedEffect(listState) {
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            )
        }
            .distinctUntilChanged()
            .collect { (index, offset, lastElement) ->
                readerState.updateProgress(readerState, index, offset,
                    (lastElement ?: 0) >= readerState.totalProgress - 1
                )
            }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
    ) {
        items(pdfState.count) { page ->
            PdfPage(
                state = reader,
                pageIndex = page,
                onLinkClick = {
                    if (it.destPageIndex != -1) {
                        scope.launch {
                            listState.animateScrollToItem(it.destPageIndex)
                        }

                        true
                    } else {
                        false
                    }
                },
                selectableText = true
            )
        }
    }
}