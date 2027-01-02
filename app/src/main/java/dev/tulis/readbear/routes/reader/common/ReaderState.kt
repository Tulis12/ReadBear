package dev.tulis.readbear.routes.reader.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class ReaderState(
    progress: Int,
    additionalProgress: Int?,
    val totalProgress: Int,
    val updateProgress: ReaderState.(Int, Int?, Boolean) -> Unit
) {
    var progress: Int by mutableIntStateOf(progress)
    var additionalProgress: Int? by mutableStateOf(additionalProgress)

    var topBarVisible by mutableStateOf(false)

    var finished by mutableStateOf(false)
}

@Composable
fun rememberReaderState(
    progress: Int,
    additionalProgress: Int?,
    totalProgress: Int,
    updateProgress: ReaderState.(Int, Int?, Boolean) -> Unit
): ReaderState {
    return remember {
        ReaderState(progress, additionalProgress, totalProgress, updateProgress)
    }
}