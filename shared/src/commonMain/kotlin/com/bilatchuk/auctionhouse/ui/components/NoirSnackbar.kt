package com.bilatchuk.auctionhouse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bilatchuk.auctionhouse.ui.theme.Noir

@Composable
fun NoirSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(state, modifier) { data ->
        Box(
            Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .background(Noir.Surface)
                .border(1.dp, Noir.GoldLineStrong)
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Text(data.visuals.message, style = MaterialTheme.typography.bodyMedium, color = Noir.Ink, autoSize = KeepWords)
        }
    }
}
