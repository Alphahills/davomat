package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GradeColor
import com.example.data.model.ReportGroup
import com.example.data.model.SkillType
import com.example.data.model.StudentRecord
import com.example.ui.theme.ExcelBlack
import com.example.ui.theme.ExcelBorderBlack
import com.example.ui.theme.ExcelHeaderBlue
import com.example.ui.theme.ExcelWhite

@Composable
fun StudentCardsView(
    group: ReportGroup,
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
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (group.students.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.empty_students_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            group.students.forEachIndexed { idx, student ->
                StudentGradeCard(
                    index = idx + 1,
                    student = student,
                    onRowNumberClick = { onRowNumberClick(student) },
                    onStudentNameClick = { onStudentNameClick(student) },
                    onEvalCellClick = { skill -> onEvalCellClick(student, skill) },
                    onEditClick = { onEditStudentClick(student) },
                    onDeleteClick = { onDeleteStudentClick(student) },
                )
            }
        }

        // Legend & Contact summary card
        Spacer(modifier = Modifier.height(4.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.legend_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                CompactLegendItem(GradeColor.BLUE, stringResource(R.string.legend_blue))
                CompactLegendItem(GradeColor.ORANGE, stringResource(R.string.legend_orange))
                CompactLegendItem(GradeColor.GREEN, stringResource(R.string.legend_green))
                CompactLegendItem(GradeColor.YELLOW, stringResource(R.string.legend_yellow))
                CompactLegendItem(GradeColor.RED, stringResource(R.string.legend_red))

                Spacer(modifier = Modifier.height(6.dp))

                EditableFooterLine(label = group.contactTitle, onClick = onEditContactTitle)
                Text(
                    text = group.contactPhone,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                EditableFooterLine(label = group.contactOrg, onClick = onEditContactOrg)
                EditableFooterLine(label = group.lessonTime, onClick = onEditLessonTime)
            }
        }
    }
}

@Composable
private fun StudentGradeCard(
    index: Int,
    student: StudentRecord,
    onRowNumberClick: () -> Unit,
    onStudentNameClick: () -> Unit,
    onEvalCellClick: (SkillType) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val absence = student.absenceGrade

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (absence != null) 2.dp else 1.dp,
            color = absence?.composeColor ?: MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = absence?.composeColor ?: ExcelHeaderBlue,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onRowNumberClick),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = index.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = ExcelBlack,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onStudentNameClick)
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                )
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.testTag("card_edit_student_${student.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.cd_edit_student),
                        modifier = Modifier.size(19.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("card_delete_student_${student.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_student),
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            if (absence != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(absence.composeColor)
                        .border(1.dp, ExcelBorderBlack, RoundedCornerShape(10.dp))
                        .clickable { onEvalCellClick(SkillType.PERFORMANCE) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonOff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = ExcelBlack,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = absence.cellText,
                        style = MaterialTheme.typography.labelLarge,
                        color = ExcelBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SkillButton(
                            skill = SkillType.PERFORMANCE,
                            grade = student.performance,
                            onClick = { onEvalCellClick(SkillType.PERFORMANCE) },
                            modifier = Modifier.weight(1f),
                        )
                        SkillButton(
                            skill = SkillType.VOCABULARY,
                            grade = student.vocabulary,
                            onClick = { onEvalCellClick(SkillType.VOCABULARY) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SkillButton(
                            skill = SkillType.LISTENING,
                            grade = student.listening,
                            onClick = { onEvalCellClick(SkillType.LISTENING) },
                            modifier = Modifier.weight(1f),
                        )
                        SkillButton(
                            skill = SkillType.WRITING,
                            grade = student.writing,
                            onClick = { onEvalCellClick(SkillType.WRITING) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillButton(
    skill: SkillType,
    grade: GradeColor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (grade == GradeColor.CLEAR) ExcelWhite else grade.composeColor
    val borderColor = if (grade == GradeColor.CLEAR) Color(0xFF94A3B8) else ExcelBorderBlack

    Column(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = skill.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF1E293B),
            maxLines = 1,
        )
        Text(
            text = if (grade == GradeColor.CLEAR) "—" else grade.cellText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = ExcelBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CompactLegendItem(color: GradeColor, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ColorSwatch(color = color, size = 16.dp)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EditableFooterLine(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(R.string.cd_contact_edit),
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}
