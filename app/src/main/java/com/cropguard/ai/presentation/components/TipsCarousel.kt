package com.cropguard.ai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cropguard.ai.presentation.theme.CropGuardShapes

data class TipItem(val id: String, val title: String, val body: String)

@Composable
fun TipsCarousel(
    tips: List<TipItem>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        items(tips, key = { it.id }) { tip ->
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .then(Modifier.fillMaxWidth())
                    .background(MaterialTheme.colorScheme.surfaceVariant, CropGuardShapes.medium)
                    .padding(12.dp)
            ) {
                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = tip.body,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
