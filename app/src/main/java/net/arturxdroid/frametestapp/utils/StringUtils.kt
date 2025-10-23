package net.arturxdroid.frametestapp.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import net.arturxdroid.frametestapp.R
import net.arturxdroid.frametestapp.data.MediaType

@Composable
fun MediaType.getDisplayName(): String {
    return when (this) {
        is MediaType.Movie -> stringResource(R.string.movie)
        is MediaType.Cartoon -> stringResource(R.string.cartoon)
        is MediaType.Documentary -> stringResource(R.string.documentary)
    }
}

@Composable
fun getElementCountString(count: Int): String {
    val elementType = when {
        count % 10 == 1 && count % 100 != 11 -> stringResource(R.string.element_single)
        count % 10 in 2..4 && count % 100 !in 12..14 -> stringResource(R.string.element_few)
        else -> stringResource(R.string.element_many)
    }
    return stringResource(R.string.found_count, count, elementType)
}

@Composable
fun getContentCountString(count: Int): String {
    return when {
        count % 10 == 1 && count % 100 != 11 -> stringResource(R.string.content_count_single, count)
        count % 10 in 2..4 && count % 100 !in 12..14 -> stringResource(R.string.content_count_few, count)
        else -> stringResource(R.string.content_count_many, count)
    }
}
