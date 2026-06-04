package com.example.data

import kotlinx.coroutines.flow.Flow

class SubjectRepository(private val subjectDao: SubjectDao) {
    val allSubjects: Flow<List<Subject>> = subjectDao.getAllSubjects()
    val allClassDates: Flow<List<ClassDate>> = subjectDao.getAllClassDates()

    suspend fun getSubjectById(id: Int): Subject? = subjectDao.getSubjectById(id)

    suspend fun insertSubject(subject: Subject): Long = subjectDao.insertSubject(subject)

    suspend fun deleteSubject(subject: Subject) = subjectDao.deleteSubject(subject)

    suspend fun updateSubject(subject: Subject) = subjectDao.updateSubject(subject)

    fun getClassDatesForSubject(subjectId: Int): Flow<List<ClassDate>> = 
        subjectDao.getClassDatesForSubject(subjectId)

    fun getClassDatesForDay(date: String): Flow<List<ClassDate>> = 
        subjectDao.getClassDatesForDay(date)

    suspend fun insertClassDate(classDate: ClassDate) = subjectDao.insertClassDate(classDate)

    suspend fun insertClassDates(classDates: List<ClassDate>) = subjectDao.insertClassDates(classDates)

    suspend fun updateClassDate(classDate: ClassDate) = subjectDao.updateClassDate(classDate)

    suspend fun deleteClassDateById(id: Int) = subjectDao.deleteClassDateById(id)
}
