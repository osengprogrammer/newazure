package com.example.crashcourse.domain

import com.example.crashcourse.db.CheckInRecord
import com.example.crashcourse.db.CheckInRecordDao
import com.example.crashcourse.db.FaceDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class CheckInQueryUseCase(
    private val recordDao: CheckInRecordDao,
    private val faceDao: FaceDao
) {

    fun query(filter: CheckInFilterState): Flow<List<CheckInRecord>> {

        val start = filter.startDate?.atStartOfDay()
        val end = filter.endDate?.atTime(23, 59, 59)

        return recordDao.getFilteredRecords(
            nameFilter = filter.name,
            startDate = start,
            endDate = end,
            classId = filter.classId,
            subClassId = filter.subClassId,
            gradeId = filter.gradeId,
            subGradeId = filter.subGradeId,
            programId = filter.programId,
            roleId = filter.roleId
        ).map { records ->

            // suspend call INSIDE flow operator → legal
            val validNames = faceDao.getAllFaces()
                .map { it.name }
                .toSet()

            records.filter { it.name in validNames }
        }
    }
}
