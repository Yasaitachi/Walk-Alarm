package jp.yasaitachi.walk_stopalarm.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ConnectedButtonGroup(
    leftText: String,
    rightText: String,
    onLeftClick: () -> Unit,
    onRightClick: () -> Unit,
    modifier: Modifier = Modifier,
    leftElevated: Boolean = true,
    rightFilled: Boolean = true
) {
    Row(modifier = modifier) {
        // 左ボタン: 外側(左)は丸(28dp), 内側(右)は小(8dp)
        val leftShape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 8.dp, bottomEnd = 8.dp)
        val rightShape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 28.dp, bottomEnd = 28.dp)

        if (leftElevated) {
            ElevatedButton(
                onClick = onLeftClick,
                shape = leftShape,
                modifier = Modifier.height(44.dp)
            ) {
                Text(text = leftText)
            }
        } else {
            Button(
                onClick = onLeftClick,
                shape = leftShape,
                modifier = Modifier.height(44.dp)
            ) {
                Text(text = leftText)
            }
        }

        Spacer(modifier = Modifier.width(3.dp))

        if (rightFilled) {
            Button(
                onClick = onRightClick,
                shape = rightShape,
                modifier = Modifier.height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = rightText)
            }
        } else {
            ElevatedButton(
                onClick = onRightClick,
                shape = rightShape,
                modifier = Modifier.height(44.dp)
            ) {
                Text(text = rightText)
            }
        }
    }
}
