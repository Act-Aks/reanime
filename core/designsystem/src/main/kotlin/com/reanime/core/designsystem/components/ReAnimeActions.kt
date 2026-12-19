package com.reanime.core.designsystem.components

import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.reanime.core.designsystem.R

@Composable
fun ReAnimeBackButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalIconButton(onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.medium) {
        Icon(painterResource(R.drawable.reanime_ic_back), contentDescription = label)
    }
}
