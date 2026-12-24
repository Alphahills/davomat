package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Transaction
    @Query("SELECT * FROM groups ORDER BY sortOrder ASC, id ASC")
    fun observeGroupsWithStudents(): Flow<List<GroupWithStudents>>

    @Query("SELECT COUNT(*) FROM groups")
    suspend fun getGroupCount(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM groups")
    suspend fun getNextGroupSortOrder(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM students WHERE groupId = :groupId")
    suspend fun getNextStudentSortOrder(groupId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GroupEntity): Long

    @Update
    suspend fun updateGroup(group: GroupEntity)

    @Query("SELECT * FROM groups WHERE id = :groupId LIMIT 1")
    suspend fun getGroupById(groupId: Long): GroupEntity?

    @Query("DELETE FROM groups WHERE id = :groupId")
    suspend fun deleteGroupById(groupId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<StudentEntity>)

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: Long): StudentEntity?

    @Query("DELETE FROM students WHERE id = :studentId")
    suspend fun deleteStudentById(studentId: Long)

    @Query(
        """
        UPDATE students
        SET status = 'normal',
            performance = 'clear',
            vocabulary = 'clear',
            listening = 'clear',
            writing = 'clear'
        WHERE groupId = :groupId
        """
    )
    suspend fun clearGradesForGroup(groupId: Long)

    @Query("SELECT value FROM app_prefs WHERE `key` = :key LIMIT 1")
    fun observePref(key: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putPref(pref: AppPrefsEntity)
}
