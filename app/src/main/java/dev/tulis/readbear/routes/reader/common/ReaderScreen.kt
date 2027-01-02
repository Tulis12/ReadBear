package dev.tulis.readbear.routes.reader.common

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
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.tulis.readbear.R
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.routes.menu.snippets.utils.snippetScreenshooter
import dev.tulis.readbear.settings.AdditionalSettingsContext
import dev.tulis.readbear.settings.BottomSettingsSheet
import dev.tulis.readbear.settings.BottomSettingsSheetTab
import dev.tulis.readbear.utils.LongText
import dev.tulis.readbear.utils.NavigationBars
import dev.tulis.readbear.utils.extensions.zoomableWithTap
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.launch
import me.saket.telephoto.zoomable.rememberZoomableState
import kotlin.time.Clock

data class SettingsOptions(
    val settingsSheetTab: BottomSettingsSheetTab,
    val additionalSettingsContext: AdditionalSettingsContext? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    viewModel: ReaderViewModel = hiltViewModel(),
    book: Book,
    settingsOptions: SettingsOptions? = null,
    ignoreTapAndHandleYourself: Boolean? = null,
    readerState: ReaderState,
    returnToMenu: () -> Unit,
    content: @Composable (ReaderViewModel, ReaderState, Book) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden
    )

    val scope = rememberCoroutineScope()
    val zoomableState = rememberZoomableState()
    NavigationBars(readerState.topBarVisible)

    LaunchedEffect(Unit) {
        book.lastReadAt = Clock.System.now()
        viewModel.updateBook(book)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        val screenshot = snippetScreenshooter(
            book = book,
            progress = readerState.progress
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if(ignoreTapAndHandleYourself == null || !ignoreTapAndHandleYourself) {
                            Modifier.zoomableWithTap(
                                zoomableState
                            ) {
                                readerState.topBarVisible = !readerState.topBarVisible
                            }
                        } else Modifier
                    )
            ) {
                content(viewModel, readerState, book)
            }
        }

        AnimatedVisibility(
            visible = readerState.topBarVisible,
            enter = slideInVertically(
                initialOffsetY = { -it }
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { -it }
            ) + fadeOut()
        ) {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = returnToMenu) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, stringResource(R.string.go_back))
                    }
                },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            16.dp,
                            Alignment.CenterHorizontally
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LongText(book.title, modifier = Modifier.padding(4.dp))
                    }
                },
                actions = {
                    settingsOptions?.let {
                        IconButton(onClick = {
                            showSheet = true

                            scope.launch {
                                repeat(5) { awaitFrame() }
                                sheetState.show()
                            }
                        }) {
                            Icon(
                                Icons.Default.Settings,
                                stringResource(R.string.settings)
                            )
                        }
                    }

                    IconButton(onClick = {
                        screenshot()
                    }) {
                        Icon(
                            Icons.Default.PhotoSizeSelectLarge,
                            stringResource(R.string.quote)
                        )
                    }
                }
            )
        }


        settingsOptions?.let {
            if (showSheet) {
                BottomSettingsSheet(
                    defaultTabOpen = it.settingsSheetTab,
                    additionalContext = it.additionalSettingsContext,
                    sheetState = sheetState,
                    onHide = {
                        scope.launch {
                            sheetState.hide()
                            showSheet = false
                        }
                    }
                )
            }
        }
    }
}