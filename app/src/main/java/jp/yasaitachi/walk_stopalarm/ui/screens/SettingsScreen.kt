package jp.yasaitachi.walk_stopalarm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import jp.yasaitachi.walk_stopalarm.data.AppSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appSettings: AppSettings,
    onUpdateTimerAddMinutes: (Int) -> Unit,
    onUpdateDefaultStepCount: (Int) -> Unit,
    onUpdateDefaultAutoStopSeconds: (Int) -> Unit,
    onBackClick: () -> Unit,
    onNavigatePermission: () -> Unit,
    onNavigateLicense: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    var timerAddMinText by remember { mutableStateOf(appSettings.timerAddMinutes.toString()) }
    var stepCountText by remember { mutableStateOf(appSettings.defaultStepCount.toString()) }
    var autoStopSecText by remember { mutableStateOf(appSettings.defaultAutoStopSeconds.toString()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("設定", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "戻る")
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("権限設定") },
                            onClick = {
                                showMenu = false
                                onNavigatePermission()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("ライセンス表示") },
                            onClick = {
                                showMenu = false
                                onNavigateLicense()
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 380x220dp ボックス (背景 surfaceContainerHigh, 角丸 28dp)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceAround
                ) {
                    // タイマー加算時間設定
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("タイマー加算量（分）", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text("「1:00」ボタンでの追加分量", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedTextField(
                            value = timerAddMinText,
                            onValueChange = {
                                timerAddMinText = it.filter { c -> c.isDigit() }
                                val v = timerAddMinText.toIntOrNull() ?: 1
                                onUpdateTimerAddMinutes(v.coerceAtLeast(1))
                            },
                            modifier = Modifier.height(52.dp).fillMaxWidth(0.35f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    HorizontalDivider()

                    // デフォルト歩数設定
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("標準の歩数目標", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text("アラーム追加時の初期値", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedTextField(
                            value = stepCountText,
                            onValueChange = {
                                stepCountText = it.filter { c -> c.isDigit() }
                                val v = stepCountText.toIntOrNull() ?: 10
                                onUpdateDefaultStepCount(v.coerceAtLeast(1))
                            },
                            modifier = Modifier.height(52.dp).fillMaxWidth(0.35f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }
    }
}
