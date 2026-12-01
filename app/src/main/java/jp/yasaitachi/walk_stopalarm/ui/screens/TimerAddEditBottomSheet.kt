package jp.yasaitachi.walk_stopalarm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.yasaitachi.walk_stopalarm.data.TimerItem
import jp.yasaitachi.walk_stopalarm.ui.components.ConnectedButtonGroup
import jp.yasaitachi.walk_stopalarm.ui.components.SoundPickerBottomSheet
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerAddEditBottomSheet(
    sheetState: SheetState,
    initialTimer: TimerItem? = null,
    defaultSoundTitle: String = "端末標準のタイマー音",
    defaultSoundUri: String = "",
    onDismiss: () -> Unit,
    onSaveTimer: (TimerItem) -> Unit,
    onDeleteTimer: ((String) -> Unit)? = null
) {
    val isEdit = initialTimer != null

    val initialMinutes = (initialTimer?.initialDurationSeconds ?: 180L) / 60
    val initialSeconds = (initialTimer?.initialDurationSeconds ?: 180L) % 60

    var label by remember { mutableStateOf(initialTimer?.label ?: "タイマー") }
    var minutesText by remember { mutableStateOf(initialMinutes.toString()) }
    var secondsText by remember { mutableStateOf(initialSeconds.toString()) }
    var soundTitle by remember { mutableStateOf(initialTimer?.soundTitle ?: defaultSoundTitle) }
    var soundUri by remember { mutableStateOf(initialTimer?.soundUri ?: defaultSoundUri) }
    var isAutoStop by remember { mutableStateOf(initialTimer?.isAutoStop ?: true) }
    var autoStopSecondsText by remember { mutableStateOf((initialTimer?.autoStopSeconds ?: 60).toString()) }

    var showSoundPicker by remember { mutableStateOf(false) }
    val soundPickerState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
        dragHandle = { androidx.compose.material3.BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 上部：太字テキスト「タイマーを追加」/「タイマーを編集」（22sp） + ボタングループ 横一列
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isEdit) "タイマーを編集" else "タイマーを追加",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                ConnectedButtonGroup(
                    leftText = if (isEdit) "削除" else "キャンセル",
                    rightText = if (isEdit) "編集" else "追加",
                    onLeftClick = {
                        if (isEdit && initialTimer != null && onDeleteTimer != null) {
                            onDeleteTimer(initialTimer.id)
                        } else {
                            onDismiss()
                        }
                    },
                    onRightClick = {
                        val mins = minutesText.toLongOrNull() ?: 0L
                        val secs = secondsText.toLongOrNull() ?: 0L
                        val totalSecs = (mins * 60 + secs).coerceAtLeast(1L)
                        val autoStopSecs = autoStopSecondsText.toIntOrNull() ?: 60

                        val timer = TimerItem(
                            id = initialTimer?.id ?: UUID.randomUUID().toString(),
                            label = label.ifEmpty { "タイマー" },
                            initialDurationSeconds = totalSecs,
                            remainingSeconds = totalSecs,
                            isRunning = false,
                            isPaused = false,
                            soundTitle = soundTitle,
                            soundUri = soundUri,
                            isAutoStop = isAutoStop,
                            autoStopSeconds = autoStopSecs
                        )
                        onSaveTimer(timer)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ラベル入力
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("タイマー名・ラベル") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 380x336dp ボックス (背景 surface, 角丸 14dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Column {
                    // タイマー音設定 (タップで試聴再生付きサウンピッカーを起動)
                    Text(
                        text = "タイマー音",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showSoundPicker = true
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = soundTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "タップしてプレビュー試聴・変更",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // 時間
                    Text(
                        text = "時間",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = minutesText,
                            onValueChange = { minutesText = it.filter { c -> c.isDigit() } },
                            label = { Text("分") },
                            leadingIcon = { Icon(Icons.Default.Alarm, contentDescription = null) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        OutlinedTextField(
                            value = secondsText,
                            onValueChange = { secondsText = it.filter { c -> c.isDigit() } },
                            label = { Text("秒") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // 自動停止
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "自動停止",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(
                            checked = isAutoStop,
                            onCheckedChange = { isAutoStop = it }
                        )
                    }

                    if (isAutoStop) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = autoStopSecondsText,
                            onValueChange = { autoStopSecondsText = it.filter { c -> c.isDigit() } },
                            label = { Text("自動停止する秒数") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showSoundPicker) {
            SoundPickerBottomSheet(
                sheetState = soundPickerState,
                currentSoundTitle = soundTitle,
                currentSoundUri = soundUri,
                onDismiss = { showSoundPicker = false },
                onSoundSelected = { title, uri ->
                    soundTitle = title
                    soundUri = uri
                }
            )
        }
    }
}
