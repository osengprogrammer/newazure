package com.example.crashcourse.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.crashcourse.db.AppDatabase
import com.example.crashcourse.db.CheckInRecord
import com.example.crashcourse.domain.CheckInFilterState
import com.example.crashcourse.domain.CheckInQueryUseCase
import com.example.crashcourse.utils.ExportUtils
import kotlinx.coroutines.flow.Flow

// ✅ REQUIRED java.time imports
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class CheckInRecordViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)

    // ✅ DAO is properly defined
    private val checkInRecordDao = db.checkInRecordDao()

    private val queryUseCase = CheckInQueryUseCase(
        recordDao = checkInRecordDao,
        faceDao = db.faceDao()
    )

    // ✅ REQUIRED formatter (you were missing this)
    private val dateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun records(filter: CheckInFilterState): Flow<List<CheckInRecord>> =
        queryUseCase.query(filter)

    fun getFilteredCheckIns(
        nameFilter: String,
        startDate: String,
        endDate: String,
        classId: Int?,
        subClassId: Int?,
        gradeId: Int?,
        subGradeId: Int?,
        programId: Int?,
        roleId: Int?
    ): Flow<List<CheckInRecord>> =
        checkInRecordDao.getFilteredRecords(
            nameFilter = nameFilter,

            startDate = startDate
                .takeIf { it.isNotBlank() }
                ?.let {
                    LocalDate.parse(it, dateFormatter)
                        .atStartOfDay()
                },

            endDate = endDate
                .takeIf { it.isNotBlank() }
                ?.let {
                    LocalDate.parse(it, dateFormatter)
                        .atTime(LocalTime.MAX)
                },

            classId = classId,
            subClassId = subClassId,
            gradeId = gradeId,
            subGradeId = subGradeId,
            programId = programId,
            roleId = roleId
        )

    fun exportToPdf(records: List<CheckInRecord>) =
        ExportUtils.exportToPdf(getApplication(), records)

    fun exportToCsv(records: List<CheckInRecord>) =
        ExportUtils.exportToCsv(getApplication(), records)
}
