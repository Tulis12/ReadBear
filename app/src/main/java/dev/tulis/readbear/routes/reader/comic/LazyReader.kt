package dev.tulis.readbear.routes.reader.comic

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import dev.tulis.readbear.routes.reader.common.ReaderState
import dev.tulis.readbear.utils.zip.ZipImage
import dev.tulis.readbear.utils.zip.ZipImageFetcher
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun LazyReader(
    viewModel: WebtoonReaderViewModel,
    readerState: ReaderState
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        listState.scrollToItem(
            index = readerState.progress,
            scrollOffset = readerState.additionalProgress ?: 0
        )
    }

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

    val imageLoader = ImageLoader.Builder(context)
        .components {
            add(ZipImageFetcher.Factory())
        }
        .build()

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
    ) {
        items(viewModel.panels) { page ->
            val panel = remember(page.path) {
                ZipImage(
                    zipFile = viewModel.zipFile!!,
                    path = page.path
                )
            }

            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(panel)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(page.width.toFloat() / page.height.toFloat()),
                imageLoader = imageLoader,
                contentScale = ContentScale.FillWidth
            )
        }
    }
}