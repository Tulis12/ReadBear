package dev.tulis.readbear.settings.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import dev.tulis.readbear.R
import dev.tulis.readbear.settings.PdfReadingLayout
import dev.tulis.readbear.utils.sampleImages
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun PdfLayout(
    pdfReadingLayout: PdfReadingLayout,
    onChangePdfReadingLayout: (PdfReadingLayout) -> Unit,
    models: Models,
    disabled: Boolean = false
) {
    val maxCount = 3
    var count by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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

        val modelsIndexed = remember(models) {
            arrayOf(models.model1, models.model2, models.model3, models.model4)
        }

        var pageScrollable by remember { mutableIntStateOf(0) }
        var pageDouble by remember { mutableIntStateOf(0) }
        var pageFlipping by remember { mutableIntStateOf(0) }

        LaunchedEffect(Unit) {
            suspend fun toggle() {
                pageScrollable = 1 - pageScrollable
                delay(1.5.seconds)

                pageDouble = 1 - pageDouble
                delay(1.5.seconds)

                pageFlipping = 1 - pageFlipping
                delay(1.5.seconds)
            }

            while (true) {
                if(count >= maxCount) {
                    delay(0.1.seconds)
                    continue
                }

                toggle()
                toggle()

                count++
            }
        }



        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
                    .clickable (
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onChangePdfReadingLayout(PdfReadingLayout.CONTINUOUS)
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
                        selected = pdfReadingLayout == PdfReadingLayout.CONTINUOUS,
                        onClick = {
                            onChangePdfReadingLayout(PdfReadingLayout.CONTINUOUS)
                        },
                        enabled = !disabled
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
                        onChangePdfReadingLayout(PdfReadingLayout.SPREAD)
                    }
            ) {
                BoxWithConstraints {
                    val imageWidth = (maxWidth - 2.dp) / 2

                    AnimatedContent(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp)),
                        targetState = pageDouble,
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                        ) {
                            AsyncImage(
                                model = modelsIndexed[targetPage * 2],
                                contentDescription = null,
                                modifier = Modifier
                                    .weight(1f, fill = true)
                                    .height(imageWidth * 1.5f)
                                ,contentScale = ContentScale.Crop
                            )

                            AsyncImage(
                                model = modelsIndexed[targetPage * 2 + 1],
                                contentDescription = null,
                                modifier = Modifier
                                    .weight(1f, fill = true)
                                    .height(imageWidth * 1.5f)
                                ,contentScale = ContentScale.Crop
                            )
                        }
                    }
                }


                Text(
                    stringResource(R.string.side_by_side),
                    autoSize = TextAutoSize.StepBased(maxFontSize = 16.sp),
                    maxLines = 1,
                    modifier = Modifier.padding(top = 5.dp, bottom = 5.dp)
                )

                CompositionLocalProvider(
                    LocalMinimumInteractiveComponentSize provides 5.dp
                ) {
                    RadioButton(
                        selected = pdfReadingLayout == PdfReadingLayout.SPREAD,
                        onClick = {
                            onChangePdfReadingLayout(PdfReadingLayout.SPREAD)
                        },
                        enabled = !disabled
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
                        onChangePdfReadingLayout(PdfReadingLayout.PAGED)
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
                        selected = pdfReadingLayout == PdfReadingLayout.PAGED,
                        onClick = {
                            onChangePdfReadingLayout(PdfReadingLayout.PAGED)
                        },
                        enabled = !disabled
                    )
                }
            }
        }
    }
}

class Models {
    val model1: Int = sampleImages.random()
    val model2: Int = sampleImages.filter { it != model1 }.random()
    val model3: Int = sampleImages.filter { it != model1 && it != model2 }.random()
    val model4: Int = sampleImages.filter { it != model1 && it != model2 && it != model3 }.random()
}
