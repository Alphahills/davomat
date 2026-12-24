package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GradeColor
import com.example.data.model.ReportGroup
import com.example.data.model.SkillType
import com.example.data.model.StudentRecord
import com.example.ui.theme.ExcelBlack
import com.example.ui.theme.ExcelBorderBlack
import com.example.ui.theme.ExcelHeaderBlue
import com.example.ui.theme.ExcelWhite
import kotlin.math.max

private val COL_TEACHER = 64.dp
private val COL_NUM = 44.dp
private val COL_STUDENT = 200.dp
private val COL_SKILL = 104.dp
private val COL_SKILLS_MERGED = COL_SKILL * 4
private val COL_GROUP = 84.dp
private val COL_ACTIONS = 96.dp
private val TABLE_DATA_WIDTH = COL_NUM + COL_STUDENT + COL_SKILLS_MERGED + COL_GROUP
private val TABLE_TOTAL_WIDTH = COL_TEACHER + TABLE_DATA_WIDTH
private val STUDENT_ROW_HEIGHT = 48.dp
private val HEADER_ROW_HEIGHT = 52.dp
private val DATE_ROW_HEIGHT = 48.dp

@Composable
fun ExcelReportTable(
    group: ReportGroup,
    onDateClick: () -> Unit,
    onRowNumberClick: (StudentRecord) -> Unit,
    onStudentNameClick: (StudentRecord) -> Unit,
    onEvalCellClick: (StudentRecord, SkillType) -> Unit,
    onEditStudentClick: (StudentRecord) -> Unit,
    onDeleteStudentClick: (StudentRecord) -> Unit,
    onEditContactTitle: () -> Unit,
    onEditContactOrg: () -> Unit,
    onEditLessonTime: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hScroll = rememberScrollState()
    val studentCount = max(group.students.size, 1)
    val bodyHeight = STUDENT_ROW_HEIGHT * studentCount

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ExcelWhite,
        shadowElevation = 3.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(hScroll)
                .padding(16.dp),
        ) {
            // 1. Date header row
            Row(modifier = Modifier.height(DATE_ROW_HEIGHT)) {
                Box(modifier = Modifier.width(COL_TEACHER).fillMaxHeight())
                Box(
                    modifier = Modifier
                        .width(TABLE_DATA_WIDTH)
                        .fillMaxHeight()
                        .background(ExcelWhite)
                        .border(1.dp, ExcelBorderBlack)
                        .clickable(onClick = onDateClick)
                        .testTag("table_date_header"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = group.displayDate,
                        color = ExcelBlack,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Box(modifier = Modifier.width(COL_ACTIONS).fillMaxHeight())
            }

            // 2. Column headers row
            Row(modifier = Modifier.height(HEADER_ROW_HEIGHT)) {
                ExcelHeaderCell(stringResource(R.string.col_teacher), COL_TEACHER)
                ExcelHeaderCell(stringResource(R.string.col_num), COL_NUM)
                ExcelHeaderCell(stringResource(R.string.col_students), COL_STUDENT)
                ExcelHeaderCell(stringResource(R.string.col_performance), COL_SKILL)
                ExcelHeaderCell(stringResource(R.string.col_vocabulary), COL_SKILL)
                ExcelHeaderCell(stringResource(R.string.col_listening), COL_SKILL)
                ExcelHeaderCell(stringResource(R.string.col_writing), COL_SKILL)
                ExcelHeaderCell(stringResource(R.string.col_group), COL_GROUP)
                Box(modifier = Modifier.width(COL_ACTIONS).fillMaxHeight())
            }

            // 3. Body with merged vertical Teacher cell + student rows
            Row(modifier = Modifier.height(bodyHeight)) {
                // Vertical Teacher cell
                VerticalTeacherCell(
                    teacherName = group.teacherName,
                    width = COL_TEACHER,
                    height = bodyHeight,
                )

                // Student rows column
                Column {
                    if (group.students.isEmpty()) {
                        Row(modifier = Modifier.height(STUDENT_ROW_HEIGHT)) {
                            Box(
                                modifier = Modifier
                                    .width(TABLE_DATA_WIDTH)
                                    .fillMaxHeight()
                                    .background(ExcelWhite)
                                    .border(1.dp, ExcelBorderBlack)
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.empty_students_message),
                                    color = Color(0xFF64748B),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Box(modifier = Modifier.width(COL_ACTIONS).fillMaxHeight())
                        }
                    } else {
                        group.students.forEachIndexed { idx, student ->
                            Row(modifier = Modifier.height(STUDENT_ROW_HEIGHT)) {
                                // # Column
                                Box(
                                    modifier = Modifier
                                        .width(COL_NUM)
                                        .fillMaxHeight()
                                        .background(ExcelWhite)
                                        .border(1.dp, ExcelBorderBlack)
                                        .clickable { onRowNumberClick(student) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = (idx + 1).toString(),
                                        color = ExcelBlack,
                                        fontSize = 14.sp,
                                    )
                                }

                                // Student name column
                                val nameBg = student.absenceGrade?.composeColor ?: ExcelWhite
                                Box(
                                    modifier = Modifier
                                        .width(COL_STUDENT)
                                        .fillMaxHeight()
                                        .background(nameBg)
                                        .border(1.dp, ExcelBorderBlack)
                                        .clickable { onStudentNameClick(student) }
                                        .padding(horizontal = 8.dp)
                                        .testTag("student_name_${student.id}"),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(
                                        text = student.name,
                                        color = ExcelBlack,
                                        fontSize = 14.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                // 4 Skill columns OR merged absent cell
                                val absence = student.absenceGrade
                                if (absence != null) {
                                    Box(
                                        modifier = Modifier
                                            .width(COL_SKILLS_MERGED)
                                            .fillMaxHeight()
                                            .background(absence.composeColor)
                                            .border(1.dp, ExcelBorderBlack)
                                            .clickable { onEvalCellClick(student, SkillType.PERFORMANCE) }
                                            .padding(horizontal = 8.dp)
                                            .testTag("student_absent_${student.id}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = absence.cellText,
                                            color = ExcelBlack,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else {
                                    SkillType.entries.forEach { skill ->
                                        val grade = student.skillValue(skill)
                                        Box(
                                            modifier = Modifier
                                                .width(COL_SKILL)
                                                .fillMaxHeight()
                                                .background(grade.composeColor)
                                                .border(1.dp, ExcelBorderBlack)
                                                .clickable { onEvalCellClick(student, skill) }
                                                .padding(horizontal = 4.dp)
                                                .testTag("cell_${student.id}_${skill.name.lowercase()}"),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = grade.cellText,
                                                color = ExcelBlack,
                                                fontSize = 13.5.sp,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }

                                // Group name column
                                Box(
                                    modifier = Modifier
                                        .width(COL_GROUP)
                                        .fillMaxHeight()
                                        .background(ExcelWhite)
                                        .border(1.dp, ExcelBorderBlack)
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = group.name,
                                        color = ExcelBlack,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                // Row actions (Edit + Delete) — 48.dp touch targets each
                                Row(
                                    modifier = Modifier
                                        .width(COL_ACTIONS)
                                        .fillMaxHeight(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    IconButton(
                                        onClick = { onEditStudentClick(student) },
                                        modifier = Modifier.testTag("edit_student_${student.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = stringResource(R.string.cd_edit_student),
                                            modifier = Modifier.size(19.dp),
                                            tint = Color(0xFF334155),
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteStudentClick(student) },
                                        modifier = Modifier.testTag("delete_student_${student.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_student),
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4. Bottom Legend and Contact section
            Row(
                modifier = Modifier
                    .width(TABLE_TOTAL_WIDTH)
                    .padding(start = COL_TEACHER),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // Legend table
                Column {
                    LegendRow(GradeColor.BLUE, stringResource(R.string.legend_blue))
                    LegendRow(GradeColor.ORANGE, stringResource(R.string.legend_orange))
                    LegendRow(GradeColor.GREEN, stringResource(R.string.legend_green))
                    LegendRow(GradeColor.YELLOW, stringResource(R.string.legend_yellow))
                    LegendRow(GradeColor.RED, stringResource(R.string.legend_red))
                }

                Spacer(modifier = Modifier.width(24.dp))

                // Contact & Lesson time tables
                Column(modifier = Modifier.width(312.dp)) {
                    ContactTableRow(
                        text = group.contactTitle,
                        centered = true,
                        editable = true,
                        onClick = onEditContactTitle,
                        testTag = "contact_title_cell",
                    )
                    ContactTableRow(
                        text = group.contactPhone,
                        centered = false,
                        editable = false,
                        onClick = null,
                        testTag = "contact_phone_cell",
                    )
                    ContactTableRow(
                        text = group.contactOrg,
                        centered = false,
                        editable = true,
                        onClick = onEditContactOrg,
                        testTag = "contact_org_cell",
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ContactTableRow(
                        text = group.lessonTime,
                        centered = false,
                        editable = true,
                        onClick = onEditLessonTime,
                        testTag = "lesson_time_cell",
                    )
                }
            }
        }
    }
}

@Composable
private fun ExcelHeaderCell(text: String, width: Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .background(ExcelHeaderBlue)
            .border(1.dp, ExcelBorderBlack)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = ExcelBlack,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VerticalTeacherCell(
    teacherName: String,
    width: Dp,
    height: Dp,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(ExcelWhite)
            .border(1.dp, ExcelBorderBlack),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.BLACK
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                textSize = 20.sp.toPx()
            }
            val maxAllowedWidth = (size.height - 16.dp.toPx()).coerceAtLeast(24f)
            val measured = paint.measureText(teacherName)
            if (measured > maxAllowedWidth) {
                paint.textSize = (paint.textSize * maxAllowedWidth / measured).coerceAtLeast(10f)
            }
            val fm = paint.fontMetrics
            val yOffset = -(fm.ascent + fm.descent) / 2f

            drawContext.canvas.nativeCanvas.apply {
                save()
                translate(size.width / 2f, size.height / 2f)
                rotate(-90f)
                drawText(teacherName, 0f, yOffset, paint)
                restore()
            }
        }
    }
}

@Composable
private fun LegendRow(color: GradeColor, label: String) {
    Row(modifier = Modifier.height(28.dp)) {
        Box(
            modifier = Modifier
                .width(COL_NUM)
                .fillMaxHeight()
                .background(color.composeColor)
                .border(1.dp, ExcelBorderBlack),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "*",
                color = ExcelBlack,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Box(
            modifier = Modifier
                .width(260.dp)
                .fillMaxHeight()
                .background(ExcelWhite)
                .border(1.dp, ExcelBorderBlack)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = label,
                color = ExcelBlack,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ContactTableRow(
    text: String,
    centered: Boolean,
    editable: Boolean,
    onClick: (() -> Unit)?,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (editable) 48.dp else 36.dp)
            .background(ExcelWhite)
            .border(1.dp, ExcelBorderBlack)
            .then(
                if (editable && onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart,
    ) {
        Text(
            text = text,
            color = ExcelBlack,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
