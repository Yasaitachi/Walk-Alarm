package jp.yasaitachi.walk_stopalarm.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import jp.yasaitachi.walk_stopalarm.data.TimerItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerAddBottomSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onAddTimer: (TimerItem) -> Unit
) {
    TimerAddEditBottomSheet(
        sheetState = sheetState,
        initialTimer = null,
        onDismiss = onDismiss,
        onSaveTimer = onAddTimer
    )
}
