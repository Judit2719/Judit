package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ClassDate
import com.example.data.Subject
import com.example.data.SubjectRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.Date

class SubjectViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SubjectRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SubjectRepository(database.subjectDao())
    }

    // List of all subjects in alphabetical order
    val subjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // List of all class dates across all subjects
    val allClassDates: StateFlow<List<ClassDate>> = repository.allClassDates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Tracks selected date in "YYYY-MM-DD" format
    val todayDateStr: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private val _selectedDate = MutableStateFlow(todayDateStr)
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Tracking active filter tabs/screens
    // Tabs: 0 -> Tracker / Calendar, 1 -> Classes
    private val _activeTab = MutableStateFlow(0)
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    // Active screen depth: null = home list, non-null = detail subject view
    private val _selectedSubjectDetailId = MutableStateFlow<Int?>(null)
    val selectedSubjectDetailId: StateFlow<Int?> = _selectedSubjectDetailId.asStateFlow()

    // Combine allClassDates and selectedDate to find class sessions for the selected day
    val selectedDayClassDates: StateFlow<List<Pair<ClassDate, Subject>>> = combine(
        allClassDates,
        selectedDate,
        subjects
    ) { dates, activeDate, subs ->
        dates.filter { it.date == activeDate }.mapNotNull { dateItem ->
            val sub = subs.find { it.id == dateItem.subjectId }
            if (sub != null) dateItem to sub else null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Subject statistics (total dates, completed dates, percentage progress)
    fun getStatsForSubject(subjectId: Int, dates: List<ClassDate>): SubjectStats {
        val subjectDates = dates.filter { it.subjectId == subjectId }
        val total = subjectDates.size
        val attended = subjectDates.count { it.isCompleted }
        val percentage = if (total > 0) (attended.toFloat() / total * 100).toInt() else 0
        return SubjectStats(total, attended, percentage)
    }

    fun selectDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun selectTab(tabIndex: Int) {
        _activeTab.value = tabIndex
        if (tabIndex == 0) {
            _selectedSubjectDetailId.value = null
        }
    }

    fun viewSubjectDetail(subjectId: Int?) {
        _selectedSubjectDetailId.value = subjectId
    }

    // CRUD operations
    fun addSubject(
        name: String,
        code: String,
        instructor: String,
        room: String,
        colorHex: String,
        // Recurring generation fields optional
        setupSchedule: Boolean = false,
        startDate: String = todayDateStr,
        endDate: String = todayDateStr,
        daysOfWeek: List<Int> = emptyList(), // Calendar days of week (2 = Mon, etc.)
        startTime: String = "10:00 AM",
        endTime: String = "11:30 AM"
    ) {
        viewModelScope.launch {
            val finalName = name.ifBlank { "Untitled Class" }
            val finalCode = code.ifBlank { "N/A" }
            val finalInstructor = instructor.ifBlank { "Unknown Instructor" }
            val finalRoom = room.ifBlank { "TBD" }
            
            val subjectId = repository.insertSubject(
                Subject(
                    name = finalName,
                    code = finalCode,
                    instructor = finalInstructor,
                    room = finalRoom,
                    colorHex = colorHex
                )
            ).toInt()

            if (setupSchedule && daysOfWeek.isNotEmpty()) {
                generateRecurringClassDates(
                    subjectId = subjectId,
                    startDateStr = startDate,
                    endDateStr = endDate,
                    daysOfWeek = daysOfWeek,
                    startTime = startTime,
                    endTime = endTime
                )
            }
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
            if (_selectedSubjectDetailId.value == subject.id) {
                _selectedSubjectDetailId.value = null
            }
        }
    }

    fun updateSubject(subject: Subject) {
        viewModelScope.launch {
            repository.updateSubject(subject)
        }
    }

    fun addSingleClassDate(
        subjectId: Int,
        dateStr: String,
        startTime: String,
        endTime: String,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val classDate = ClassDate(
                subjectId = subjectId,
                date = dateStr,
                startTime = startTime,
                endTime = endTime,
                isCompleted = false,
                notes = notes
            )
            repository.insertClassDate(classDate)
        }
    }

    fun toggleClassDateCompletion(classDate: ClassDate) {
        viewModelScope.launch {
            val updated = classDate.copy(isCompleted = !classDate.isCompleted)
            repository.updateClassDate(updated)
        }
    }

    fun updateClassDateNotes(classDate: ClassDate, newNotes: String) {
        viewModelScope.launch {
            val updated = classDate.copy(notes = newNotes)
            repository.updateClassDate(updated)
        }
    }

    fun deleteClassDate(classDateId: Int) {
        viewModelScope.launch {
            repository.deleteClassDateById(classDateId)
        }
    }

    // Generates recurring class sessions
    private suspend fun generateRecurringClassDates(
        subjectId: Int,
        startDateStr: String,
        endDateStr: String,
        daysOfWeek: List<Int>,
        startTime: String,
        endTime: String
    ) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        try {
            val start = sdf.parse(startDateStr) ?: return
            val end = sdf.parse(endDateStr) ?: return

            val calendar = Calendar.getInstance()
            calendar.time = start

            val limitCalendar = Calendar.getInstance()
            limitCalendar.time = start
            limitCalendar.add(Calendar.YEAR, 1) // Safe boundary (maximum one year schedule)

            val stopTime = if (end.time > limitCalendar.timeInMillis) limitCalendar.timeInMillis else end.time

            val datesToInsert = mutableListOf<ClassDate>()

            while (calendar.timeInMillis <= stopTime) {
                val currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
                if (daysOfWeek.contains(currentDayOfWeek)) {
                    val dateFormatted = sdf.format(calendar.time)
                    datesToInsert.add(
                        ClassDate(
                            subjectId = subjectId,
                            date = dateFormatted,
                            startTime = startTime,
                            endTime = endTime,
                            isCompleted = false,
                            notes = ""
                        )
                    )
                }
                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }

            if (datesToInsert.isNotEmpty()) {
                repository.insertClassDates(datesToInsert)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

data class SubjectStats(
    val totalClasses: Int,
    val attendedClasses: Int,
    val percentage: Int
)

class SubjectViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SubjectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SubjectViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
