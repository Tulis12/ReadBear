package dev.tulis.readbear.routes.menu.library

import android.content.Intent
import android.content.pm.LabeledIntent
import android.content.res.Configuration
import android.net.Uri
import android.system.ErrnoException
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.datastore.preferences.core.edit
import androidx.hilt.navigation.compose.hiltViewModel
import com.crazylegend.crashyreporter.CrashyReporter
import dev.tulis.readbear.AppViewModel
import dev.tulis.readbear.R
import dev.tulis.readbear.db.Settings
import dev.tulis.readbear.db.Settings.dataStore
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolder
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItemType
import dev.tulis.readbear.routes.menu.LibraryViewModel
import dev.tulis.readbear.routes.menu.MenuState
import dev.tulis.readbear.routes.menu.UnsupportedFormatException
import dev.tulis.readbear.routes.menu.library.actions.Actions
import dev.tulis.readbear.routes.menu.library.actions.ActionsCallbacks
import dev.tulis.readbear.settings.BottomSettingsSheet
import dev.tulis.readbear.utils.BackgroundPattern
import dev.tulis.readbear.utils.errors.ErrorDialog
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.launch
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookLibraryMenu(
    viewModel: LibraryViewModel = hiltViewModel(),
    appViewModel: AppViewModel,
    menuState: MenuState,
    reorderState: ReorderState,

    onOpenBook: (Long) -> Unit,
    onEditBook: (Long) -> Unit,
    onBookDetails: (Long) -> Unit,

    onEditFolder: (Long) -> Unit,
    onFolderDetails: (Long) -> Unit,

    padding: PaddingValues
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val itemsFlow by viewModel.getItemsWithParentId(null).collectAsState(null)
    val items = itemsFlow ?: run {
        menuState.resetActions()
        return
    }

    val settingsFlow by Settings.getSettings(context).collectAsState(null)
    val settings = settingsFlow ?: run {
        menuState.resetActions()
        return
    }

    var currentParentId: Long? by remember { mutableStateOf(null) }

    val selectionState = rememberSelectionState()
    var importing by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var creatingFolder by remember { mutableStateOf(false) }

    if(showSheet) {
        BottomSettingsSheet(
            sheetState = sheetState,
            onHide = {
                scope.launch {
                    sheetState.hide()
                    showSheet = false
                }
            }
        )
    }



    Box {
        BackgroundPattern(modifier = Modifier.matchParentSize())

        BookLibrary(
            appViewModel = appViewModel,
            settings = settings,
            padding = padding,
            selectionState = selectionState,
            menuState = menuState,
            currentParentId = currentParentId,
            onChangeCurrentParentId = {
                currentParentId = it
            },
            reorderState = reorderState,
            onOpenBook = {
                onOpenBook(it)
            }
        )

        val logs = remember { CrashyReporter.getLogsAsStrings() }
        var logsDismissed by remember { mutableStateOf(false) }

        val lifecycleOwner = LocalLifecycleOwner.current

        var returnedFromChooser by rememberSaveable { mutableStateOf(false) }
        val thanksBugReportMessage = stringResource(R.string.thanks_for_bug_report)

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    if (returnedFromChooser) {
                        Toast.makeText(
                            context,
                            thanksBugReportMessage,
                            Toast.LENGTH_SHORT
                        ).show()

                        returnedFromChooser = false
                    }
                }
            }

            lifecycleOwner.lifecycle.addObserver(observer)

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        if(settings.proposeSendingBugReports && !logsDismissed && logs != null) {
             val isDarkTheme = isSystemInDarkTheme()

             ErrorDialog(
                 onSend = {
                     val title = "[Bug report] Automatic crash detection report"
                     var description = "### Automatic ReadBear app report\n\n"

                     if(logs.count() > 1) {
                         description += "There were multiple crashes found:\n\n"

                         logs.forEachIndexed { index, log ->
                             description += "\n### Crash ${index + 1}\n\n"
                             description += "```\n${log.replace("``", "-")}\n```\n"
                         }
                     } else {
                         description += """
                             There was only one crash found:
                             
                             ```
                             ${logs.first().replace("``", "-")}
                             ```
                         """.trimIndent()
                     }

                     val issueUrl = Uri.Builder()
                         .scheme("https")
                         .authority("github.com")
                         .appendPath("Tulis12")
                         .appendPath("ReadBear")
                         .appendPath("issues")
                         .appendPath("new")
                         .appendQueryParameter("title", title)
                         .appendQueryParameter("body", description)
                         .appendQueryParameter("labels", "bug")
                         .build()

                     val browserIntent = LabeledIntent(
                         Intent(Intent.ACTION_VIEW, issueUrl),
                         context.packageName,
                         "GitHub (create an issue)",
                         if (isDarkTheme) R.drawable.ic_github_light else R.drawable.ic_github_dark
                     )

                     val uri = ("mailto:bugs@tulis.dev" +
                             "?subject=${Uri.encode(title)}" +
                             "&body=${Uri.encode(description)}").toUri()

                     val emailIntent = Intent(Intent.ACTION_SENDTO, uri)


                     val discordIntent = Intent(Intent.ACTION_SEND).apply {
                         type = "text/plain"
                         setPackage("com.discord")
                         putExtra(Intent.EXTRA_TEXT, description)
                     }


                     val chooser = Intent.createChooser(
                         discordIntent,
                         "Report an issue"
                     ).apply {
                         putExtra(Intent.EXTRA_TITLE, "Report an issue")

                         putExtra(
                             Intent.EXTRA_INITIAL_INTENTS,
                             arrayOf(emailIntent, browserIntent)
                         )
                     }

                     logsDismissed = true
                     context.startActivity(chooser)
                     returnedFromChooser = true
                     CrashyReporter.purgeLogs()
                 },
                 onDismiss = {
                     logsDismissed = true
                 },
                 onNeverAgain = {
                     scope.launch {
                         context.dataStore.edit { settings ->
                             settings[Settings.SettingsKeys.SEND_BUG_REPORTS] = "false"
                         }
                     }
                 }
             )
        }
    }

    if(importing) {
        Box {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            )

            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Text(stringResource(R.string.importing), color = Color.White)
            }
        }
    }

    if(creatingFolder) {
        var tried by remember { mutableStateOf(false) }
        var folderName: String? by remember { mutableStateOf(null) }

        AlertDialog(
            onDismissRequest = {
                creatingFolder = false
            },
            title = {
                Text(stringResource(R.string.create_folder))
            },
            text = {
                // cover TODO()

                OutlinedTextField(
                    value = folderName ?: "",
                    onValueChange = {
                        if(it.isBlank()) folderName = null
                        folderName = it
                    },
                    label = {
                        Text(stringResource(R.string.name))
                    },
                    isError = tried && folderName?.isBlank() == true,
                    supportingText = {
                        if(tried && folderName?.isBlank() == true) {
                            Text(stringResource(R.string.name_not_empty))
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        tried = true

                        val folder = folderName
                        if(folder.isNullOrBlank()) return@TextButton

                        scope.launch {
                            viewModel.createFolder(
                                BookFolder(
                                    name = folder,
                                    itemId = viewModel.addBookFolderItem(BookFolderItemType.Folder, parentId = currentParentId),
                                )
                            )
                        }

                        creatingFolder = false
                    }
                ) {
                    Text(stringResource(R.string.create))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        creatingFolder = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    val noSpaceMessage = stringResource(R.string.error_no_space_left)
    val copyFailedMessage = stringResource(R.string.error_copy_failed)
    val unsupportedFormatMessage = stringResource(R.string.error_unsupported_format)

    menuState.updateActions actions@{
        Actions(
            appViewModel = appViewModel,
            settings = settings,
            selectionState = selectionState,
            items = items,
            currentPageId = currentParentId,
            reorderState = reorderState,
            callbacks = ActionsCallbacks(
                onThrow = { throwable ->
                    scope.launch {
                        val message = when (throwable) {
                            is ErrnoException -> {
                                noSpaceMessage
                            }

                            is UnsupportedFormatException -> {
                                unsupportedFormatMessage
                            }

                            else -> {
                                copyFailedMessage
                            }
                        }

                        snackbarHostState.showSnackbar(
                            message = message
                        )
                    }
                },
                onShowSheet = {
                    showSheet = true

                    scope.launch {
                        awaitFrame()
                        awaitFrame()
                        awaitFrame()
                        awaitFrame()
                        awaitFrame()
                        sheetState.show()
                    }
                },
                onChangeImporting = {
                    importing = it
                },
                onCreateFolder = {
                    creatingFolder = true
                },
                onEditBook = onEditBook,
                onBookDetails = onBookDetails,
                onEditFolder = onEditFolder,
                onFolderDetails = onFolderDetails
            )
        )
    }
}