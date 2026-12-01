package jp.yasaitachi.walk_stopalarm.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.yasaitachi.walk_stopalarm.data.AppSettings
import jp.yasaitachi.walk_stopalarm.ui.components.SoundPickerBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherScreen(
    appSettings: AppSettings,
    onUpdateDefaultStepCount: (Int) -> Unit,
    onUpdateTimerAddMinutes: (Int) -> Unit,
    onUpdateDefaultSound: (String, String) -> Unit,
    onNavigatePermission: () -> Unit
) {
    val context = LocalContext.current

    var stepCountText by remember { mutableStateOf(appSettings.defaultStepCount.toString()) }
    var timerAddMinText by remember { mutableStateOf(appSettings.timerAddMinutes.toString()) }
    var defaultSoundTitle by remember { mutableStateOf(appSettings.defaultSoundTitle) }
    var defaultSoundUri by remember { mutableStateOf(appSettings.defaultSoundUri) }

    var showContactDialog by remember { mutableStateOf(false) }
    var showGithubDialog by remember { mutableStateOf(false) }
    var showDocDialog by remember { mutableStateOf(false) }
    var initialDocTab by remember { mutableIntStateOf(0) } // 0: 利用規約, 1: プライバシーポリシー

    var isLicenseExpanded by remember { mutableStateOf(false) }

    var showSoundPicker by remember { mutableStateOf(false) }
    val soundPickerState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val supportEmail = "yasaitachi.dev@gmail.com"
    val githubIssuesUrl = "https://github.com/" // 将来的にリポジトリのIssues URLを設定可能

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("その他", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Menu, contentDescription = null)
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // グループ 1: アプリ設定
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "基本設定",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    HorizontalDivider()

                    // 権限設定への導線ボタン
                    Button(
                        onClick = onNavigatePermission,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("権限・動作安定化設定を開く", fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider()

                    // 歩数の初期値
                    Text(
                        text = "歩数の初期値",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = stepCountText,
                        onValueChange = {
                            stepCountText = it.filter { c -> c.isDigit() }
                            val valInt = stepCountText.toIntOrNull() ?: 10
                            onUpdateDefaultStepCount(valInt)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.DirectionsWalk, contentDescription = null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    )

                    // タイマー時間追加増加値
                    Text(
                        text = "タイマー時間追加増加値（分）",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = timerAddMinText,
                        onValueChange = {
                            timerAddMinText = it.filter { c -> c.isDigit() }
                            val valInt = timerAddMinText.toIntOrNull() ?: 1
                            onUpdateTimerAddMinutes(valInt)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Add, contentDescription = null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    )

                    // アラーム音/タイマー音の初期値
                    Text(
                        text = "アラーム音/タイマー音の初期値",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSoundPicker = true }
                            .padding(vertical = 6.dp),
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
                                text = defaultSoundTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "タップして試聴・選択",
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
                }
            }

            // グループ 2: 利用規約 & プライバシーポリシー (リファインデザイン)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "法的情報",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    HorizontalDivider()

                    // 利用規約行
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                initialDocTab = 0
                                showDocDialog = true
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Checklist,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "利用規約",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }

                    HorizontalDivider()

                    // プライバシーポリシー行
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                initialDocTab = 1
                                showDocDialog = true
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PrivacyTip,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "プライバシーポリシー",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            // グループ 3: お問い合わせ & サポート
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "お問い合わせ",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    HorizontalDivider()

                    // メールでお問い合わせカード
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showContactDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "メールでお問い合わせ",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "メールまたはアドレスコピー",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // GitHub Issues 対応カード (新規追加)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showGithubDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.BugReport,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "GitHub Issues で要望・不具合報告",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "開発コミュニティへ課題・アイデアを投稿",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }

            // ライセンス表示カード
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isLicenseExpanded = !isLicenseExpanded },
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Google Material Symbols",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    AnimatedVisibility(visible = isLicenseExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Text(
                                text = """
Material Symbols by Google
Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
                                """.trimIndent(),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // 詳細・読みやすい利用規約/プライバシーポリシーダイアログ (新表示方法)
        if (showDocDialog) {
            TermsAndPrivacyDialog(
                initialTab = initialDocTab,
                onDismiss = { showDocDialog = false }
            )
        }

        // GitHub Issues 用ダイアログ
        if (showGithubDialog) {
            AlertDialog(
                onDismissRequest = { showGithubDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.BugReport,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = { Text("GitHub Issues", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                text = {
                    Text(
                        text = "GitHub の Issue ページでバグ報告や機能改善リクエストの提出を行うことができます。\n外部ブラウザで開きますか？",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(githubIssuesUrl))
                                context.startActivity(intent)
                                showGithubDialog = false
                            } catch (e: Exception) {
                                Toast.makeText(context, "ページを開けませんでした", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("GitHubを開く")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showGithubDialog = false }) {
                        Text("キャンセル")
                    }
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        }

        // メールお問い合わせ用ダイアログ
        if (showContactDialog) {
            AlertDialog(
                onDismissRequest = { showContactDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = { Text("お問い合わせ", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "以下のサポートメールアドレスへお問い合わせください。",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            )
                        ) {
                            Text(
                                text = supportEmail,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                },
                confirmButton = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:$supportEmail")
                                        putExtra(Intent.EXTRA_SUBJECT, "歩いてストップめざまし お問い合わせ")
                                    }
                                    context.startActivity(intent)
                                    showContactDialog = false
                                } catch (e: Exception) {
                                    Toast.makeText(context, "メールアプリが起動できませんでした", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("メールアプリを起動")
                        }

                        FilledTonalButton(
                            onClick = {
                                try {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Support Email", supportEmail)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "メールアドレスをコピーしました", Toast.LENGTH_SHORT).show()
                                    showContactDialog = false
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("アドレスをコピー")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showContactDialog = false }) {
                        Text("キャンセル")
                    }
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        }

        // サウンドピッカーボトムシート
        if (showSoundPicker) {
            SoundPickerBottomSheet(
                sheetState = soundPickerState,
                currentSoundTitle = defaultSoundTitle,
                currentSoundUri = defaultSoundUri,
                onDismiss = { showSoundPicker = false },
                onSoundSelected = { title, uri ->
                    defaultSoundTitle = title
                    defaultSoundUri = uri
                    onUpdateDefaultSound(title, uri)
                }
            )
        }
    }
}

// 利用規約 & プライバシーポリシー 詳細閲覧用ダイアログ
@Composable
fun TermsAndPrivacyDialog(
    initialTab: Int,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }

    val termsText = """
【利用規約】

第1条（適用）
本規約は、本アプリ「歩いてストップめざまし」（以下「本アプリ」）の利用条件を定めるものです。ユーザーは本アプリをダウンロードまたは利用することにより、本規約に同意したものとみなされます。

第2条（サービス内容および利用原則）
1. 本アプリは、歩行検出によりアラームを停止する目覚まし機能、タイマー機能、世界時計、ストップウォッチ機能を提供するツールアプリです。
2. ユーザーは自己の責任において本アプリを使用するものとします。

第3条（禁止事項）
ユーザーは以下の行為を行ってはなりません。
・本アプリの不正リバースエンジニアリング、改変、または再配布行為
・本アプリの誤作動を誘発するような不正操作行為

第4条（免責事項）
1. 開発者は、本アプリの不具合、動作中断、端末のバッテリー切れ、センサーの検知精度の個体差等により生じた損害（遅刻、通知の未到達等を含む）について、一切の責任を負いません。
2. アラーム音の音量およびセンサー感度は、端末の設定や動作状況に応じて調整してご使用ください。

第5条（規約の変更）
開発者は、必要と判断した場合にはユーザーに予告なく本規約を変更することができるものとします。
    """.trimIndent()

    val privacyText = """
【プライバシーポリシー】

1. 取得する情報および権限の利用目的
本アプリでは、以下の端末権限および機能を利用します：
・通知権限 (POST_NOTIFICATIONS): アラームやタイマーの完了通知を表示するために利用します。
・身体活動権限 (ACTIVITY_RECOGNITION) およびセンサー: 歩行動作を検知しアラームを停止するために利用します。
・ストレージ/音声アクセス: アラーム音・タイマー音の試聴および選択機能のために利用します。

2. 個人情報の収集および第三者提供
・本アプリは、ユーザーの個人情報（氏名、電話番号、位置情報等）をサーバー等へ送信・収集することは一切ありません。
・サポート窓口（メールやお問い合わせ）を通じてユーザーから直接ご提供いただいた情報（返信用メールアドレス等）は、お問い合わせへの対応目的のみに使用し、第三者へ提供することはありません。

3. データの保存
本アプリのアラーム設定、タイマー設定、世界時計リスト、アプリ設定はすべて端末内のローカル領域（SharedPreferences）に安全に保存されます。

4. お問い合わせ窓口
本ポリシーに関するお問い合わせは、サポート窓口 (yasaitachi.dev@gmail.com) までご連絡ください。
    """.trimIndent()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (selectedTab == 0) "利用規約" else "プライバシーポリシー",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("利用規約", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("プライバシー", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (selectedTab == 0) termsText else privacyText,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("同意して閉じる")
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
}
