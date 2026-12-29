package dev.tulis.readbear.routes.menu.library.actions

import android.widget.Toast
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import androidx.hilt.navigation.compose.hiltViewModel
import dev.tulis.readbear.AppViewModel
import dev.tulis.readbear.R
import dev.tulis.readbear.db.Settings
import dev.tulis.readbear.db.Settings.dataStore
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItem
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItemType
import dev.tulis.readbear.routes.menu.LibraryViewModel
import dev.tulis.readbear.routes.menu.library.ReorderState
import dev.tulis.readbear.routes.menu.library.SelectionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun Actions(
    appViewModel: AppViewModel,
    settings: Settings.SettingsState,
    viewModel: LibraryViewModel = hiltViewModel(),
    reorderState: ReorderState,
    selectionState: SelectionState,
    items: List<BookFolderItem>,
    currentPageId: Long?,
    callbacks: ActionsCallbacks
) {
    if(!selectionState.selectionMode) {
        IconButton(
            modifier = Modifier.testTag("settings_button"),
            onClick = {
                callbacks.onShowSheet()
            }
        ) {
            Icon(
                Icons.Default.Settings,
                contentDescription = stringResource(R.string.settings)
            )
        }

        SortButton(settings, reorderState)

        ImportOption(
            appViewModel = appViewModel,
            viewModel = viewModel,
            onChangeImporting = {
                callbacks.onChangeImporting(it)
            },
            onThrow = {
                callbacks.onThrow(it)
            },
            onCreateFolder = callbacks.onCreateFolder,
            currentParentId = currentPageId
        )

        return
    }

    IconButton(
        onClick = {
            if(selectionState.selectedItems.containsAll(items)) {
                selectionState.selectedItems.clear()
                selectionState.selectionMode = false
                return@IconButton
            }

            selectionState.selectedItems.clear()
            selectionState.selectedItems.addAll(items)
        }
    ) {
        if(selectionState.selectedItems.containsAll(items)) {
            Icon(
                Icons.Default.Deselect,
                contentDescription = stringResource(R.string.deselect)
            )
        } else {
            Icon(
                Icons.Default.SelectAll,
                contentDescription = stringResource(R.string.select_all)
            )
        }
    }

    DeleteOption(viewModel, selectionState)

    if(selectionState.selectedItems.count() == 1) {
        val item = selectionState.selectedItems.first()

        when(item.type) {
            BookFolderItemType.Book -> {
                val bookFlow by viewModel.getBookByItemId(item.id).collectAsState(null)
                val book = bookFlow ?: return

                IconButton(
                    onClick = {
                        callbacks.onEditBook(book.id)
                    }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
                }

                IconButton(
                    onClick = {
                        callbacks.onBookDetails(book.id)
                    }
                ) {
                    Icon(Icons.Default.Info, contentDescription = stringResource(R.string.info))
                }
            }

            BookFolderItemType.Folder -> {
//                val folderFlow by viewModel.getFolderByItemId(item.id).collectAsState(null) // TODO()
//                val folder = folderFlow ?: return
//
//                IconButton(
//                    onClick = {
//                        actionsCallbacks.onEditFolder(folder.id)
//                    }
//                ) {
//                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
//                }
//
//                IconButton(
//                    onClick = {
//                        actionsCallbacks.onFolderDetails(folder.id)
//                    }
//                ) {
//                    Icon(Icons.Default.Info, contentDescription = stringResource(R.string.info))
//                }
            }
        }


    }
}

enum class SortingType {
    TITLE,
    AUTHOR,
    READING_PROGRESS,
    READING_TIME,
    LAST_READ,
    LAST_ADDED,
    CUSTOM
}


enum class SortingOption {
    ASCENDING,
    DESCENDING
}

@Composable
fun SortButton(
    settingsState: Settings.SettingsState,
    reorderState: ReorderState
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val sortTypes = mapOf(
        SortingType.TITLE to stringResource(R.string.sort_by_title),
        SortingType.AUTHOR to stringResource(R.string.sort_by_author),
        SortingType.READING_PROGRESS to stringResource(R.string.sort_by_reading_progress),
        SortingType.READING_TIME to stringResource(R.string.sort_by_reading_time),
        SortingType.LAST_READ to stringResource(R.string.sort_by_recently_read),
        SortingType.LAST_ADDED to stringResource(R.string.sort_by_recently_added),
        SortingType.CUSTOM to stringResource(R.string.sort_by_custom),
    )

    var expanded by remember { mutableStateOf(false) }

    IconButton(
        onClick = {
            if(reorderState.enabled) {
                reorderState.enabled = false
                return@IconButton
            }

            expanded = !expanded
        }
    ) {
        Icon(
            Icons.AutoMirrored.Filled.Sort,
            contentDescription = stringResource(R.string.sort)
        )
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(expanded) {
        delay(100.milliseconds)
        if(!expanded) scrollState.scrollTo(0)
    }

    DropdownMenu(
        scrollState = scrollState,
        modifier = Modifier
            .heightIn(max = 300.dp)
            .then (
                scrollState.scrollIndicatorState?.let {
                    Modifier.nonInteractiveScrollbar(
                        state = it,
                        orientation = Orientation.Vertical,
                        isFadeEnabled = false
                    )
                } ?: Modifier
            ),
        expanded = expanded,
        onDismissRequest = { expanded = false }
    ) {
        DropdownMenuItem(
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val text = if(settingsState.sortingOption == SortingOption.DESCENDING) {
                        stringResource(R.string.sort_descending)
                    } else stringResource(R.string.sort_ascending)

                    val icon = if(settingsState.sortingOption == SortingOption.DESCENDING) {
                        Icons.Default.ArrowDownward
                    } else Icons.Default.ArrowUpward

                    Text(text)
                    Icon(icon, contentDescription = text)
                }

            },
            onClick = {
                val option = if(settingsState.sortingOption == SortingOption.DESCENDING) {
                    SortingOption.ASCENDING
                } else SortingOption.DESCENDING

                scope.launch {
                    context.dataStore.edit { settings ->
                        settings[Settings.SettingsKeys.SORTING_OPTION] = option.toString()
                    }
                }

                expanded = false
            }
        )

        HorizontalDivider()

        val clickAgain = stringResource(R.string.click_again_to_finish_reodering)

        sortTypes.forEach { sortType ->
            DropdownMenuItem(
                text = {
                    Text(sortType.value)
                },
                onClick = {
                    scope.launch {
                        context.dataStore.edit { settings ->
                            settings[Settings.SettingsKeys.SORTING_TYPE] = sortType.key.toString()
                        }
                    }

                    if(sortType.key == SortingType.CUSTOM) {
                        reorderState.enabled = true

                        Toast.makeText(
                            context,
                            clickAgain,
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    expanded = false
                }
            )
        }
    }

}

data class ActionsCallbacks(
    val onThrow: (Throwable?) -> Unit,
    val onShowSheet: () -> Unit,
    val onChangeImporting: (Boolean) -> Unit,
    val onEditBook: (Long) -> Unit,
    val onBookDetails: (Long) -> Unit,

    val onCreateFolder: () -> Unit,
    val onEditFolder: (Long) -> Unit,
    val onFolderDetails: (Long) -> Unit,
)