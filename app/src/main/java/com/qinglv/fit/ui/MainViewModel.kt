package com.qinglv.fit.ui

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.core.database.sqlite.transaction
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import com.qinglv.fit.data.model.ExerciseLoad
import com.qinglv.fit.data.model.TrainingEntry
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.local.QingLvDbHelper
import com.qinglv.fit.data.model.BodyMetric
import com.qinglv.fit.data.model.BodyPart
import com.qinglv.fit.data.model.BodyRecord
import com.qinglv.fit.data.model.CheckInRecord
import com.qinglv.fit.data.model.SplitDay
import com.qinglv.fit.data.model.TreadmillSession
import com.qinglv.fit.domain.FitnessAnalytics
import com.qinglv.fit.domain.StreakSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class SnackbarNotice(val id: Long, val message: String)

data class MainUiState(
    val isLoading: Boolean = true,
    val todayEpochDay: Long = LocalDate.now().toEpochDay(),
    val metrics: List<BodyMetric> = emptyList(),
    val records: List<BodyRecord> = emptyList(),
    val treadmillSessions: List<TreadmillSession> = emptyList(),
    val checkIns: Map<Long, CheckInRecord> = emptyMap(),
    val plans: Map<String, ExerciseLoad> = emptyMap(),
    val trainingHistory: Map<String, List<TrainingEntry>> = emptyMap(),
    val choices: Set<String> = emptySet(),
    val splitPlan: Map<SplitDay, Set<BodyPart>> = ExerciseCatalog.defaultSplitPlan,
    val todayCompletions: Set<String> = emptySet(),
    val streakSummary: StreakSummary = StreakSummary(0, 0, 0, false),
    val snackbar: SnackbarNotice? = null
) {
    fun recordsFor(metricId: String): List<BodyRecord> =
        records.filter { it.metricId == metricId }

    fun latestWeightKg(): Double? =
        records.firstOrNull { it.metricId == QingLvDbHelper.METRIC_WEIGHT }?.value

    fun completedIdsFor(splitDay: SplitDay): Set<String> {
        val prefix = "${splitDay.id}:"
        return todayCompletions
            .filter { it.startsWith(prefix) }
            .map { it.removePrefix(prefix) }
            .toSet()
    }

    val hasAnyUserData: Boolean
        get() = plans.isNotEmpty() || todayCompletions.isNotEmpty() || records.isNotEmpty() || treadmillSessions.isNotEmpty() || checkIns.isNotEmpty()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = QingLvDbHelper(application.applicationContext)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val operations = Mutex()
    private var nextNoticeId = 0L

    private fun notice(message: String?): SnackbarNotice? =
        message?.let { SnackbarNotice(++nextNoticeId, it) }

    init {
        refreshAll()
    }

    // 读改写和随后的状态回读属于同一操作，防止快速点按时旧快照覆盖新快照。
    private fun runDb(action: () -> Unit) {
        viewModelScope.launch {
            operations.withLock {
                try {
                    withContext(Dispatchers.IO) { action() }
                } catch (error: SQLiteException) {
                    _uiState.update { it.copy(isLoading = false, snackbar = notice("本地数据读写失败，请重试")) }
                }
            }
        }
    }

    fun refreshAll(message: String? = null) = runDb { reload(message) }

    private fun reload(message: String? = null) {
        val today = LocalDate.now().toEpochDay()
        val metrics = db.getAllMetrics()
        val records = db.getAllBodyRecords()
        val sessions = db.getAllTreadmillSessions()
        val checkIns = db.getAllCheckIns()
        val completions = db.getCompletionsForDate(today)
        val checkedDays = checkIns.values.filter { it.isChecked }.map { it.dateEpochDay }.toSet()
        val streak = FitnessAnalytics.calculateStreaks(checkedDays, today)

        _uiState.value = MainUiState(
            isLoading = false,
            todayEpochDay = today,
            metrics = metrics,
            records = records,
            treadmillSessions = sessions,
            checkIns = checkIns,
            choices = db.choices(),
            splitPlan = db.splitPlan(),
            plans = db.exercisePlans(),
            trainingHistory = db.recentTraining(),
            todayCompletions = completions,
            streakSummary = streak,
            snackbar = notice(message)
        )
    }

    private fun refreshRecords(message: String) {
        if (_uiState.value.todayEpochDay != LocalDate.now().toEpochDay()) {
            reload(message)
            return
        }
        val records = db.getAllBodyRecords()
        _uiState.update { it.copy(records = records, snackbar = notice(message)) }
    }

    fun consumeSnackbar(id: Long) {
        _uiState.update { if (it.snackbar?.id == id) it.copy(snackbar = null) else it }
    }

    fun addMetric(name: String, unit: String, colorHex: Long, lowerIsBetter: Boolean) {
        val cleanName = name.trim()
        val cleanUnit = unit.trim()
        if (cleanName.isEmpty() || cleanUnit.isEmpty()) return

        runDb {
            val nextOrder = (_uiState.value.metrics.maxOfOrNull { it.sortOrder } ?: 1) + 1
            val metric = BodyMetric(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                unit = cleanUnit,
                colorHex = colorHex,
                lowerIsBetter = lowerIsBetter,
                isBuiltIn = false,
                sortOrder = nextOrder
            )
            db.insertMetric(metric)
            reload("已添加指标「$cleanName」")
        }
    }

    fun deleteMetric(metric: BodyMetric) {
        if (metric.isBuiltIn) return
        runDb {
            db.deleteMetric(metric.id)
            reload("已删除指标「${metric.name}」")
        }
    }

    fun addBodyRecords(entries: List<Pair<String, Double>>, dateEpochDay: Long, note: String) {
        if (entries.isEmpty()) return
        runDb {
            val now = System.currentTimeMillis()
            db.writableDatabase.transaction {
                entries.forEachIndexed { idx, (metricId, value) ->
                    db.insertBodyRecord(
                        BodyRecord(
                            metricId = metricId,
                            dateEpochDay = dateEpochDay,
                            value = value,
                            note = note.trim(),
                            createdAt = now + idx
                        )
                    )
                }
            }
            val msg = if (entries.size == 1) "已记录 1 项数据" else "已记录 ${entries.size} 项数据"
            refreshRecords(msg)
        }
    }

    fun updateBodyRecord(record: BodyRecord, newValue: Double, newDateEpochDay: Long, newNote: String) {
        runDb {
            db.updateBodyRecord(
                record.copy(
                    value = newValue,
                    dateEpochDay = newDateEpochDay,
                    note = newNote.trim()
                )
            )
            refreshRecords("已更新记录")
        }
    }

    fun deleteBodyRecord(recordId: Long) {
        runDb {
            db.deleteBodyRecord(recordId)
            refreshRecords("已删除该条记录")
        }
    }

    fun saveLoad(exerciseId: String, load: ExerciseLoad) {
        runDb {
            db.saveLoad(LocalDate.now().toEpochDay(), exerciseId, load)
            reload("训练参数已保存")
        }
    }

    fun saveSplitPlan(plan: Map<SplitDay, Set<BodyPart>>) {
        if (!ExerciseCatalog.isValidSplitPlan(plan)) return
        runDb {
            db.saveSplitPlan(plan)
            reload("已更新三分化部位搭配")
        }
    }

    fun chooseExercises(day: SplitDay, selection: Set<String>) {
        runDb {
            val plan = db.splitPlan()
            val options = ExerciseCatalog.pairs(day, plan).map { it.second.id }.toSet()
            db.chooseExercises(options, selection)
            reload("已更新${ExerciseCatalog.dayTitle(day, plan)}动作")
        }
    }

    private fun trainingList(day: SplitDay, completed: Set<String>, plan: Map<SplitDay, Set<BodyPart>>) =
        ExerciseCatalog.exercisesFor(
            day,
            db.choices(),
            completed.filter { it.startsWith("${day.id}:") }.map { it.removePrefix("${day.id}:") }.toSet(),
            plan
        )

    fun toggleExercise(splitDay: SplitDay, exerciseId: String) {
        runDb {
            val today = LocalDate.now().toEpochDay()
            val key = "${splitDay.id}:$exerciseId"
            val existing = db.getCompletionsForDate(today)
            val plan = db.splitPlan()
            if (trainingList(splitDay, existing, plan).none { it.id == exerciseId }) {
                reload()
                return@runDb
            }
            val currentlyDone = key in existing
            val nextDone = !currentlyDone
            db.setExerciseCompleted(today, splitDay.id, exerciseId, nextDone)

            val updatedCompletions = db.getCompletionsForDate(today)
            val splitExercises = trainingList(splitDay, updatedCompletions, plan)
            val allDoneNow = splitExercises.all { "${splitDay.id}:${it.id}" in updatedCompletions }

            var message: String? = null
            if (nextDone && allDoneNow) {
                db.addCheckInFlag(today, CheckInRecord.MASK_STRENGTH)
                message = "已完成今日${ExerciseCatalog.dayTitle(splitDay, plan)}，自动为你打卡"
            }
            reload(message)
        }
    }

    fun completeSplitCheckIn(splitDay: SplitDay) {
        runDb {
            val today = LocalDate.now().toEpochDay()
            val plan = db.splitPlan()
            val splitExercises = trainingList(splitDay, db.getCompletionsForDate(today), plan)
            db.writableDatabase.transaction {
                splitExercises.forEach { ex ->
                    db.setExerciseCompleted(today, splitDay.id, ex.id, true)
                }
                db.addCheckInFlag(today, CheckInRecord.MASK_STRENGTH)
            }
            reload("今日${ExerciseCatalog.dayTitle(splitDay, plan)}打卡成功")
        }
    }

    fun addTreadmillSession(
        dateEpochDay: Long,
        distanceKm: Double,
        durationMin: Int,
        caloriesKcal: Int,
        note: String,
        syncCheckIn: Boolean
    ) {
        runDb {
            db.insertTreadmillSession(
                TreadmillSession(
                    dateEpochDay = dateEpochDay,
                    distanceKm = distanceKm,
                    durationMin = durationMin,
                    caloriesKcal = caloriesKcal,
                    note = note.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
            if (syncCheckIn) {
                db.addCheckInFlag(dateEpochDay, CheckInRecord.MASK_CARDIO)
            }
            reload(if (syncCheckIn) "已记录跑步机数据并完成打卡" else "已记录跑步机数据")
        }
    }

    fun deleteTreadmillSession(id: Long) {
        runDb {
            db.deleteTreadmillSession(id)
            reload("已删除跑步记录")
        }
    }

    fun toggleTodayCheckIn() {
        val today = LocalDate.now().toEpochDay()
        runDb {
            val existing = db.getAllCheckIns()[today]
            val msg = if (existing == null || !existing.isChecked) {
                db.addCheckInFlag(today, CheckInRecord.MASK_MANUAL)
                "今日打卡成功，继续保持"
            } else if (existing.hasManual) {
                db.toggleCheckInFlag(today, CheckInRecord.MASK_MANUAL)
                null
            } else {
                // Already checked in via strength/cardio; add manual mark
                db.addCheckInFlag(today, CheckInRecord.MASK_MANUAL)
                "已补充今日手动打卡"
            }
            reload(msg)
        }
    }

    fun toggleManualCheckInForDay(dateEpochDay: Long) {
        runDb {
            val existing = db.getAllCheckIns()[dateEpochDay]
            val wasManual = existing?.hasManual == true
            db.toggleCheckInFlag(dateEpochDay, CheckInRecord.MASK_MANUAL)
            val msg = if (!wasManual) "已完成补卡" else "已取消手动打卡"
            reload(msg)
        }
    }

    fun loadSampleData() {
        runDb {
            db.seedSampleData(LocalDate.now().toEpochDay())
            reload("已加载 30 天示例数据，可随时清空")
        }
    }

    fun clearAllData() {
        runDb {
            db.clearAllUserData()
            reload("已清空全部记录，重新出发")
        }
    }
}
