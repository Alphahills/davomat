package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.AppPrefsEntity
import com.example.data.local.GroupEntity
import com.example.data.local.ReportDao
import com.example.data.local.StudentEntity
import com.example.data.model.GradeColor
import com.example.data.model.ReportDefaults
import com.example.data.model.ReportGroup
import com.example.data.model.SkillType
import com.example.data.model.StudentRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ReportRepository(
    private val database: AppDatabase,
    private val dao: ReportDao = database.reportDao(),
) {
    companion object {
        private const val KEY_ACTIVE_GROUP_ID = "active_group_id"
        private const val KEY_VIEW_MODE = "view_mode"
    }

    private val seedMutex = Mutex()

    val groups: Flow<List<ReportGroup>> = dao.observeGroupsWithStudents().map { list ->
        list.map { gws ->
            ReportGroup(
                id = gws.group.id,
                name = gws.group.name,
                dateIso = gws.group.dateIso,
                contactTitle = gws.group.contactTitle,
                contactOrg = gws.group.contactOrg,
                lessonTime = gws.group.lessonTime,
                students = gws.students
                    .sortedWith(compareBy({ it.sortOrder }, { it.id }))
                    .map { st ->
                        StudentRecord(
                            id = st.id,
                            groupId = st.groupId,
                            name = st.name,
                            sortOrder = st.sortOrder,
                            status = st.status,
                            performance = GradeColor.fromKey(st.performance),
                            vocabulary = GradeColor.fromKey(st.vocabulary),
                            listening = GradeColor.fromKey(st.listening),
                            writing = GradeColor.fromKey(st.writing),
                        )
                    },
            )
        }
    }

    val activeGroupId: Flow<Long?> = dao.observePref(KEY_ACTIVE_GROUP_ID).map { it?.toLongOrNull() }

    val viewModeKey: Flow<String?> = dao.observePref(KEY_VIEW_MODE)

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (dao.getGroupCount() > 0) return
            database.withTransaction {
                if (dao.getGroupCount() > 0) return@withTransaction

                val stf38Id = dao.insertGroup(
                    GroupEntity(
                        name = "STF38",
                        dateIso = ReportDefaults.DEFAULT_DATE_ISO,
                        contactTitle = ReportDefaults.DEFAULT_CONTACT_TITLE,
                        contactOrg = ReportDefaults.DEFAULT_CONTACT_ORG,
                        lessonTime = ReportDefaults.DEFAULT_LESSON_TIME,
                        sortOrder = 0,
                    )
                )
                dao.insertStudents(
                    ReportDefaults.STF38_STUDENTS.mapIndexed { idx, name ->
                        StudentEntity(groupId = stf38Id, name = name, sortOrder = idx)
                    }
                )

                val stf40Id = dao.insertGroup(
                    GroupEntity(
                        name = "STF40",
                        dateIso = ReportDefaults.DEFAULT_DATE_ISO,
                        contactTitle = ReportDefaults.DEFAULT_CONTACT_TITLE,
                        contactOrg = ReportDefaults.DEFAULT_CONTACT_ORG,
                        lessonTime = ReportDefaults.DEFAULT_LESSON_TIME,
                        sortOrder = 1,
                    )
                )
                dao.insertStudents(
                    ReportDefaults.STF40_STUDENTS.mapIndexed { idx, name ->
                        StudentEntity(groupId = stf40Id, name = name, sortOrder = idx)
                    }
                )

                dao.putPref(AppPrefsEntity(KEY_ACTIVE_GROUP_ID, stf38Id.toString()))
            }
        }
    }

    suspend fun setActiveGroupId(groupId: Long) {
        dao.putPref(AppPrefsEntity(KEY_ACTIVE_GROUP_ID, groupId.toString()))
    }

    suspend fun setViewMode(mode: String) {
        dao.putPref(AppPrefsEntity(KEY_VIEW_MODE, mode))
    }

    suspend fun addGroup(name: String, templateGroup: ReportGroup?): Long {
        val nextOrder = dao.getNextGroupSortOrder()
        val id = dao.insertGroup(
            GroupEntity(
                name = name.trim(),
                dateIso = templateGroup?.dateIso ?: ReportDefaults.DEFAULT_DATE_ISO,
                contactTitle = templateGroup?.contactTitle ?: ReportDefaults.DEFAULT_CONTACT_TITLE,
                contactOrg = templateGroup?.contactOrg ?: ReportDefaults.DEFAULT_CONTACT_ORG,
                lessonTime = templateGroup?.lessonTime ?: ReportDefaults.DEFAULT_LESSON_TIME,
                sortOrder = nextOrder,
            )
        )
        dao.putPref(AppPrefsEntity(KEY_ACTIVE_GROUP_ID, id.toString()))
        return id
    }

    suspend fun renameGroup(groupId: Long, newName: String) {
        val current = dao.getGroupById(groupId) ?: return
        dao.updateGroup(current.copy(name = newName.trim()))
    }

    suspend fun deleteGroup(groupId: Long) {
        dao.deleteGroupById(groupId)
    }

    suspend fun updateGroupDate(groupId: Long, dateIso: String) {
        val current = dao.getGroupById(groupId) ?: return
        dao.updateGroup(current.copy(dateIso = dateIso))
    }

    suspend fun updateContactTitle(groupId: Long, value: String) {
        val current = dao.getGroupById(groupId) ?: return
        dao.updateGroup(current.copy(contactTitle = value.trim()))
    }

    suspend fun updateContactOrg(groupId: Long, value: String) {
        val current = dao.getGroupById(groupId) ?: return
        dao.updateGroup(current.copy(contactOrg = value.trim()))
    }

    suspend fun updateLessonTime(groupId: Long, value: String) {
        val current = dao.getGroupById(groupId) ?: return
        dao.updateGroup(current.copy(lessonTime = value.trim()))
    }

    suspend fun addStudent(groupId: Long, name: String) {
        val nextOrder = dao.getNextStudentSortOrder(groupId)
        dao.insertStudent(
            StudentEntity(
                groupId = groupId,
                name = name.trim(),
                sortOrder = nextOrder,
            )
        )
    }

    suspend fun renameStudent(studentId: Long, newName: String) {
        val current = dao.getStudentById(studentId) ?: return
        dao.updateStudent(current.copy(name = newName.trim()))
    }

    suspend fun deleteStudent(studentId: Long) {
        dao.deleteStudentById(studentId)
    }

    suspend fun applyColor(studentId: Long, skill: SkillType, color: GradeColor) {
        val current = dao.getStudentById(studentId) ?: return
        val updated = if (color.isAbsenceStatus) {
            current.copy(status = color.key)
        } else {
            val base = if (current.status != "normal") {
                current.copy(
                    status = "normal",
                    performance = GradeColor.CLEAR.key,
                    vocabulary = GradeColor.CLEAR.key,
                    listening = GradeColor.CLEAR.key,
                    writing = GradeColor.CLEAR.key,
                )
            } else {
                current
            }
            when (skill) {
                SkillType.PERFORMANCE -> base.copy(performance = color.key)
                SkillType.VOCABULARY -> base.copy(vocabulary = color.key)
                SkillType.LISTENING -> base.copy(listening = color.key)
                SkillType.WRITING -> base.copy(writing = color.key)
            }
        }
        dao.updateStudent(updated)
    }

    suspend fun clearGradesForGroup(groupId: Long) {
        dao.clearGradesForGroup(groupId)
    }
}
