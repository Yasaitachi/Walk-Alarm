package jp.yasaitachi.walk_stopalarm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.yasaitachi.walk_stopalarm.data.AlarmItem
import jp.yasaitachi.walk_stopalarm.ui.components.ConnectedChipGroup

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    alarms: List<AlarmItem>,
    onAddAlarmClick: () -> Unit,
    onEditAlarmClick: (AlarmItem) -> Unit,
    onToggleAlarm: (String, Boolean) -> Unit,
    onDayToggled: (AlarmItem, Int) -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("アラーム", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Alarm, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddAlarmClick,
                icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                text = { Text("作成") },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    ) { paddingValues ->
        if (alarms.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "アラームがありません。「作成」から追加してください。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmBoxCard(
                        alarm = alarm,
                        onCardClick = { onEditAlarmClick(alarm) },
                        onToggle = { enabled -> onToggleAlarm(alarm.id, enabled) },
                        onDayToggled = { dayIdx -> onDayToggled(alarm, dayIdx) }
                    )
                }
            }
        }
    }
}

@Composable
fun AlarmBoxCard(
    alarm: AlarmItem,
    onCardClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDayToggled: (Int) -> Unit
) {
    // 380x148dp ボックス (背景 surfaceContainerHigh, 角丸 28dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .clickable { onCardClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 上部：太字テキスト「06:00」（45sp）、directions_walk トーナルアイコンボタン（32dp / M3 XS）、太字テキスト「10 歩」（22sp）、スイッチ（初期状態ON）横一列（縦中央揃え、スイッチは右端まで伸ばす）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = alarm.formatTime(),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    if (alarm.isWalkToStop) {
                        FilledTonalIconButton(
                            onClick = {},
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsWalk,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "${alarm.stepCount} 歩",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Switch(
                        checked = alarm.isEnabled,
                        onCheckedChange = onToggle
                    )
                }

                // 中央付近：「土」「月」「火」「水」「木」「金」「土」チップグループ
                ConnectedChipGroup(
                    daysOfWeek = alarm.daysOfWeek,
                    onDayToggled = onDayToggled,
                    modifier = Modifier.fillMaxWidth()
                )

                // 下部の中央：music_note トーナルアイコンボタン（40dp / M3 S）、テキスト「端末標準のアラーム音」（22sp）横一列
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = {},
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = alarm.soundTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
