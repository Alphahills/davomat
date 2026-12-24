package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.GradeBlue
import com.example.ui.theme.GradeClear
import com.example.ui.theme.GradeGreen
import com.example.ui.theme.GradeOrange
import com.example.ui.theme.GradeRed
import com.example.ui.theme.GradeYellow
import java.util.Calendar
import java.util.Locale

object ReportDefaults {
    const val FIXED_TEACHER = "Muhammadov Botir"
    const val FIXED_CONTACT_PHONE = "Muhammadov Botir - +998972810604"
    const val DEFAULT_DATE_ISO = "2026-12-24"
    const val DEFAULT_CONTACT_TITLE = "Murojaat uchun:"
    const val DEFAULT_CONTACT_ORG = "Nufuz"
    const val DEFAULT_LESSON_TIME = "Dars vaqti:14:00-16:00"

    val STF38_STUDENTS = listOf(
        "Abduraxim Namozov",
        "Asadbek Zayniddinov",
        "E'zoza Fazliddinova",
        "Firdavs Sayfiddinov",
        "Fotima Murtazoyeva",
        "Gulchehra Ibodova",
        "Iroda Ibodova",
        "Jamshid Hoshimov",
        "Malika Shokirova",
        "Marjona Narzullayeva",
        "Mushtariy Luqmonova",
        "Shahnoza Rajabova",
        "Shaxboz Salomov",
        "Shaxzoda Yusupova",
        "Temurbek Ikromov",
        "Zuxra Murtazoyeva",
    )

    val STF40_STUDENTS = listOf(
        "Charosxon Rasulova",
        "Dinara Ibragimova",
        "Diyor Zaripov",
        "Diyorbek Vahobov",
        "Durdona Nosirova",
        "Ilyos Ilhomov",
        "Jamshid Abdurahmonov",
        "Maftuna Dilmurodova",
        "Shoxjahon Boboqulov",
        "Temur Sayfullayev",
        "Tohirbek Tohirov",
        "Xushnud Dilmurodov",
    )
}

enum class GradeColor(
    val key: String,
    val cellText: String,
    val shortTitle: String,
    val shortSub: String,
    val popoverLabel: String,
    val colorInt: Int,
    val composeColor: Color,
    val isAbsenceStatus: Boolean = false,
) {
    GREEN(
        key = "green",
        cellText = "A'lo",
        shortTitle = "Yashil",
        shortSub = "A'lo",
        popoverLabel = "Yashil — A'lo",
        colorInt = 0xFF92D050.toInt(),
        composeColor = GradeGreen,
    ),
    YELLOW(
        key = "yellow",
        cellText = "O'rtacha",
        shortTitle = "Sariq",
        shortSub = "O'rtacha",
        popoverLabel = "Sariq — O'rtacha",
        colorInt = 0xFFFFFF00.toInt(),
        composeColor = GradeYellow,
    ),
    RED(
        key = "red",
        cellText = "Qoniqarsiz",
        shortTitle = "Qizil",
        shortSub = "Qoniqarsiz",
        popoverLabel = "Qizil — Qoniqarsiz",
        colorInt = 0xFFFF0000.toInt(),
        composeColor = GradeRed,
    ),
    BLUE(
        key = "blue",
        cellText = "Darsga sababsiz kelmagan",
        shortTitle = "Ko'k",
        shortSub = "Sababsiz",
        popoverLabel = "Ko'k — Sababsiz kelmagan",
        colorInt = 0xFF2E75B6.toInt(),
        composeColor = GradeBlue,
        isAbsenceStatus = true,
    ),
    ORANGE(
        key = "orange",
        cellText = "Darsda yo'q, lekin ogohlantirgan",
        shortTitle = "To'q sariq",
        shortSub = "Ogohlantirgan",
        popoverLabel = "To'q sariq — Ogohlantirgan",
        colorInt = 0xFFFFC000.toInt(),
        composeColor = GradeOrange,
        isAbsenceStatus = true,
    ),
    CLEAR(
        key = "clear",
        cellText = "",
        shortTitle = "Tozalash",
        shortSub = "Oq",
        popoverLabel = "Tozalash (Oq)",
        colorInt = 0xFFFFFFFF.toInt(),
        composeColor = GradeClear,
    );

    companion object {
        fun fromKey(key: String?): GradeColor = entries.firstOrNull { it.key == key } ?: CLEAR
    }
}

enum class SkillType(val displayHeader: String, val shortLabel: String) {
    PERFORMANCE("Performance", "Performance"),
    VOCABULARY("vocabulary", "Vocabulary"),
    LISTENING("Listening", "Listening"),
    WRITING("Writing", "Writing"),
}

data class StudentRecord(
    val id: Long,
    val groupId: Long,
    val name: String,
    val sortOrder: Int,
    val status: String, // "normal", "blue", "orange"
    val performance: GradeColor,
    val vocabulary: GradeColor,
    val listening: GradeColor,
    val writing: GradeColor,
) {
    val isAbsent: Boolean
        get() = status == GradeColor.BLUE.key || status == GradeColor.ORANGE.key

    val absenceGrade: GradeColor?
        get() = when (status) {
            GradeColor.BLUE.key -> GradeColor.BLUE
            GradeColor.ORANGE.key -> GradeColor.ORANGE
            else -> null
        }

    fun skillValue(skill: SkillType): GradeColor = when (skill) {
        SkillType.PERFORMANCE -> performance
        SkillType.VOCABULARY -> vocabulary
        SkillType.LISTENING -> listening
        SkillType.WRITING -> writing
    }
}

data class ReportGroup(
    val id: Long,
    val name: String,
    val dateIso: String,
    val contactTitle: String,
    val contactOrg: String,
    val lessonTime: String,
    val students: List<StudentRecord>,
) {
    val teacherName: String get() = ReportDefaults.FIXED_TEACHER
    val contactPhone: String get() = ReportDefaults.FIXED_CONTACT_PHONE
    val displayDate: String get() = formatIsoToDisplay(dateIso)
    val absentCount: Int get() = students.count { it.isAbsent }
    val gradedCount: Int get() = students.count { st ->
        !st.isAbsent && (
            st.performance != GradeColor.CLEAR ||
                st.vocabulary != GradeColor.CLEAR ||
                st.listening != GradeColor.CLEAR ||
                st.writing != GradeColor.CLEAR
            )
    }
}

fun formatIsoToDisplay(isoStr: String?): String {
    if (isoStr == null || !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(isoStr)) {
        return "24/12/2026"
    }
    val parts = isoStr.split("-")
    return "${parts[2]}/${parts[1]}/${parts[0]}"
}

fun isoToUtcMillis(isoStr: String): Long {
    val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    cal.clear()
    val parts = isoStr.split("-")
    if (parts.size == 3) {
        val year = parts[0].toIntOrNull() ?: 2026
        val month = (parts[1].toIntOrNull() ?: 12) - 1
        val day = parts[2].toIntOrNull() ?: 24
        cal.set(year, month, day, 0, 0, 0)
    }
    return cal.timeInMillis
}

fun utcMillisToIso(millis: Long): String {
    val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    cal.timeInMillis = millis
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH) + 1
    val d = cal.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
}

fun getTodayIso(): String {
    val cal = Calendar.getInstance()
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH) + 1
    val d = cal.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
}
