package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CalendarDayItem(
    val dateIso: String,
    val dayOfWeekShort: String,
    val dayNumber: String,
    val monthShort: String,
    val isToday: Boolean,
    val friendlyLabel: String
)

object DateUtils {
    private val ptLocale = Locale.forLanguageTag("pt-PT")

    private fun isoFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun displayShortFormat(): SimpleDateFormat =
        SimpleDateFormat("dd/MM/yyyy", ptLocale)

    private fun monthShortFormat(): SimpleDateFormat =
        SimpleDateFormat("MMM", ptLocale)

    fun dateIsoWithOffset(daysFromToday: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysFromToday)
        return isoFormat().format(cal.time)
    }

    fun addDaysToIso(baseIso: String, days: Int): String {
        return try {
            val todayCal = Calendar.getInstance()
            val parsed = isoFormat().parse(baseIso)
            val baseCal = Calendar.getInstance().apply {
                if (parsed != null) time = parsed
            }
            // If already expired, renew starting from today
            val startCal = if (baseCal.before(todayCal)) todayCal else baseCal
            startCal.add(Calendar.DAY_OF_YEAR, days)
            isoFormat().format(startCal.time)
        } catch (_: Exception) {
            dateIsoWithOffset(days)
        }
    }

    fun formatDateNumeric(dateIso: String): String {
        return try {
            val parsed = isoFormat().parse(dateIso) ?: return dateIso
            displayShortFormat().format(parsed)
        } catch (_: Exception) {
            dateIso
        }
    }

    fun buildCenteredWeek(daysBefore: Int = 2, daysAfter: Int = 4): List<CalendarDayItem> {
        val list = mutableListOf<CalendarDayItem>()
        for (offset in -daysBefore..daysAfter) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            val iso = isoFormat().format(cal.time)
            val dowShort = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "DOM"
                Calendar.MONDAY -> "SEG"
                Calendar.TUESDAY -> "TER"
                Calendar.WEDNESDAY -> "QUA"
                Calendar.THURSDAY -> "QUI"
                Calendar.FRIDAY -> "SEX"
                Calendar.SATURDAY -> "SÁB"
                else -> ""
            }
            val dayNum = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
            val monthRaw = monthShortFormat().format(cal.time).replace(".", "")
            val month = monthRaw.replaceFirstChar { it.uppercase(ptLocale) }
            val friendly = when (offset) {
                -1 -> "Ontem"
                0 -> "Hoje"
                1 -> "Amanhã"
                else -> "$dowShort, $dayNum $month"
            }
            list.add(
                CalendarDayItem(
                    dateIso = iso,
                    dayOfWeekShort = dowShort,
                    dayNumber = dayNum,
                    monthShort = month,
                    isToday = offset == 0,
                    friendlyLabel = friendly
                )
            )
        }
        return list
    }

    fun formatFriendlyDate(dateIso: String): String {
        val today = dateIsoWithOffset(0)
        val tomorrow = dateIsoWithOffset(1)
        val yesterday = dateIsoWithOffset(-1)
        return when (dateIso) {
            today -> "Hoje"
            tomorrow -> "Amanhã"
            yesterday -> "Ontem"
            else -> {
                try {
                    val parsed = isoFormat().parse(dateIso) ?: return dateIso
                    val cal = Calendar.getInstance().apply { time = parsed }
                    val dow = when (cal.get(Calendar.DAY_OF_WEEK)) {
                        Calendar.SUNDAY -> "Dom"
                        Calendar.MONDAY -> "Seg"
                        Calendar.TUESDAY -> "Ter"
                        Calendar.WEDNESDAY -> "Qua"
                        Calendar.THURSDAY -> "Qui"
                        Calendar.FRIDAY -> "Sex"
                        Calendar.SATURDAY -> "Sáb"
                        else -> ""
                    }
                    val day = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
                    val month = monthShortFormat().format(parsed).replace(".", "")
                        .replaceFirstChar { it.uppercase(ptLocale) }
                    "$dow, $day $month"
                } catch (_: Exception) {
                    dateIso
                }
            }
        }
    }

    fun currentHeaderDate(): String {
        val cal = Calendar.getInstance()
        val fmt = SimpleDateFormat("EEEE, dd 'de' MMMM", ptLocale)
        return fmt.format(cal.time).replaceFirstChar { it.uppercase(ptLocale) }
    }

    fun nowShortLabel(): String {
        val cal = Calendar.getInstance()
        val fmt = SimpleDateFormat("dd/MM • HH:mm", ptLocale)
        return fmt.format(cal.time)
    }
}
