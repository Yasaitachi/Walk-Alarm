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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsWalk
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.yasaitachi.walk_stopalarm.data.AlarmItem
import jp.yasaitachi.walk_stopalarm.ui.components.ConnectedButtonGroup
import jp.yasaitachi.walk_stopalarm.ui.components.ConnectedChipGroup
import jp.yasaitachi.walk_stopalarm.ui.components.ScrollableTimePicker
import jp.yasaitachi.walk_stopalarm.ui.components.SoundPickerBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmAddEditBottomSheet(
    sheetState: SheetState,
    initialAlarm: AlarmItem?,
    defaultStepCount: Int = 10,
    defaultSoundTitle: String = "端末標準のアラーム音",
    defaultSoundUri: String = "",
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val isEdit = initialAlarm != null

    var hour by remember { mutableIntStateOf(initialAlarm?.hour ?: 6) }
    var minute by remember { mutableIntStateOf(initialAlarm?.minute ?: 0) }
    var isEnabled by remember { mutableStateOf(initialAlarm?.isEnabled ?: true) }
    var daysOfWeek by remember {
        mutableStateOf(initialAlarm?.daysOfWeek ?: listOf(false, true, true, true, true, true, false))
    }
    var soundTitle by remember { mutableStateOf(initialAlarm?.soundTitle ?: defaultSoundTitle) }
    var soundUri by remember { mutableStateOf(initialAlarm?.soundUri ?: defaultSoundUri) }
    var isRepeat by remember { mutableStateOf(initialAlarm?.isRepeat ?: true) }
    var isWalkToStop by remember { mutableStateOf(initialAlarm?.isWalkToStop ?: true) }
    var stepCountText by remember { mutableStateOf((initialAlarm?.stepCount ?: defaultStepCount).toString()) }
    var isVibrate by remember { mutableStateOf(initialAlarm?.isVibrate ?: true) }
    var label by remember { mutableStateOf(initialAlarm?.label ?: "目覚まし") }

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
            // 上部：タイトルの「アラームを追加」または「アラームを編集」 ＆ ボタングループ
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isEdit) "アラームを編集" else "アラームを追加",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                ConnectedButtonGroup(
                    leftText = if (isEdit) "削除" else "キャンセル",
                    rightText = if (isEdit) "編集" else "追加",
                    onLeftClick = {
                        if (isEdit && initialAlarm != null && onDelete != null) {
                            onDelete(initialAlarm.id)
                        } else {
                            onDismiss()
                        }
                    },
                    onRightClick = {
                        val steps = stepCountText.toIntOrNull() ?: 10
                        val newAlarm = AlarmItem(
                            id = initialAlarm?.id ?: java.util.UUID.randomUUID().toString(),
                            hour = hour,
                            minute = minute,
                            isEnabled = isEnabled,
                            daysOfWeek = daysOfWeek,
                            soundTitle = soundTitle,
                            soundUri = soundUri,
                            isRepeat = isRepeat,
                            isWalkToStop = isWalkToStop,
                            stepCount = steps,
                            isVibrate = isVibrate,
                            label = label
                        )
                        onSave(newAlarm)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // スクロール式時刻ピッカー
            ScrollableTimePicker(
                initialHour = hour,
                initialMinute = minute,
                onTimeChanged = { h, m ->
                    hour = h
                    minute = m
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 380x380dp ボックス (背景 surface, 角丸 14dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Column {
                    // アラーム音設定 (タップでプレビュー再生付きサウンドピッカーを起動)
                    Text(
                        text = "アラーム音",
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

                    // 繰り返し
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "繰り返し",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(
                            checked = isRepeat,
                            onCheckedChange = { isRepeat = it }
                        )
                    }

                    if (isRepeat) {
                        Spacer(modifier = Modifier.height(8.dp))
                        ConnectedChipGroup(
                            daysOfWeek = daysOfWeek,
                            onDayToggled = { idx ->
                                val mutable = daysOfWeek.toMutableList()
                                mutable[idx] = !mutable[idx]
                                daysOfWeek = mutable
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // 歩いて停止
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "歩いて停止",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(
                            checked = isWalkToStop,
                            onCheckedChange = { isWalkToStop = it }
                        )
                    }

                    if (isWalkToStop) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = stepCountText,
                            onValueChange = { stepCountText = it.filter { char -> char.isDigit() } },
                            label = { Text("歩数") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.DirectionsWalk,
                                    contentDescription = null
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // 振動
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "振動",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(
                            checked = isVibrate,
                            onCheckedChange = { isVibrate = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 有効/無効 スイッチ
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "アラームを有効化",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = isEnabled,
                    onCheckedChange = { isEnabled = it }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ラベル入力
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("ラベル") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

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
