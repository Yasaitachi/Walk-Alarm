package jp.yasaitachi.walk_stopalarm.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScrollableTimePicker(
    initialHour: Int,
    initialMinute: Int,
    onTimeChanged: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hourRepeat = 10
    val minuteRepeat = 10
    val hoursList = remember { List(24 * hourRepeat) { it % 24 } }
    val minutesList = remember { List(60 * minuteRepeat) { it % 60 } }

    val initialHourIndex = 24 * (hourRepeat / 2) + initialHour
    val initialMinuteIndex = 60 * (minuteRepeat / 2) + initialMinute

    // 中央に配置するため -1
    val hourListState = rememberLazyListState(initialFirstVisibleItemIndex = (initialHourIndex - 1).coerceAtLeast(0))
    val minuteListState = rememberLazyListState(initialFirstVisibleItemIndex = (initialMinuteIndex - 1).coerceAtLeast(0))

    val hourFling = rememberSnapFlingBehavior(lazyListState = hourListState)
    val minuteFling = rememberSnapFlingBehavior(lazyListState = minuteListState)

    // ビューポートの中央に最も近いアイテムのインデックスを取得する正確なロジック
    val selectedHourIndex by remember {
        derivedStateOf {
            val layoutInfo = hourListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) return@derivedStateOf initialHourIndex

            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            val closest = visibleItems.minByOrNull { item ->
                val itemCenter = item.offset + item.size / 2
                abs(itemCenter - viewportCenter)
            }
            closest?.index ?: initialHourIndex
        }
    }

    val selectedMinuteIndex by remember {
        derivedStateOf {
            val layoutInfo = minuteListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) return@derivedStateOf initialMinuteIndex

            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            val closest = visibleItems.minByOrNull { item ->
                val itemCenter = item.offset + item.size / 2
                abs(itemCenter - viewportCenter)
            }
            closest?.index ?: initialMinuteIndex
        }
    }

    val currentHour by remember {
        derivedStateOf {
            if (selectedHourIndex in hoursList.indices) hoursList[selectedHourIndex] else initialHour
        }
    }

    val currentMinute by remember {
        derivedStateOf {
            if (selectedMinuteIndex in minutesList.indices) minutesList[selectedMinuteIndex] else initialMinute
        }
    }

    LaunchedEffect(currentHour, currentMinute) {
        onTimeChanged(currentHour, currentMinute)
    }

    // 高さ 140dp, 幅 380dp いっぱいにフィールドを広げる
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // 中央の選択中ハイライト領域
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 時 ホイール
            LazyColumn(
                state = hourListState,
                flingBehavior = hourFling,
                modifier = Modifier
                    .width(120.dp)
                    .height(140.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                items(hoursList.size) { index ->
                    val itemHour = hoursList[index]
                    val isSelected = index == selectedHourIndex
                    Box(
                        modifier = Modifier
                            .height(46.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = String.format("%02d", itemHour),
                            fontSize = if (isSelected) 36.sp else 24.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Text(
                text = ":",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // 分 ホイール
            LazyColumn(
                state = minuteListState,
                flingBehavior = minuteFling,
                modifier = Modifier
                    .width(120.dp)
                    .height(140.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                items(minutesList.size) { index ->
                    val itemMin = minutesList[index]
                    val isSelected = index == selectedMinuteIndex
                    Box(
                        modifier = Modifier
                            .height(46.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = String.format("%02d", itemMin),
                            fontSize = if (isSelected) 36.sp else 24.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
