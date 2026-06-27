package app.lifelog.nikki.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun NikkiMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge
) {
    val lines = markdown.lines()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        lines.forEach { line ->
            MarkdownLine(
                line = line,
                style = style
            )
        }
    }
}

@Composable
private fun MarkdownLine(
    line: String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val trimmedLine = line.trim()

    when {
        trimmedLine.isEmpty() -> {
            Spacer(modifier = Modifier.height(6.dp))
        }

        trimmedLine.startsWith("- ") -> {
            Row(modifier = modifier) {
                Text(
                    text = "•",
                    style = style
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    modifier = Modifier.weight(1f),
                    text = parseBold(trimmedLine.removePrefix("- ").trim()),
                    style = style
                )
            }
        }

        trimmedLine.startsWith(">") -> {
            Text(
                modifier = modifier.padding(start = 8.dp),
                text = parseBold(trimmedLine.removePrefix(">").trim()),
                style = style.copy(fontStyle = FontStyle.Italic)
            )
        }

        else -> {
            Text(
                modifier = modifier,
                text = parseBold(line),
                style = style
            )
        }
    }
}

private fun parseBold(text: String): AnnotatedString = buildAnnotatedString {
    var cursor = 0

    while (cursor < text.length) {
        val start = text.indexOf("**", startIndex = cursor)
        if (start == -1) {
            append(text.substring(cursor))
            break
        }

        append(text.substring(cursor, start))
        val end = text.indexOf("**", startIndex = start + 2)
        if (end == -1) {
            append(text.substring(start))
            break
        }

        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
        append(text.substring(start + 2, end))
        pop()
        cursor = end + 2
    }
}
