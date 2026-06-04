package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val code: String,
    val instructor: String,
    val room: String,
    val colorHex: String
)

@Entity(
    tableName = "class_dates",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId")]
)
data class ClassDate(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int,
    val date: String, // format: YYYY-MM-DD
    val startTime: String, // format: HH:MM AM/PM
    val endTime: String,   // format: HH:MM AM/PM
    val isCompleted: Boolean = false,
    val notes: String = ""
)

// DAO to handle queries spanning both tables
@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): Flow<List<Subject>>

    @Query("SELECT * FROM subjects WHERE id = :id LIMIT 1")
    suspend fun getSubjectById(id: Int): Subject?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Update
    suspend fun updateSubject(subject: Subject)

    // Class dates queries
    @Query("SELECT * FROM class_dates ORDER BY date ASC, startTime ASC")
    fun getAllClassDates(): Flow<List<ClassDate>>

    @Query("SELECT * FROM class_dates WHERE subjectId = :subjectId ORDER BY date ASC")
    fun getClassDatesForSubject(subjectId: Int): Flow<List<ClassDate>>

    @Query("SELECT * FROM class_dates WHERE date = :date ORDER BY startTime ASC")
    fun getClassDatesForDay(date: String): Flow<List<ClassDate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassDate(classDate: ClassDate)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassDates(classDates: List<ClassDate>)

    @Update
    suspend fun updateClassDate(classDate: ClassDate)

    @Query("DELETE FROM class_dates WHERE id = :id")
    suspend fun deleteClassDateById(id: Int)

    @Query("DELETE FROM class_dates WHERE subjectId = :subjectId")
    suspend fun deleteClassDatesForSubject(subjectId: Int)
}

@Database(entities = [Subject::class, ClassDate::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "class_tracker_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
