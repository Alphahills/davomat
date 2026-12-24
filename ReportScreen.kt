package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ReportGroup
import com.example.export.ReportExporter
import com.example.ui.components.ColorPaletteBar
import com.example.ui.components.ExcelReportTable
import com.example.ui.components.ReportDialogsHost
import com.example.ui.components.StudentCardsView
import com.example.ui.theme.StatusBadgeBgLight
import com.example.ui.theme.StatusBadgeTextLight
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(viewModel: ReportViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ReportEvent.ShowMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short,
                    )
                }
                is ReportEvent.PngExported -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val msg = if (event.result.savedToGallery) {
                        "Galereyaga saqlandi: ${event.result.fileName}"
                    } else {
                        "Rasm tayyor: ${event.result.fileName}"
                    }
                    val action = snackbarHostState.showSnackbar(
                        message = msg,
                        actionLabel = context.getString(R.string.action_share),
                        duration = SnackbarDuration.Long,
                    )
                    if (action == SnackbarResult.ActionPerformed) {
                        ReportExporter.shareImage(
                            context = context,
                            uri = event.result.shareUri,
                            title = event.result.fileName,
                        )
                    }
                }
            }
        }
    }

    val activeGroup = uiState.activeGroup

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    ViewModeToggle(
                        viewMode = uiState.viewMode,
                        onSelectMode = viewModel::selectViewMode,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (activeGroup != null) {
                FloatingActionButton(
                    onClick = { viewModel.setDialog(ReportDialogState.AddStudent(activeGroup)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("fab_add_student"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_add_student),
                    )
                }
            }
        },
    ) { innerPadding ->
        if (uiState.isLoading || activeGroup == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 12.dp,
                    bottom = 92.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 1. Groups panel
                item(key = "groups_panel") {
                    GroupsPanelCard(
                        groups = uiState.groups,
                        activeGroup = activeGroup,
                        onSelectGroup = viewModel::selectGroup,
                        onAddGroup = { viewModel.setDialog(ReportDialogState.AddGroup) },
                        onRenameGroup = { viewModel.setDialog(ReportDialogState.RenameGroup(activeGroup)) },
                        onDeleteGroup = { viewModel.setDialog(ReportDialogState.DeleteGroup(activeGroup)) },
                    )
                }

                // 2. Controls & Brush Palette panel
                item(key = "controls_panel") {
                    ControlsPanelCard(
                        group = activeGroup,
                        saveStatus = uiState.saveStatus,
                        isExporting = uiState.isExporting,
                        activeBrush = uiState.activeBrush,
                        onPickDate = { viewModel.setDialog(ReportDialogState.PickDate(activeGroup)) },
                        onTodayClick = viewModel::setTodayDate,
                        onAddStudent = { viewModel.setDialog(ReportDialogState.AddStudent(activeGroup)) },
                        onExportPng = {
                            if (!uiState.isExporting) {
                                viewModel.setExporting(true)
                                scope.launch {
                                    runCatching { ReportExporter.exportPng(context, activeGroup) }
                                        .onSuccess { viewModel.emitExportResult(it) }
                                        .onFailure { viewModel.emitMessage("Rasm yaratishda xatolik yuz berdi") }
                                    viewModel.setExporting(false)
                                }
                            }
                        },
                        onPrintPdf = {
                            runCatching { ReportExporter.printOrSavePdf(context, activeGroup) }
                                .onFailure { viewModel.emitMessage("PDF / chop etishda xatolik yuz berdi") }
                        },
                        onClearGrades = { viewModel.setDialog(ReportDialogState.ClearGrades(activeGroup)) },
                        onSelectBrush = viewModel::selectBrush,
                    )
                }

                // 3. Quick Summary Metrics strip
                item(key = "stats_strip") {
                    GroupStatsStrip(group = activeGroup)
                }

                // 4. Main Report Sheet (Table or Cards)
                item(key = "report_sheet_${activeGroup.id}_${uiState.viewMode.key}") {
                    if (uiState.viewMode == ViewMode.TABLE) {
                        ExcelReportTable(
                            group = activeGroup,
                            onDateClick = { viewModel.setDialog(ReportDialogState.PickDate(activeGroup)) },
                            onRowNumberClick = viewModel::onRowNumberTapped,
                            onStudentNameClick = { st -> viewModel.setDialog(ReportDialogState.RenameStudent(st)) },
                            onEvalCellClick = viewModel::onEvalCellTapped,
                            onEditStudentClick = { st -> viewModel.setDialog(ReportDialogState.RenameStudent(st)) },
                            onDeleteStudentClick = { st -> viewModel.setDialog(ReportDialogState.DeleteStudent(activeGroup, st)) },
                            onEditContactTitle = { viewModel.setDialog(ReportDialogState.EditContactTitle(activeGroup)) },
                            onEditContactOrg = { viewModel.setDialog(ReportDialogState.EditContactOrg(activeGroup)) },
                            onEditLessonTime = { viewModel.setDialog(ReportDialogState.EditLessonTime(activeGroup)) },
                        )
                    } else {
                        StudentCardsView(
                            group = activeGroup,
                            onRowNumberClick = viewModel::onRowNumberTapped,
                            onStudentNameClick = { st -> viewModel.setDialog(ReportDialogState.RenameStudent(st)) },
                            onEvalCellClick = viewModel::onEvalCellTapped,
                            onEditStudentClick = { st -> viewModel.setDialog(ReportDialogState.RenameStudent(st)) },
                            onDeleteStudentClick = { st -> viewModel.setDialog(ReportDialogState.DeleteStudent(activeGroup, st)) },
                            onEditContactTitle = { viewModel.setDialog(ReportDialogState.EditContactTitle(activeGroup)) },
                            onEditContactOrg = { viewModel.setDialog(ReportDialogState.EditContactOrg(activeGroup)) },
                            onEditLessonTime = { viewModel.setDialog(ReportDialogState.EditLessonTime(activeGroup)) },
                        )
                    }
                }
            }
        }
    }

    ReportDialogsHost(
        dialogState = uiState.dialogState,
        onDismiss = viewModel::dismissDialog,
        onAddGroup = viewModel::addGroup,
        onRenameGroup = viewModel::renameGroup,
        onDeleteGroup = viewModel::deleteGroup,
        onAddStudent = viewModel::addStudent,
        onRenameStudent = viewModel::renameStudent,
        onDeleteStudent = viewModel::deleteStudent,
        onClearGrades = viewModel::clearGrades,
        onDateSelected = viewModel::updateDate,
        onApplyColor = viewModel::applyColor,
        onEditContactTitle = viewModel::updateContactTitle,
        onEditContactOrg = viewModel::updateContactOrg,
        onEditLessonTime = viewModel::updateLessonTime,
    )
}

@Composable
private fun ViewModeToggle(
    viewMode: ViewMode,
    onSelectMode: (ViewMode) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onSelectMode(ViewMode.TABLE) },
                modifier = Modifier
                    .background(
                        if (viewMode == ViewMode.TABLE) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp),
                    )
                    .testTag("toggle_table_view"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.TableChart,
                    contentDescription = stringResource(R.string.view_table),
                    modifier = Modifier.size(20.dp),
                    tint = if (viewMode == ViewMode.TABLE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = { onSelectMode(ViewMode.CARDS) },
                modifier = Modifier
                    .background(
                        if (viewMode == ViewMode.CARDS) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp),
                    )
                    .testTag("toggle_cards_view"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.GridView,
                    contentDescription = stringResource(R.string.view_cards),
                    modifier = Modifier.size(20.dp),
                    tint = if (viewMode == ViewMode.CARDS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GroupsPanelCard(
    groups: List<ReportGroup>,
    activeGroup: ReportGroup,
    onSelectGroup: (ReportGroup) -> Unit,
    onAddGroup: () -> Unit,
    onRenameGroup: () -> Unit,
    onDeleteGroup: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.groups_label).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onAddGroup,
                        modifier = Modifier.testTag("btn_add_group"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_add_group))
                    }
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("btn_group_menu"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = stringResource(R.string.cd_group_options),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_rename_group)) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Edit, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onRenameGroup()
                                },
                                modifier = Modifier.testTag("menu_rename_group"),
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(R.string.action_delete_group),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteGroup()
                                },
                                modifier = Modifier.testTag("menu_delete_group"),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                groups.forEach { grp ->
                    val isSelected = grp.id == activeGroup.id
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier
                            .testTag("group_pill_${grp.name}")
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSelectGroup(grp) },
                    ) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = grp.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            ) {
                                Text(
                                    text = grp.students.size.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlsPanelCard(
    group: ReportGroup,
    saveStatus: SaveStatus,
    isExporting: Boolean,
    activeBrush: com.example.data.model.GradeColor?,
    onPickDate: () -> Unit,
    onTodayClick: () -> Unit,
    onAddStudent: () -> Unit,
    onExportPng: () -> Unit,
    onPrintPdf: () -> Unit,
    onClearGrades: () -> Unit,
    onSelectBrush: (com.example.data.model.GradeColor?) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Teacher & Save status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = stringResource(R.string.cd_teacher_locked),
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = group.teacherName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                val badgeBg = when (saveStatus) {
                    SaveStatus.Error -> MaterialTheme.colorScheme.errorContainer
                    else -> StatusBadgeBgLight
                }
                val badgeFg = when (saveStatus) {
                    SaveStatus.Error -> MaterialTheme.colorScheme.onErrorContainer
                    else -> StatusBadgeTextLight
                }
                val badgeText = when (saveStatus) {
                    SaveStatus.Saved -> stringResource(R.string.status_autosaved)
                    SaveStatus.Saving -> stringResource(R.string.status_saving)
                    SaveStatus.Error -> stringResource(R.string.status_save_error)
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (saveStatus == SaveStatus.Saved) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = badgeFg,
                            )
                        }
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                        )
                    }
                }
            }

            // Date Picker row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPickDate,
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .testTag("btn_pick_date"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = stringResource(R.string.cd_pick_date),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${stringResource(R.string.label_date)}: ${group.displayDate}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = onTodayClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_today_date"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(stringResource(R.string.action_today))
                }
            }

            // Horizontally scrollable Action buttons row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onAddStudent,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_add_student"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_add_student))
                }

                Button(
                    onClick = onExportPng,
                    enabled = !isExporting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessGreen,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_export_png"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                    } else {
                        Icon(Icons.Outlined.Image, contentDescription = stringResource(R.string.cd_export_png), modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_export_png))
                }

                OutlinedButton(
                    onClick = onPrintPdf,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_print_pdf"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = stringResource(R.string.cd_print_pdf), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_print_pdf))
                }

                OutlinedButton(
                    onClick = onClearGrades,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_clear_grades"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Outlined.CleaningServices, contentDescription = stringResource(R.string.cd_clear_grades), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_clear_grades))
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Color brush palette
            ColorPaletteBar(
                activeBrush = activeBrush,
                onSelectBrush = onSelectBrush,
            )
        }
    }
}

@Composable
private fun GroupStatsStrip(group: ReportGroup) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatChip(
            label = "Jami",
            value = group.students.size.toString(),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        StatChip(
            label = "Baholangan",
            value = group.gradedCount.toString(),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
        )
        StatChip(
            label = "Kelmagan",
            value = group.absentCount.toString(),
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.8f),
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )
        }
    }
}
