package app.lifelog.nikki.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

@Composable
internal fun SystemPromptEditor(
    systemPrompt: String,
    hasUnsavedChanges: Boolean,
    canSave: Boolean,
    onSystemPromptChange: (String) -> Unit,
    onResetClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "基本方針",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = onResetClick) {
                Text(text = "初期値に戻す")
            }
        }
        Text(
            text = if (hasUnsavedChanges) "未保存の変更あり" else "保存済み",
            style = MaterialTheme.typography.bodySmall,
            color = if (hasUnsavedChanges) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = systemPrompt,
            onValueChange = onSystemPromptChange,
            minLines = 8,
            maxLines = 16,
            textStyle = MaterialTheme.typography.bodyMedium,
            shape = RoundedCornerShape(8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                enabled = canSave,
                shape = RoundedCornerShape(8.dp),
                onClick = onSaveClick
            ) {
                Text(text = "保存")
            }
        }
    }
}
