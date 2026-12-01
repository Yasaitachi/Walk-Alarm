package jp.yasaitachi.walk_stopalarm

import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import jp.yasaitachi.walk_stopalarm.data.AlarmItem
import jp.yasaitachi.walk_stopalarm.data.AlarmRepository
import jp.yasaitachi.walk_stopalarm.data.AppSettingsRepository
import jp.yasaitachi.walk_stopalarm.data.TimerItem
import jp.yasaitachi.walk_stopalarm.data.TimerRepository
import jp.yasaitachi.walk_stopalarm.data.WorldClockRepository
import jp.yasaitachi.walk_stopalarm.service.AlarmScheduler
import jp.yasaitachi.walk_stopalarm.ui.screens.AlarmAddEditBottomSheet
import jp.yasaitachi.walk_stopalarm.ui.screens.MainScreen
import jp.yasaitachi.walk_stopalarm.ui.screens.OtherScreen
import jp.yasaitachi.walk_stopalarm.ui.screens.PermissionScreen
import jp.yasaitachi.walk_stopalarm.ui.screens.StopwatchDataState
import jp.yasaitachi.walk_stopalarm.ui.screens.StopwatchScreen
import jp.yasaitachi.walk_stopalarm.ui.screens.TimerAddEditBottomSheet
import jp.yasaitachi.walk_stopalarm.ui.screens.TimerScreen
import jp.yasaitachi.walk_stopalarm.ui.screens.WorldClockScreen
import jp.yasaitachi.walk_stopalarm.ui.theme.WalkStopAlarmTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var alarmRepository: AlarmRepository
    private lateinit var timerRepository: TimerRepository
    private lateinit var worldClockRepository: WorldClockRepository
    private lateinit var appSettingsRepository: AppSettingsRepository
    private lateinit var alarmScheduler: AlarmScheduler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        alarmRepository = AlarmRepository(this)
        timerRepository = TimerRepository(this)
        worldClockRepository = WorldClockRepository(this)
        appSettingsRepository = AppSettingsRepository(this)
        alarmScheduler = AlarmScheduler(this)

        setContent {
            WalkStopAlarmTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    AppContent(
                        alarmRepository = alarmRepository,
                        timerRepository = timerRepository,
                        worldClockRepository = worldClockRepository,
                        appSettingsRepository = appSettingsRepository,
                        alarmScheduler = alarmScheduler
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AppContent(
    alarmRepository: AlarmRepository,
    timerRepository: TimerRepository,
    worldClockRepository: WorldClockRepository,
    appSettingsRepository: AppSettingsRepository,
    alarmScheduler: AlarmScheduler
) {
    val context = LocalContext.current
    val alarms by alarmRepository.alarms.collectAsState()
    val timers by timerRepository.timers.collectAsState()
    val cities by worldClockRepository.cities.collectAsState()
    val appSettings by appSettingsRepository.settings.collectAsState()

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 5 })
    val coroutineScope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf("main") }

    var showAlarmBottomSheet by remember { mutableStateOf(false) }
    var editingAlarm by remember { mutableStateOf<AlarmItem?>(null) }

    var showTimerBottomSheet by remember { mutableStateOf(false) }
    var editingTimer by remember { mutableStateOf<TimerItem?>(null) }

    val alarmSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val timerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 軽量なストップウォッチ状態
    var stopwatchState by remember { mutableStateOf(StopwatchDataState()) }

    // タイマー カウントダウン & 終了音再生処理 (リアルタイム毎秒UI更新)
    LaunchedEffect(timers) {
        val anyRunning = timers.any { it.isRunning && !it.isPaused && it.remainingSeconds > 0 }
        if (anyRunning) {
            var saveCounter = 0
            while (true) {
                delay(1000)
                var hasFinished = false
                val currentList = timerRepository.timers.value
                val updated = currentList.map { timer ->
                    if (timer.isRunning && !timer.isPaused && timer.remainingSeconds > 0) {
                        val nextSec = timer.remainingSeconds - 1
                        if (nextSec <= 0) {
                            hasFinished = true
                            try {
                                val soundUri = if (timer.soundUri.isNotEmpty()) {
                                    Uri.parse(timer.soundUri)
                                } else {
                                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                }
                                val ringtone = RingtoneManager.getRingtone(context, soundUri)
                                ringtone?.play()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            timer.copy(remainingSeconds = 0, isRunning = false, isPaused = false)
                        } else {
                            timer.copy(remainingSeconds = nextSec)
                        }
                    } else {
                        timer
                    }
                }

                // 毎秒 UI メモリ状態を更新してリアルタイムにカウントダウン表示
                timerRepository.updateTimersInMemory(updated)

                saveCounter++
                if (hasFinished || saveCounter % 5 == 0) {
                    timerRepository.saveTimers(updated)
                }

                if (updated.none { it.isRunning && !it.isPaused && it.remainingSeconds > 0 }) {
                    timerRepository.saveTimers(updated)
                    break
                }
            }
        }
    }

    // 常駐 5項目ナビゲーションバー
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 0.dp
            ) {
                val navItems = remember {
                    listOf(
                        Triple("アラーム", Icons.Default.Alarm, 0),
                        Triple("タイマー", Icons.Default.HourglassEmpty, 1),
                        Triple("世界時計", Icons.Default.Language, 2),
                        Triple("ストップウォッチ", Icons.Default.Timer, 3),
                        Triple("その他", Icons.Default.Menu, 4)
                    )
                }

                navItems.forEach { (label, icon, index) ->
                    val isSelected = pagerState.currentPage == index && currentScreen == "main"
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            currentScreen = "main"
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "permission" -> {
                    PermissionScreen(
                        onBackClick = { currentScreen = "main" }
                    )
                }
                else -> {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        beyondViewportPageCount = 1
                    ) { page ->
                        when (page) {
                            0 -> {
                                MainScreen(
                                    alarms = alarms,
                                    onAddAlarmClick = {
                                        editingAlarm = null
                                        showAlarmBottomSheet = true
                                    },
                                    onEditAlarmClick = { alarm ->
                                        editingAlarm = alarm
                                        showAlarmBottomSheet = true
                                    },
                                    onToggleAlarm = { id, enabled ->
                                        alarmRepository.toggleAlarm(id, enabled)
                                        alarms.find { it.id == id }?.let { item ->
                                            val updated = item.copy(isEnabled = enabled)
                                            if (enabled) {
                                                alarmScheduler.schedule(updated)
                                            } else {
                                                alarmScheduler.cancel(updated)
                                            }
                                        }
                                    },
                                    onDayToggled = { alarm, dayIdx ->
                                        val mutableDays = alarm.daysOfWeek.toMutableList()
                                        mutableDays[dayIdx] = !mutableDays[dayIdx]
                                        val updated = alarm.copy(daysOfWeek = mutableDays)
                                        alarmRepository.updateAlarm(updated)
                                        if (updated.isEnabled) {
                                            alarmScheduler.schedule(updated)
                                        }
                                    }
                                )
                            }
                            1 -> {
                                TimerScreen(
                                    timers = timers,
                                    onAddTimerClick = {
                                        editingTimer = null
                                        showTimerBottomSheet = true
                                    },
                                    onEditTimerClick = { timer ->
                                        editingTimer = timer
                                        showTimerBottomSheet = true
                                    },
                                    onStartTimer = { id ->
                                        timers.find { it.id == id }?.let { item ->
                                            val updated = item.copy(isRunning = true, isPaused = false)
                                            timerRepository.updateTimer(updated)
                                        }
                                    },
                                    onPauseTimer = { id ->
                                        timers.find { it.id == id }?.let { item ->
                                            val updated = item.copy(isRunning = false, isPaused = true)
                                            timerRepository.updateTimer(updated)
                                        }
                                    },
                                    onAddMinute = { id ->
                                        timers.find { it.id == id }?.let { item ->
                                            val addSecs = appSettings.timerAddMinutes * 60L
                                            val updated = item.copy(
                                                remainingSeconds = item.remainingSeconds + addSecs,
                                                initialDurationSeconds = item.initialDurationSeconds + addSecs
                                            )
                                            timerRepository.updateTimer(updated)
                                        }
                                    },
                                    onDeleteTimer = { id ->
                                        timerRepository.deleteTimer(id)
                                    },
                                    timerAddMinutes = appSettings.timerAddMinutes
                                )
                            }
                            2 -> {
                                WorldClockScreen(
                                    cities = cities,
                                    onAddCity = { worldClockRepository.addCity(it) },
                                    onDeleteCity = { worldClockRepository.deleteCity(it) }
                                )
                            }
                            3 -> {
                                StopwatchScreen(
                                    stopwatchState = stopwatchState,
                                    onStart = {
                                        stopwatchState = stopwatchState.copy(
                                            isRunning = true,
                                            startTimeMs = System.currentTimeMillis()
                                        )
                                    },
                                    onPause = {
                                        val elapsed = stopwatchState.getElapsedTimeMs()
                                        stopwatchState = stopwatchState.copy(
                                            isRunning = false,
                                            accumulatedTimeMs = elapsed
                                        )
                                    },
                                    onReset = {
                                        stopwatchState = StopwatchDataState()
                                    },
                                    onAddLap = {
                                        val elapsed = stopwatchState.getElapsedTimeMs()
                                        if (elapsed > 0) {
                                            val newLaps = stopwatchState.laps.toMutableList()
                                            newLaps.add(0, elapsed)
                                            stopwatchState = stopwatchState.copy(laps = newLaps)
                                        }
                                    }
                                )
                            }
                            4 -> {
                                OtherScreen(
                                    appSettings = appSettings,
                                    onUpdateDefaultStepCount = { appSettingsRepository.updateDefaultStepCount(it) },
                                    onUpdateTimerAddMinutes = { appSettingsRepository.updateTimerAddMinutes(it) },
                                    onUpdateDefaultSound = { title, uri -> appSettingsRepository.updateDefaultSound(title, uri) },
                                    onNavigatePermission = { currentScreen = "permission" }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // アラーム追加/編集ボトムシート
    if (showAlarmBottomSheet) {
        AlarmAddEditBottomSheet(
            sheetState = alarmSheetState,
            initialAlarm = editingAlarm,
            defaultStepCount = appSettings.defaultStepCount,
            defaultSoundTitle = appSettings.defaultSoundTitle,
            defaultSoundUri = appSettings.defaultSoundUri,
            onDismiss = { showAlarmBottomSheet = false },
            onSave = { savedAlarm ->
                if (editingAlarm != null) {
                    alarmRepository.updateAlarm(savedAlarm)
                } else {
                    alarmRepository.addAlarm(savedAlarm)
                }
                if (savedAlarm.isEnabled) {
                    alarmScheduler.schedule(savedAlarm)
                } else {
                    alarmScheduler.cancel(savedAlarm)
                }
                showAlarmBottomSheet = false
            },
            onDelete = { id ->
                alarms.find { it.id == id }?.let { alarmScheduler.cancel(it) }
                alarmRepository.deleteAlarm(id)
                showAlarmBottomSheet = false
            }
        )
    }

    // タイマー追加/編集ボトムシート
    if (showTimerBottomSheet) {
        TimerAddEditBottomSheet(
            sheetState = timerSheetState,
            initialTimer = editingTimer,
            defaultSoundTitle = appSettings.defaultSoundTitle,
            defaultSoundUri = appSettings.defaultSoundUri,
            onDismiss = { showTimerBottomSheet = false },
            onSaveTimer = { timer ->
                if (editingTimer != null) {
                    timerRepository.updateTimer(timer)
                } else {
                    timerRepository.addTimer(timer)
                }
                showTimerBottomSheet = false
            },
            onDeleteTimer = { id ->
                timerRepository.deleteTimer(id)
                showTimerBottomSheet = false
            }
        )
    }
}
