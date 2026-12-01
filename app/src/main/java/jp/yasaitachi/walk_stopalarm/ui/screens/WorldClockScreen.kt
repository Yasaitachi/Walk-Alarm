package jp.yasaitachi.walk_stopalarm.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.yasaitachi.walk_stopalarm.data.WorldClockItem
import kotlinx.coroutines.delay
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldClockScreen(
    cities: List<WorldClockItem>,
    onAddCity: (WorldClockItem) -> Unit,
    onDeleteCity: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    // 1秒ごとに更新
    var ticker by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            ticker++
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("世界時計", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Language, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("都市を追加") },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    ) { paddingValues ->
        if (cities.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "都市が登録されていません。「都市を追加」から追加してください。",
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
                items(cities, key = { it.id }) { city ->
                    WorldClockCard(
                        item = city,
                        ticker = ticker,
                        onDelete = { onDeleteCity(city.id) }
                    )
                }
            }
        }

        if (showAddDialog) {
            AddCityDialog(
                onDismiss = { showAddDialog = false },
                onSelectCity = { selectedCity ->
                    onAddCity(selectedCity)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun WorldClockCard(
    item: WorldClockItem,
    ticker: Long,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.cityName,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    FilledTonalIconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "削除",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.getTimeDifference(),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = item.getFormattedTime(),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun AddCityDialog(
    onDismiss: () -> Unit,
    onSelectCity: (WorldClockItem) -> Unit
) {
    // 世界各国の主要都市ラインナップを大幅拡張
    val availableCities = remember {
        listOf(
            // アジア・東南アジア
            WorldClockItem(UUID.randomUUID().toString(), "日本 - 東京", "Asia/Tokyo"),
            WorldClockItem(UUID.randomUUID().toString(), "日本 - 大阪", "Asia/Tokyo"),
            WorldClockItem(UUID.randomUUID().toString(), "韓国 - ソウル", "Asia/Seoul"),
            WorldClockItem(UUID.randomUUID().toString(), "中国 - 北京", "Asia/Shanghai"),
            WorldClockItem(UUID.randomUUID().toString(), "中国 - 上海", "Asia/Shanghai"),
            WorldClockItem(UUID.randomUUID().toString(), "香港", "Asia/Hong_Kong"),
            WorldClockItem(UUID.randomUUID().toString(), "台湾 - 台北", "Asia/Taipei"),
            WorldClockItem(UUID.randomUUID().toString(), "シンガポール", "Asia/Singapore"),
            WorldClockItem(UUID.randomUUID().toString(), "タイ - バンコク", "Asia/Bangkok"),
            WorldClockItem(UUID.randomUUID().toString(), "ベトナム - ハノイ", "Asia/Bangkok"),
            WorldClockItem(UUID.randomUUID().toString(), "フィリピン - マニラ", "Asia/Manila"),
            WorldClockItem(UUID.randomUUID().toString(), "インドネシア - ジャカルタ", "Asia/Jakarta"),
            WorldClockItem(UUID.randomUUID().toString(), "マレーシア - クアラルンプール", "Asia/Kuala_Lumpur"),
            WorldClockItem(UUID.randomUUID().toString(), "インド - デリー", "Asia/Kolkata"),
            WorldClockItem(UUID.randomUUID().toString(), "インド - ムンバイ", "Asia/Kolkata"),

            // 中東
            WorldClockItem(UUID.randomUUID().toString(), "UAE - ドバイ", "Asia/Dubai"),
            WorldClockItem(UUID.randomUUID().toString(), "UAE - アブダビ", "Asia/Dubai"),
            WorldClockItem(UUID.randomUUID().toString(), "カタール - ドーハ", "Asia/Qatar"),
            WorldClockItem(UUID.randomUUID().toString(), "サウジアラビア - リヤド", "Asia/Riyadh"),
            WorldClockItem(UUID.randomUUID().toString(), "トルコ - イスタンブール", "Europe/Istanbul"),

            // ヨーロッパ
            WorldClockItem(UUID.randomUUID().toString(), "イギリス - ロンドン", "Europe/London"),
            WorldClockItem(UUID.randomUUID().toString(), "フランス - パリ", "Europe/Paris"),
            WorldClockItem(UUID.randomUUID().toString(), "ドイツ - ベルリン", "Europe/Berlin"),
            WorldClockItem(UUID.randomUUID().toString(), "イタリア - ローマ", "Europe/Rome"),
            WorldClockItem(UUID.randomUUID().toString(), "スペイン - マドリード", "Europe/Madrid"),
            WorldClockItem(UUID.randomUUID().toString(), "オランダ - アムステルダム", "Europe/Amsterdam"),
            WorldClockItem(UUID.randomUUID().toString(), "スイス - チューリッヒ", "Europe/Zurich"),
            WorldClockItem(UUID.randomUUID().toString(), "オーストリア - ウィーン", "Europe/Vienna"),
            WorldClockItem(UUID.randomUUID().toString(), "ギリシャ - アテネ", "Europe/Athens"),
            WorldClockItem(UUID.randomUUID().toString(), "ロシア - モスクワ", "Europe/Moscow"),

            // 北米・中南米
            WorldClockItem(UUID.randomUUID().toString(), "アメリカ - ニューヨーク", "America/New_York"),
            WorldClockItem(UUID.randomUUID().toString(), "アメリカ - ワシントンD.C.", "America/New_York"),
            WorldClockItem(UUID.randomUUID().toString(), "アメリカ - シカゴ", "America/Chicago"),
            WorldClockItem(UUID.randomUUID().toString(), "アメリカ - ロサンゼルス", "America/Los_Angeles"),
            WorldClockItem(UUID.randomUUID().toString(), "アメリカ - サンフランシスコ", "America/Los_Angeles"),
            WorldClockItem(UUID.randomUUID().toString(), "アメリカ - ホノルル", "Pacific/Honolulu"),
            WorldClockItem(UUID.randomUUID().toString(), "カナダ - バンクーバー", "America/Vancouver"),
            WorldClockItem(UUID.randomUUID().toString(), "カナダ - トロン ト", "America/Toronto"),
            WorldClockItem(UUID.randomUUID().toString(), "メキシコ - メキシコシティ", "America/Mexico_City"),
            WorldClockItem(UUID.randomUUID().toString(), "ブラジル - サンパウロ", "America/Sao_Paulo"),
            WorldClockItem(UUID.randomUUID().toString(), "アルゼンチン - ブエノスアイレス", "America/Buenos_Aires"),

            // オセアニア・太平洋
            WorldClockItem(UUID.randomUUID().toString(), "オーストラリア - シドニー", "Australia/Sydney"),
            WorldClockItem(UUID.randomUUID().toString(), "オーストラリア - メルボルン", "Australia/Melbourne"),
            WorldClockItem(UUID.randomUUID().toString(), "ニュージーランド - オークランド", "Pacific/Auckland"),
            WorldClockItem(UUID.randomUUID().toString(), "グアム", "Pacific/Guam"),

            // アフリカ
            WorldClockItem(UUID.randomUUID().toString(), "エジプト - カイロ", "Africa/Cairo"),
            WorldClockItem(UUID.randomUUID().toString(), "南アフリカ - ヨハネスブルグ", "Africa/Johannesburg"),
            WorldClockItem(UUID.randomUUID().toString(), "ケニア - ナイロビ", "Africa/Nairobi")
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    val filteredCities = availableCities.filter {
        it.cityName.contains(searchQuery, ignoreCase = true) ||
                it.timeZoneId.contains(searchQuery, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("都市・国を追加", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.height(360.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("国名・都市名で検索") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredCities) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCity(city) }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = city.cityName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = city.timeZoneId,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("キャンセル")
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
}
