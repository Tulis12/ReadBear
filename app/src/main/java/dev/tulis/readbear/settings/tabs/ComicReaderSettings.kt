package dev.tulis.readbear.settings.tabs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.tulis.readbear.R
import dev.tulis.readbear.settings.ComicReadingLayout
import dev.tulis.readbear.settings.composables.Models
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicReaderSettings(
    comicReadingLayout: ComicReadingLayout,
    onChangeComicReadingLayout: (ComicReadingLayout) -> Unit,
    models: Models
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        ComicLayout(
            comicReadingLayout = comicReadingLayout,
            onChangeComicReadingLayout = onChangeComicReadingLayout,
            models = models
        )
    }
}

@Composable
fun BoxScope.ComicLayout(
    comicReadingLayout: ComicReadingLayout,
    onChangeComicReadingLayout: (ComicReadingLayout) -> Unit,
    models: Models
) {
    val maxCount = 3
    var count by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val buttonAlpha by animateFloatAsState(
            targetValue = if (count >= maxCount) 1f else 0f
        )

        Box(
            modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)
        ) {
            Text(stringResource(R.string.reading_layout), modifier = Modifier.align(Alignment.CenterStart))

            TextButton(
                onClick = { count = 0 },
                enabled = count >= maxCount,
                modifier = Modifier
                    .alpha(buttonAlpha)
                    .align(Alignment.TopEnd)
            ) {
                Text(stringResource(R.string.rerun_example))
            }
        }

        var pageScrollable by remember { mutableIntStateOf(0) }
        var pageFlipping by remember { mutableIntStateOf(0) }

        LaunchedEffect(Unit) {
            while (true) {
                if(count >= maxCount) {
                    delay(0.1.seconds)
                    continue
                }

                pageScrollable = 1 - pageScrollable
                delay(1.5.seconds)
                pageFlipping = 1 - pageFlipping
                delay(1.5.seconds)
                pageScrollable = 1 - pageScrollable
                delay(1.5.seconds)
                pageFlipping = 1 - pageFlipping
                delay(1.5.seconds)

                count++
            }
        }


        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(0.75f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onChangeComicReadingLayout(ComicReadingLayout.CONTINUOUS)
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp)),
                        targetState = pageScrollable,
                        transitionSpec = {
                            slideInVertically(
                                animationSpec = tween(900, easing = FastOutSlowInEasing),
                                initialOffsetY = { it }
                            ) togetherWith slideOutVertically(
                                animationSpec = tween(900, easing = FastOutSlowInEasing),
                                targetOffsetY = { -it }
                            )
                        }
                    ) { targetPage ->
                        AsyncImage(
                            model = if (targetPage == 0) models.model1 else models.model2,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .aspectRatio(2f / 3f),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Text(stringResource(R.string.scrollable), modifier = Modifier.padding(top = 5.dp, bottom = 5.dp))

                CompositionLocalProvider(
                    LocalMinimumInteractiveComponentSize provides 5.dp
                ) {
                    RadioButton(
                        selected = comicReadingLayout == ComicReadingLayout.CONTINUOUS,
                        onClick = {
                            onChangeComicReadingLayout(ComicReadingLayout.CONTINUOUS)
                        }
                    )
                }
            }


            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
                    .clickable (
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onChangeComicReadingLayout(ComicReadingLayout.PAGED)
                    }
            ) {
                Box {
                    AnimatedContent(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp)),
                        targetState = pageFlipping,
                        transitionSpec = {
                            slideInHorizontally(
                                animationSpec = tween(900, easing = FastOutSlowInEasing),
                                initialOffsetX = { it }
                            ) togetherWith slideOutHorizontally(
                                animationSpec = tween(900, easing = FastOutSlowInEasing),
                                targetOffsetX = { -it }
                            )
                        }
                    ) { targetPage ->
                        AsyncImage(
                            model = if (targetPage == 0) models.model1 else models.model2,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .aspectRatio(2f / 3f),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Text(stringResource(R.string.flipping), modifier = Modifier.padding(top = 5.dp, bottom = 5.dp))

                CompositionLocalProvider(
                    LocalMinimumInteractiveComponentSize provides 5.dp
                ) {
                    RadioButton(
                        selected = comicReadingLayout == ComicReadingLayout.PAGED,
                        onClick = {
                            onChangeComicReadingLayout(ComicReadingLayout.PAGED)
                        }
                    )
                }
            }
        }
    }

}