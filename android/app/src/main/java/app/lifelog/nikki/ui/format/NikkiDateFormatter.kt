package app.lifelog.nikki.ui.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FullDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", Locale.JAPAN)

fun LocalDate.formatNikkiFullDate(): String = format(FullDateFormatter)
