package jp.yasaitachi.walk_stopalarm.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ConnectedChipGroup(
    daysOfWeek: List<Boolean>,
    onDayToggled: (index: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val dayLabels = listOf("日", "月", "火", "水", "木", "金", "土")
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier.horizontalScroll(scrollState)
    ) {
        dayLabels.forEachIndexed { index, label ->
            val isSelected = if (index in daysOfWeek.indices) daysOfWeek[index] else false

            // 形状: 先頭は左のみ丸(16dp), 末尾は右のみ丸(16dp), 中間内側は 4dp
            val shape = when (index) {
                0 -> RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 4.dp, bottomEnd = 4.dp)
                dayLabels.lastIndex -> RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp)
                else -> RoundedCornerShape(4.dp)
            }

            FilterChip(
                selected = isSelected,
                onClick = { onDayToggled(index) },
                label = { Text(text = label, fontSize = 13.sp) },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                } else null,
                shape = shape,
                modifier = Modifier.height(32.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            if (index < dayLabels.lastIndex) {
                Spacer(modifier = Modifier.width(3.dp))
            }
        }
    }
}
