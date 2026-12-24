package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dateIso: String,
    val contactTitle: String,
    val contactOrg: String,
    val lessonTime: String,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = GroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["groupId"])],
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val name: String,
    val sortOrder: Int = 0,
    val status: String = "normal", // "normal", "blue", "orange"
    val performance: String = "clear",
    val vocabulary: String = "clear",
    val listening: String = "clear",
    val writing: String = "clear",
)

@Entity(tableName = "app_prefs")
data class AppPrefsEntity(
    @PrimaryKey val key: String,
    val value: String,
)

data class GroupWithStudents(
    @Embedded val group: GroupEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "groupId",
    )
    val students: List<StudentEntity>,
)
