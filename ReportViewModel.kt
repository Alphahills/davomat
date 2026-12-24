package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.GradeColor
import com.example.data.model.ReportGroup
import com.example.data.model.SkillType
import com.example.data.model.StudentRecord
import com.example.data.model.formatIsoToDisplay
import com.example.data.model.getTodayIso
import com.example.data.repository.ReportRepository
import com.example.export.ExportResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ViewMode(val key: String) {
    TABLE("table"),
    CARDS("cards");

    companion object {
        fun fromKey(key: String?): ViewMode = if (key == CARDS.key) CARDS else TABLE
    }
}

sealed interface SaveStatus {
    data object Saved : SaveStatus
    data object Saving : SaveStatus
    data object Error : SaveStatus
}

sealed interface ReportDialogState {
    data object None : ReportDialogState

    data object AddGroup : ReportDialogState
    data class RenameGroup(val group: ReportGroup) : ReportDialogState
    data class DeleteGroup(val group: ReportGroup) : ReportDialogState

    data class AddStudent(val group: ReportGroup) : ReportDialogState
    data class RenameStudent(val student: StudentRecord) : ReportDialogState
    data class DeleteStudent(val group: ReportGroup, val student: StudentRecord) : ReportDialogState

    data class ClearGrades(val group: ReportGroup) : ReportDialogState
    data class PickDate(val group: ReportGroup) : ReportDialogState

    data class EditContactTitle(val group: ReportGroup) : ReportDialogState
    data class EditContactOrg(val group: ReportGroup) : ReportDialogState
    data class EditLessonTime(val group: ReportGroup) : ReportDialogState

    data class QuickColorPicker(
        val student: StudentRecord,
        val skill: SkillType,
    ) : ReportDialogState
}

sealed interface ReportEvent {
    data class ShowMessage(val message: String) : ReportEvent
    data class PngExported(val result: ExportResult) : ReportEvent
}

data class ReportUiState(
    val isLoading: Boolean = true,
    val groups: List<ReportGroup> = emptyList(),
    val activeGroup: ReportGroup? = null,
    val activeBrush: GradeColor? = null, // null == Popup mode
    val viewMode: ViewMode = ViewMode.TABLE,
    val saveStatus: SaveStatus = SaveStatus.Saved,
    val isExporting: Boolean = false,
    val dialogState: ReportDialogState = ReportDialogState.None,
)

class ReportViewModel(
    private val repository: ReportRepository,
) : ViewModel() {

    private val activeBrushFlow = MutableStateFlow<GradeColor?>(null)
    private val saveStatusFlow = MutableStateFlow<SaveStatus>(SaveStatus.Saved)
    private val isExportingFlow = MutableStateFlow(false)
    private val dialogStateFlow = MutableStateFlow<ReportDialogState>(ReportDialogState.None)
    private val hasLoadedOnce = MutableStateFlow(false)

    private val _events = MutableSharedFlow<ReportEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<ReportEvent> = _events.asSharedFlow()

    val uiState: StateFlow<ReportUiState> = combine(
        repository.groups,
        repository.activeGroupId,
        repository.viewModeKey,
        combine(activeBrushFlow, saveStatusFlow, isExportingFlow, dialogStateFlow) { b, s, e, d ->
            LocalUiControls(b, s, e, d)
        },
        hasLoadedOnce,
    ) { groups, activeId, modeKey, controls, loaded ->
        val selected = groups.firstOrNull { it.id == activeId } ?: groups.firstOrNull()
        ReportUiState(
            isLoading = !loaded && groups.isEmpty(),
            groups = groups,
            activeGroup = selected,
            activeBrush = controls.brush,
            viewMode = ViewMode.fromKey(modeKey),
            saveStatus = controls.saveStatus,
            isExporting = controls.isExporting,
            dialogState = controls.dialogState,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReportUiState(),
    )

    init {
        viewModelScope.launch {
            runCatching {
                repository.ensureSeeded()
            }.onFailure {
                saveStatusFlow.value = SaveStatus.Error
                _events.tryEmit(ReportEvent.ShowMessage("Ma'lumotlar bazasini yuklashda xatolik"))
            }
            hasLoadedOnce.value = true
        }
    }

    private fun runMutation(successMessage: String? = null, block: suspend () -> Unit) {
        viewModelScope.launch {
            saveStatusFlow.value = SaveStatus.Saving
            runCatching { block() }
                .onSuccess {
                    saveStatusFlow.value = SaveStatus.Saved
                    if (successMessage != null) {
                        _events.tryEmit(ReportEvent.ShowMessage(successMessage))
                    }
                }
                .onFailure {
                    saveStatusFlow.value = SaveStatus.Error
                    _events.tryEmit(ReportEvent.ShowMessage("Saqlashda xatolik yuz berdi"))
                }
        }
    }

    fun selectGroup(group: ReportGroup) {
        if (uiState.value.activeGroup?.id == group.id) return
        runMutation("${group.name} guruhi tanlandi") {
            repository.setActiveGroupId(group.id)
        }
    }

    fun selectViewMode(mode: ViewMode) {
        viewModelScope.launch {
            repository.setViewMode(mode.key)
        }
    }

    fun selectBrush(color: GradeColor?) {
        activeBrushFlow.value = when {
            color == null -> null
            activeBrushFlow.value == color -> null
            else -> color
        }
    }

    fun onEvalCellTapped(student: StudentRecord, skill: SkillType) {
        val brush = activeBrushFlow.value
        if (brush != null) {
            applyColor(student.id, skill, brush)
        } else {
            dialogStateFlow.value = ReportDialogState.QuickColorPicker(student, skill)
        }
    }

    fun onRowNumberTapped(student: StudentRecord) {
        val brush = activeBrushFlow.value
        if (brush == GradeColor.BLUE || brush == GradeColor.ORANGE || brush == GradeColor.CLEAR) {
            applyColor(student.id, SkillType.PERFORMANCE, brush)
        }
    }

    fun applyColor(studentId: Long, skill: SkillType, color: GradeColor) {
        dialogStateFlow.value = ReportDialogState.None
        runMutation {
            repository.applyColor(studentId, skill, color)
        }
    }

    fun setDialog(dialog: ReportDialogState) {
        dialogStateFlow.value = dialog
    }

    fun dismissDialog() {
        dialogStateFlow.value = ReportDialogState.None
    }

    fun addGroup(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _events.tryEmit(ReportEvent.ShowMessage("Iltimos, guruh nomini kiriting"))
            return
        }
        val template = uiState.value.activeGroup
        dialogStateFlow.value = ReportDialogState.None
        runMutation("\"$trimmed\" guruhi yaratildi") {
            repository.addGroup(trimmed, template)
        }
    }

    fun renameGroup(groupId: Long, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) {
            _events.tryEmit(ReportEvent.ShowMessage("Iltimos, nomini kiriting"))
            return
        }
        dialogStateFlow.value = ReportDialogState.None
        runMutation("Guruh nomi \"$trimmed\" ga o'zgartirildi") {
            repository.renameGroup(groupId, trimmed)
        }
    }

    fun deleteGroup(group: ReportGroup) {
        val allGroups = uiState.value.groups
        if (allGroups.size <= 1) {
            dialogStateFlow.value = ReportDialogState.None
            _events.tryEmit(ReportEvent.ShowMessage("Oxirgi guruhni o'chirib bo'lmaydi"))
            return
        }
        dialogStateFlow.value = ReportDialogState.None
        val nextGroup = allGroups.firstOrNull { it.id != group.id }
        runMutation("\"${group.name}\" guruhi o'chirildi") {
            repository.deleteGroup(group.id)
            if (nextGroup != null) {
                repository.setActiveGroupId(nextGroup.id)
            }
        }
    }

    fun updateDate(groupId: Long, dateIso: String) {
        dialogStateFlow.value = ReportDialogState.None
        val display = formatIsoToDisplay(dateIso)
        runMutation("Sana o'zgartirildi: $display") {
            repository.updateGroupDate(groupId, dateIso)
        }
    }

    fun setTodayDate() {
        val grp = uiState.value.activeGroup ?: return
        val today = getTodayIso()
        val display = formatIsoToDisplay(today)
        runMutation("Bugungi sana o'rnatildi: $display") {
            repository.updateGroupDate(grp.id, today)
        }
    }

    fun addStudent(groupId: Long, name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _events.tryEmit(ReportEvent.ShowMessage("Iltimos, o'quvchi ismini kiriting"))
            return
        }
        dialogStateFlow.value = ReportDialogState.None
        runMutation("\"$trimmed\" qo'shildi") {
            repository.addStudent(groupId, trimmed)
        }
    }

    fun renameStudent(studentId: Long, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) {
            _events.tryEmit(ReportEvent.ShowMessage("Iltimos, ismini kiriting"))
            return
        }
        dialogStateFlow.value = ReportDialogState.None
        runMutation("O'quvchi ismi yangilandi") {
            repository.renameStudent(studentId, trimmed)
        }
    }

    fun deleteStudent(student: StudentRecord) {
        dialogStateFlow.value = ReportDialogState.None
        runMutation("O'quvchi o'chirildi") {
            repository.deleteStudent(student.id)
        }
    }

    fun clearGrades(group: ReportGroup) {
        dialogStateFlow.value = ReportDialogState.None
        runMutation("Barcha baholar tozalandi") {
            repository.clearGradesForGroup(group.id)
        }
    }

    fun updateContactTitle(groupId: Long, value: String) {
        dialogStateFlow.value = ReportDialogState.None
        runMutation("Murojaat sarlavhasi saqlandi") {
            repository.updateContactTitle(groupId, value.ifBlank { "Murojaat uchun:" })
        }
    }

    fun updateContactOrg(groupId: Long, value: String) {
        dialogStateFlow.value = ReportDialogState.None
        runMutation("Tashkilot nomi saqlandi") {
            repository.updateContactOrg(groupId, value.ifBlank { "Nufuz" })
        }
    }

    fun updateLessonTime(groupId: Long, value: String) {
        dialogStateFlow.value = ReportDialogState.None
        runMutation("Dars vaqti saqlandi") {
            repository.updateLessonTime(groupId, value.ifBlank { "Dars vaqti:14:00-16:00" })
        }
    }

    fun setExporting(exporting: Boolean) {
        isExportingFlow.value = exporting
    }

    fun emitExportResult(result: ExportResult) {
        _events.tryEmit(ReportEvent.PngExported(result))
    }

    fun emitMessage(message: String) {
        _events.tryEmit(ReportEvent.ShowMessage(message))
    }

    private data class LocalUiControls(
        val brush: GradeColor?,
        val saveStatus: SaveStatus,
        val isExporting: Boolean,
        val dialogState: ReportDialogState,
    )
}

class ReportViewModelFactory(
    private val repository: ReportRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReportViewModel::class.java)) {
            return ReportViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
