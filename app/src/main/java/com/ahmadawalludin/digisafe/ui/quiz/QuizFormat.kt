package com.ahmadawalludin.digisafe.ui.quiz

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Contoh hasil: "8 Des 2026, 06:25" (mengikuti zona waktu perangkat). */
fun formatDateTime(millis: Long): String =
    SimpleDateFormat("d MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")).format(Date(millis))
