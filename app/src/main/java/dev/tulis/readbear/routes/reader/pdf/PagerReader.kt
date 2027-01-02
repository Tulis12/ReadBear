package dev.tulis.readbear.routes.reader.pdf

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import dev.nucleusframework.pdfium.PdfPage
import dev.nucleusframework.pdfium.PdfReaderState
import dev.tulis.readbear.routes.reader.common.ReaderState
import dev.tulis.readbear.settings.PdfReadingLayout
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.ceil

@Composable
fun PagerReader(
    reader: PdfReaderState,
    readerState: ReaderState,
    pdfState: PdfState
) {
    val count = remember(pdfState.count, pdfState.readingLayout, pdfState.splitPages) {
        var result = pdfState.count

        if (pdfState.readingLayout == PdfReadingLayout.SPREAD) {
            result = ceil(result / 2f).toInt()
        }

        if (pdfState.splitPages) {
            result *= 2
        }

        result
    }

    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = readerState.progress,
        pageCount = { count }
    )

    LaunchedEffect(pagerState.settledPage, count) {
        snapshotFlow {
            pagerState.settledPage to count
        }
            .distinctUntilChanged()
            .collect { (settledPage, count) ->
                if(count == 0) return@collect

                readerState.updateProgress(
                    readerState,
                    settledPage,
                    null,
                    settledPage >= count - 1
                )
            }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
    ) { page ->
        when (pdfState.readingLayout) {
            PdfReadingLayout.PAGED -> {

                if (pdfState.splitPages) {
                    if (page % 2 == 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clipToBounds()
                        ) {
                            PdfPage(
                                state = reader,
                                selectableText = true,
                                pageIndex = page / 2,
                                onLinkClick = {
                                    if (it.destPageIndex != -1) {
                                        scope.launch {
                                            pagerState.animateScrollToPage(it.destPageIndex * 2)
                                        }

                                        true
                                    } else {
                                        false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .graphicsLayer {
                                        scaleX = 2f
                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                    }
                                    .graphicsLayer {
                                        scaleY = 2f
                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                    }
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clipToBounds()
                        ) {
                            PdfPage(
                                state = reader,
                                selectableText = true,
                                pageIndex = page / 2,
                                onLinkClick = {
                                    if (it.destPageIndex != -1) {
                                        scope.launch {
                                            pagerState.animateScrollToPage(it.destPageIndex * 2)
                                        }

                                        true
                                    } else {
                                        false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .graphicsLayer {
                                        scaleX = 2f
                                        scaleY = 2f
                                        transformOrigin =
                                            TransformOrigin(0.5f, 0.5f)
                                        translationX = -size.width / 2f
                                    }
                            )
                        }
                    }
                } else {
                    PdfPage(
                        state = reader,
                        pageIndex = page,
                        selectableText = true,
                        onLinkClick = {
                            if (it.destPageIndex != -1) {
                                scope.launch {
                                    pagerState.animateScrollToPage(it.destPageIndex)
                                }

                                true
                            } else {
                                false
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }

            PdfReadingLayout.SPREAD -> {
                val goTo: (Int) -> Unit = {
                    scope.launch {
                        pagerState.animateScrollToPage(it / 2)
                    }
                }

                Row {
                    PdfPage(
                        state = reader,
                        pageIndex = page * 2,
                        modifier = Modifier.weight(1f),
                        selectableText = true
                    )

                    PdfPage(
                        state = reader,
                        pageIndex = page * 2 + 1,
                        modifier = Modifier.weight(1f),
                        onLinkClick = {
                            if (it.destPageIndex != -1) {
                                goTo(it.destPageIndex)

                                true
                            } else {
                                false
                            }
                        },
                        selectableText = true
                    )
                }
            }

            PdfReadingLayout.CONTINUOUS -> error("Impossible.")
        }
    }
}