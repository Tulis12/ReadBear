package dev.tulis.readbear.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.SheetState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import dev.tulis.readbear.R
import dev.tulis.readbear.db.Settings
import dev.tulis.readbear.db.Settings.dataStore
import dev.tulis.readbear.settings.composables.Models
import dev.tulis.readbear.settings.tabs.AppInfo
import dev.tulis.readbear.settings.tabs.Appearance
import dev.tulis.readbear.settings.tabs.BookmarkSettings
import dev.tulis.readbear.settings.tabs.ComicReaderSettings
import dev.tulis.readbear.settings.tabs.LibrarySettings
import dev.tulis.readbear.settings.tabs.PdfReaderSettings
import kotlinx.coroutines.launch

enum class BottomSettingsSheetTab {
    LIBRARY,
    PDF,
    COMIC,
    BOOKMARKS,
    APPEARANCE,
    ABOUT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSettingsSheet(
    defaultTabOpen: BottomSettingsSheetTab = BottomSettingsSheetTab.LIBRARY,
    sheetState: SheetState,
    additionalContext: AdditionalSettingsContext? = null,
    onHide: () -> Unit
) {
    val models = remember { Models() }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val settingsFlow by Settings.getSettings(context).collectAsState(null)
    val settings = settingsFlow ?: return

    var columnCount by remember { mutableIntStateOf(settings.columnCount) }
    var longTextOption by remember { mutableStateOf(settings.longTextOption) }
    var alreadyReadOption by remember { mutableStateOf(settings.alreadyReadOption) }
    var progressEnabled by remember { mutableStateOf(settings.progressEnabled) }
    var timeClockEnabled by remember { mutableStateOf(settings.timeClockEnabled) }
    var pdfReadingLayout by remember { mutableStateOf(settings.pdfReadingLayout) }
    var comicReadingLayout by remember { mutableStateOf(settings.comicReadingLayout) }
    var themeMode by remember { mutableStateOf(settings.themeType) }
    var theme by remember { mutableStateOf(settings.theme) }
    var allowReversingProgress by remember { mutableStateOf(settings.allowReversingProgress) }

    val onSaveRequest = {
        scope.launch {
            context.dataStore.edit { settings ->
                settings[Settings.SettingsKeys.COLUMNS] = columnCount
                settings[Settings.SettingsKeys.LONG_TEXT_OPTION] = longTextOption.name
                settings[Settings.SettingsKeys.ALREADY_READ_OPTION] = alreadyReadOption.name

                settings[Settings.SettingsKeys.PROGRESS_ENABLED] = progressEnabled
                settings[Settings.SettingsKeys.TIME_CLOCK_ENABLED] = timeClockEnabled

                settings[Settings.SettingsKeys.PDF_LAYOUT] = pdfReadingLayout.name
                settings[Settings.SettingsKeys.COMIC_LAYOUT] = comicReadingLayout.name

                settings[Settings.SettingsKeys.THEME_TYPE] = themeMode.name
                settings[Settings.SettingsKeys.THEME] = theme

                settings[Settings.SettingsKeys.ALLOW_REVERSING_PROGRESS] = allowReversingProgress.toString()
            }
        }
    }

    LaunchedEffect(
        columnCount,
        longTextOption,
        alreadyReadOption,
        progressEnabled,
        timeClockEnabled,
        pdfReadingLayout,
        comicReadingLayout,
        themeMode,
        theme,
        allowReversingProgress
    ) {
        onSaveRequest()
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = {
            onSaveRequest()
            onHide()
        },
        modifier = Modifier
            .wrapContentHeight()
    ) {
        var selectedTab by remember { mutableStateOf(defaultTabOpen) }

        val tabs = mapOf(
            BottomSettingsSheetTab.LIBRARY to stringResource(R.string.library_settings),
            BottomSettingsSheetTab.PDF to stringResource(R.string.pdf),
            BottomSettingsSheetTab.COMIC to stringResource(R.string.comic),
            BottomSettingsSheetTab.BOOKMARKS to stringResource(R.string.bookmarks),
            BottomSettingsSheetTab.APPEARANCE to stringResource(R.string.appearance),
            BottomSettingsSheetTab.ABOUT to stringResource(R.string.info),
        )

        Column {
            PrimaryScrollableTabRow(
                selectedTabIndex = tabs.keys.indexOf(selectedTab),
                edgePadding = 2.dp,
                minTabWidth = 100.dp
            ) {
                tabs.forEach { (tab, title) ->
                    Tab(
                        modifier = Modifier.testTag("settings_tab_$tab"),
                        selected = selectedTab == tab,
                        onClick = {
                            selectedTab = tab
                        },
                        text = {
                            Text(title)
                        }
                    )
                }
            }

            when (selectedTab) {
                BottomSettingsSheetTab.LIBRARY -> LibrarySettings(
                    columnCount = columnCount,
                    onChangeColumnCount = {
                        columnCount = it
                    },
                    tooLongTextOption = longTextOption,
                    onChangeTooLongTextOption = {
                        longTextOption = it
                    },
                    alreadyReadOption = alreadyReadOption,
                    onChangeAlreadyReadOption = {
                        alreadyReadOption = it
                    },
                    progressEnabled = progressEnabled,
                    onChangeProgressEnabled = {
                        progressEnabled = it
                    },
                    timeClockEnabled = timeClockEnabled,
                    onChangeTimeClockEnabled = {
                        timeClockEnabled = it
                    },
                    models = models
                )

                BottomSettingsSheetTab.PDF -> PdfReaderSettings(
                    pdfReadingLayout = pdfReadingLayout,
                    pdfSettingsContext = additionalContext as? PdfSettingsContext,
                    onChangePdfReadingLayout = {
                        pdfReadingLayout = it
                    },
                    models = models
                )

                BottomSettingsSheetTab.COMIC -> ComicReaderSettings(
                    comicReadingLayout = comicReadingLayout,
                    onChangeComicReadingLayout = {
                        comicReadingLayout = it
                    },
                    models = models
                )

                BottomSettingsSheetTab.BOOKMARKS -> BookmarkSettings(allowReversingProgress) {
                    allowReversingProgress = it
                }

                BottomSettingsSheetTab.APPEARANCE -> Appearance(
                    themeMode = themeMode,
                    onChangeThemeMode = {
                        themeMode = it
                    },
                    theme = theme,
                    onChangeTheme = {
                        theme = it
                    }
                )

                BottomSettingsSheetTab.ABOUT -> AppInfo()
            }
        }
    }
}

open class AdditionalSettingsContext {}

data class PdfSettingsContext(
    var bookId: Long
) : AdditionalSettingsContext()

enum class TooLongTextOption {
    BASIC_MARQUEE,
    ELLIPSIS
}

enum class AlreadyReadOption {
    TIMES_AND_CHECKMARK,
    CHECKMARK
}

enum class PdfReadingLayout {
    CONTINUOUS,
    SPREAD,
    PAGED
}

enum class ComicReadingLayout {
    CONTINUOUS,
    PAGED
}