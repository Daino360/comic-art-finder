package io.github.daino360.comicart.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.daino360.comicart.R

/** "Also try": other names for what was typed (pen names, other spellings). Tapping one searches for it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlternativeNames(names: List<String>, onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.alternatives_title), style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            names.forEach { name -> AssistChip(onClick = { onPick(name) }, label = { Text(name) }) }
        }
    }
}
