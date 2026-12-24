package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.GradeColor
import com.example.data.model.SkillType
import com.example.data.model.StudentRecord
import com.example.data.model.isoToUtcMillis
import com.example.data.model.utcMillisToIso
import com.example.ui.ReportDialogState

@Composable
fun ReportDialogsHost(
    dialogState: ReportDialogState,
    onDismiss: () -> Unit,
    onAddGroup: (String) -> Unit,
    onRenameGroup: (Long, String) -> Unit,
    onDeleteGroup: (com.example.data.model.ReportGroup) -> Unit,
    onAddStudent: (Long, String) -> Unit,
    onRenameStudent: (Long, String) -> Unit,
    onDeleteStudent: (StudentRecord) -> Unit,
    onClearGrades: (com.example.data.model.ReportGroup) -> Unit,
    onDateSelected: (Long, String) -> Unit,
    onApplyColor: (Long, SkillType, GradeColor) -> Unit,
    onEditContactTitle: (Long, String) -> Unit,
    onEditContactOrg: (Long, String) -> Unit,
    onEditLessonTime: (Long, String) -> Unit,
) {
    when (dialogState) {
        ReportDialogState.None -> Unit

        ReportDialogState.AddGroup -> TextInputDialog(
            title = stringResource(R.string.modal_add_group_title),
            description = stringResource(R.string.modal_add_group_desc),
            initialValue = "",
            placeholder = stringResource(R.string.modal_add_group_hint),
            capitalization = KeyboardCapitalization.Characters,
            onDismiss = onDismiss,
            onSave = onAddGroup,
        )

        is ReportDialogState.RenameGroup -> TextInputDialog(
            title = stringResource(R.string.modal_rename_group_title),
            description = "\"${dialogState.group.name}\" guruhi uchun yangi nom kiriting:",
            initialValue = dialogState.group.name,
            placeholder = stringResource(R.string.modal_rename_group_hint),
            capitalization = KeyboardCapitalization.Characters,
            onDismiss = onDismiss,
            onSave = { onRenameGroup(dialogState.group.id, it) },
        )

        is ReportDialogState.DeleteGroup -> ConfirmActionDialog(
            title = stringResource(R.string.modal_delete_group_title),
            message = "\"${dialogState.group.name}\" guruhi va undagi barcha ${dialogState.group.students.size} ta o'quvchi ma'lumotlari o'chiriladi. Tasdiqlaysizmi?",
            isDestructive = true,
            onDismiss = onDismiss,
            onConfirm = { onDeleteGroup(dialogState.group) },
        )

        is ReportDialogState.AddStudent -> TextInputDialog(
            title = stringResource(R.string.modal_add_student_title),
            description = "\"${dialogState.group.name}\" guruhiga yangi o'quvchi ism-familiyasini kiriting:",
            initialValue = "",
            placeholder = stringResource(R.string.modal_add_student_hint),
            capitalization = KeyboardCapitalization.Words,
            onDismiss = onDismiss,
            onSave = { onAddStudent(dialogState.group.id, it) },
        )

        is ReportDialogState.RenameStudent -> TextInputDialog(
            title = stringResource(R.string.modal_rename_student_title),
            description = stringResource(R.string.modal_rename_student_desc),
            initialValue = dialogState.student.name,
            placeholder = stringResource(R.string.modal_rename_student_hint),
            capitalization = KeyboardCapitalization.Words,
            onDismiss = onDismiss,
            onSave = { onRenameStudent(dialogState.student.id, it) },
        )

        is ReportDialogState.DeleteStudent -> ConfirmActionDialog(
            title = stringResource(R.string.modal_delete_student_title),
            message = "\"${dialogState.student.name}\" qatorini \"${dialogState.group.name}\" guruhidan o'chirishni tasdiqlaysizmi?",
            isDestructive = true,
            onDismiss = onDismiss,
            onConfirm = { onDeleteStudent(dialogState.student) },
        )

        is ReportDialogState.ClearGrades -> ConfirmActionDialog(
            title = stringResource(R.string.modal_clear_grades_title),
            message = "\"${dialogState.group.name}\" guruhidagi barcha o'quvchilarning baholari va kelmaganlik belgilari tozalanadi. O'quvchilar ro'yxati saqlanib qoladi. Davom etasizmi?",
            isDestructive = true,
            onDismiss = onDismiss,
            onConfirm = { onClearGrades(dialogState.group) },
        )

        is ReportDialogState.PickDate -> ReportDatePickerDialog(
            initialDateIso = dialogState.group.dateIso,
            onDismiss = onDismiss,
            onConfirm = { onDateSelected(dialogState.group.id, it) },
        )

        is ReportDialogState.EditContactTitle -> TextInputDialog(
            title = stringResource(R.string.modal_edit_contact_title),
            description = "Hisobot pastki qismidagi murojaat sarlavhasini tahrirlang:",
            initialValue = dialogState.group.contactTitle,
            placeholder = "Murojaat uchun:",
            capitalization = KeyboardCapitalization.Sentences,
            onDismiss = onDismiss,
            onSave = { onEditContactTitle(dialogState.group.id, it) },
        )

        is ReportDialogState.EditContactOrg -> TextInputDialog(
            title = stringResource(R.string.modal_edit_org_title),
            description = "O'quv markaz yoki tashkilot nomini kiriting:",
            initialValue = dialogState.group.contactOrg,
            placeholder = "Nufuz",
            capitalization = KeyboardCapitalization.Words,
            onDismiss = onDismiss,
            onSave = { onEditContactOrg(dialogState.group.id, it) },
        )

        is ReportDialogState.EditLessonTime -> TextInputDialog(
            title = stringResource(R.string.modal_edit_time_title),
            description = "Dars vaqtini kiriting:",
            initialValue = dialogState.group.lessonTime,
            placeholder = "Dars vaqti:14:00-16:00",
            capitalization = KeyboardCapitalization.Sentences,
            onDismiss = onDismiss,
            onSave = { onEditLessonTime(dialogState.group.id, it) },
        )

        is ReportDialogState.QuickColorPicker -> QuickColorPickerDialog(
            student = dialogState.student,
            skill = dialogState.skill,
            onDismiss = onDismiss,
            onSelect = { color -> onApplyColor(dialogState.student.id, dialogState.skill, color) },
        )
    }
}

@Composable
private fun TextInputDialog(
    title: String,
    description: String,
    initialValue: String,
    placeholder: String,
    capitalization: KeyboardCapitalization,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var fieldValue by remember(initialValue) {
        mutableStateOf(
            TextFieldValue(
                text = initialValue,
                selection = TextRange(0, initialValue.length),
            )
        )
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = fieldValue,
                    onValueChange = { fieldValue = it },
                    placeholder = { Text(placeholder) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = capitalization,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onSave(fieldValue.text) },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("modal_text_input"),
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("modal_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(fieldValue.text) },
                modifier = Modifier.testTag("modal_save_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
    )
}

@Composable
private fun ConfirmActionDialog(
    title: String,
    message: String,
    isDestructive: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("confirm_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier.testTag("confirm_ok_button"),
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportDatePickerDialog(
    initialDateIso: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = isoToUtcMillis(initialDateIso),
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        onConfirm(utcMillisToIso(millis))
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("date_picker_confirm"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

@Composable
private fun QuickColorPickerDialog(
    student: StudentRecord,
    skill: SkillType,
    onDismiss: () -> Unit,
    onSelect: (GradeColor) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.popover_title).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${student.name} — ${skill.shortLabel}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))

                GradeColor.entries.forEach { color ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(color) }
                            .padding(horizontal = 10.dp)
                            .testTag("popover_${color.key}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ColorSwatch(color = color, size = 22.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = color.popoverLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            }
        }
    }
}
