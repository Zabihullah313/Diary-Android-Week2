package com.example.expensetracker.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val persianLocale = Locale.forLanguageTag("fa-IR-u-nu-arabext")
private val arabicDiacritics = Regex(
    "[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06DC\u06DF-\u06E4\u06E7-\u06E8\u06EA-\u06ED" +
        "\u0897-\u089F\u08CA-\u08E1\u08E3-\u08FF]"
)

fun String.toPersianDigits(): String = buildString(length) {
    for (character in this@toPersianDigits) {
        append(if (character in '0'..'9') '۰' + (character - '0') else character)
    }
}

fun Int.toPersianDigits(): String = toString().toPersianDigits()

/** Produces text for comparison while leaving saved text untouched. */
fun String.normalizeForSearch(): String = replace('ي', 'ی')
    .replace('ك', 'ک')
    .replace(arabicDiacritics, "")
    .trim()
    .lowercase(Locale.ROOT)

fun formatDateTime(timestampMillis: Long): String =
    SimpleDateFormat("yyyy/MM/dd HH:mm", persianLocale)
        .format(Date(timestampMillis))
        .toPersianDigits()
