package dev.tulis.readbear.routes.menu.library

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Precision
import coil3.size.Size
import dev.tulis.readbear.AppViewModel
import dev.tulis.readbear.db.Settings
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItem
import dev.tulis.readbear.settings.AlreadyReadOption
import dev.tulis.readbear.utils.LongText
import dev.tulis.readbear.utils.readingProgress
import dev.tulis.readbear.utils.readingTime

@Composable
fun BookCover(
    appViewModel: AppViewModel,
    item: BookFolderItem,
    book: Book?,
    selectionState: SelectionState,
    settings: Settings.SettingsState,
    onOpenBook: (Long) -> Unit,
) {
    val context = LocalContext.current

    val selected = selectionState.selectedItems.contains(item)

    val transition = updateTransition(
        targetState = selected,
        label = "selection"
    )

    val scale by transition.animateFloat(
        transitionSpec = { tween(200) },
        label = "scale"
    ) { if (it) 0.88f else 1f }

    val alpha by transition.animateFloat(
        transitionSpec = { tween(200) },
        label = "alpha"
    ) { if (it) 0.35f else 0f }

    BoxWithConstraints(
        modifier = Modifier
            .background(Color.Gray.copy(alpha = alpha))
            .fillMaxWidth()
    ) {
        val lineHeightDp = with(LocalDensity.current) { 20.sp.toDp() }

        val coverHeight = this.maxWidth * 1.5f
        val maxWidth = this.maxWidth
        val textHeight = (if (settings.progressEnabled || settings.timeClockEnabled) 2 else 1) * lineHeightDp

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(coverHeight + textHeight)
                .combinedClickable(
                    onClick = {
                        if(book == null) return@combinedClickable

                        if(selectionState.selectionMode) {
                            if(selectionState.selectedItems.contains(item)) {
                                selectionState.removeSelectedItem(item)
                            } else {
                                selectionState.addSelectedItem(item)
                            }

                            if(selectionState.selectedItems.count() == 0) {
                                selectionState.selectionMode = false
                            }

                            return@combinedClickable
                        }

                        onOpenBook(book.id)
                    },
                    onLongClick = {
                        if(selectionState.selectionMode) return@combinedClickable

                        selectionState.selectionMode = true
                        selectionState.addSelectedItem(item)
                    },
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple()
                )
                .then(
                    Modifier
                        .scale(scale)
                )

        ) {
            Box Cover@{
                if(book == null) {
                    Box(
                        modifier = Modifier
                            .height(coverHeight)
                            .clip(RoundedCornerShape(10.dp))
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)),
                    ) {
                        CircularProgressIndicator(Modifier.align(Alignment.Center))
                    }

                    return@Cover
                }

                val coverWidthPx: Int
                val coverHeightPx: Int

                with(LocalDensity.current) {
                    coverHeightPx = coverHeight.toPx().toInt()
                    coverWidthPx = maxWidth.toPx().toInt()
                }

                val imageRequest = remember(
                    coverWidthPx,
                    coverHeightPx
                ) {
                    ImageRequest.Builder(context)
                        .data(
                            context.filesDir
                                .resolve("books")
                                .resolve(book.path)
                                .resolve(book.cover)
                        )
                        .size(Size(coverWidthPx, coverHeightPx))
                        .precision(Precision.INEXACT)
                        .crossfade(false)
                        .build()
                }


                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    modifier = Modifier
                        .height(coverHeight)
                        .clip(RoundedCornerShape(10.dp))
                        .fillMaxWidth(),
                    contentScale = ContentScale.Crop
                )

                if(book.readAlready > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 5.dp, bottom = 5.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(MaterialTheme.colorScheme.onPrimaryContainer)
                            .then(
                                if (book.readAlready > 1 && settings.alreadyReadOption == AlreadyReadOption.TIMES_AND_CHECKMARK) {
                                    Modifier.padding(5.dp)
                                } else {
                                    Modifier.padding(3.dp)
                                }
                            )
                    ) {
                        Row {
                            if (book.readAlready > 1 && settings.alreadyReadOption == AlreadyReadOption.TIMES_AND_CHECKMARK) {
                                Text(
                                    "${book.readAlready}x",
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primaryContainer
                            )
                        }
                    }
                }
            }

            Column {
                if(book == null) {
                    return@Column
                }

                LongText(book.title)

                if(book.totalProgress == 0) {
                    return@Column
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (settings.progressEnabled) {
                        TimeOrClockText(readingProgress(book))
                    }

                    if (settings.timeClockEnabled) {
                        TimeOrClockText(readingTime(book.readingTime))
                    }
                }
            }
        }
    }
}

@Composable
fun TimeOrClockText(text: String) {
    Text(
        text,
        style = TextStyle(
            fontSize = 12.sp
        )
    )
}