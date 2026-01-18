package com.example.crashcourse.domain

import com.example.crashcourse.db.CheckInRecord
import com.example.crashcourse.db.CheckInRecordDao
import java.time.LocalDateTime

class CheckInRecorderUseCase(
    private val dao: CheckInRecordDao
) {
    suspend fun record(
        faceId: String,
        name: String,
        timestamp: LocalDateTime,
        classId: Int? = null,
        subClassId: Int? = null,
        gradeId: Int? = null,
        subGradeId: Int? = null,
        programId: Int? = null,
        roleId: Int? = null
    ) {
        dao.insert(
            CheckInRecord(
                faceId = faceId,
                name = name,
                timestamp = timestamp,
                classId = classId,
                subClassId = subClassId,
                gradeId = gradeId,
                subGradeId = subGradeId,
                programId = programId,
                roleId = roleId
            )
        )
    }
}
