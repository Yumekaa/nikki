package app.lifelog.nikki.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.lifelog.nikki.presentation.chat.TodayChatMessageRole
import app.lifelog.nikki.presentation.chat.TodayChatMessageUi

@Composable
fun NikkiMessageBubble(
    message: TodayChatMessageUi,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == TodayChatMessageRole.User
    val bubbleColor = if (isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = if (isUser) {
                Modifier.widthIn(max = 280.dp)
            } else {
                Modifier.fillMaxWidth()
            },
            color = bubbleColor,
            shape = RoundedCornerShape(if (isUser) 8.dp else 4.dp)
        ) {
            if (isUser) {
                Text(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor
                )
            } else {
                NikkiMarkdownText(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    markdown = message.text,
                    style = MaterialTheme.typography.bodyLarge.copy(color = textColor)
                )
            }
        }
    }
}
