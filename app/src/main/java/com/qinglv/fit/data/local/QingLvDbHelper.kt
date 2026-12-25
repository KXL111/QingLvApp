package com.qinglv.fit.data.local

import android.content.ContentValues
import androidx.core.database.sqlite.transaction
import com.qinglv.fit.data.model.ExerciseLoad
import com.qinglv.fit.data.model.TrainingEntry
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.model.BodyMetric
import com.qinglv.fit.data.model.BodyPart
import com.qinglv.fit.data.model.BodyRecord
import com.qinglv.fit.data.model.CheckInRecord
import com.qinglv.fit.data.model.SplitDay
import com.qinglv.fit.data.model.TreadmillSession
import java.time.LocalDate
import kotlin.math.roundToInt

class QingLvDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE body_metrics (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                unit TEXT NOT NULL,
                color_hex INTEGER NOT NULL,
                lower_is_better INTEGER NOT NULL,
                is_built_in INTEGER NOT NULL,
                sort_order INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE body_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                metric_id TEXT NOT NULL,
                date_epoch_day INTEGER NOT NULL,
                value REAL NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX idx_body_records_metric_date
            ON body_records (metric_id, date_epoch_day)
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE treadmill_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date_epoch_day INTEGER NOT NULL,
                distance_km REAL NOT NULL,
                duration_min INTEGER NOT NULL,
                calories_kcal INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE check_ins (
                date_epoch_day INTEGER PRIMARY KEY,
                mask INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE exercise_completions (
                date_epoch_day INTEGER NOT NULL,
                split_id TEXT NOT NULL,
                exercise_id TEXT NOT NULL,
                PRIMARY KEY (date_epoch_day, split_id, exercise_id)
            )
            """.trimIndent()
        )

        createTrainingStorage(db)
        createChoices(db)
        createSplitPlan(db)
        seedBuiltInMetrics(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 6) createSplitPlan(db)
        if (oldVersion < 5) createChoices(db)
        if (oldVersion < 4) createTrainingStorage(db)
        if (oldVersion < 3) {
            val wCv = ContentValues().apply { put("color_hex", 0xFF165CB9L) }
            val fCv = ContentValues().apply { put("color_hex", 0xFF7040B9L) }
            db.update("body_metrics", wCv, "id = ?", arrayOf(METRIC_WEIGHT))
            db.update("body_metrics", fCv, "id = ?", arrayOf(METRIC_BODY_FAT))
        }
    }

    private fun createSplitPlan(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS split_plan (part_id TEXT PRIMARY KEY, split_id TEXT NOT NULL)")
    }

    fun splitPlan(): Map<SplitDay, Set<BodyPart>> {
        val grouped = mutableMapOf<SplitDay, MutableSet<BodyPart>>()
        readableDatabase.rawQuery("SELECT part_id, split_id FROM split_plan", null).use { c ->
            while (c.moveToNext()) {
                val partId = c.getString(0)
                val splitId = c.getString(1)
                val part = BodyPart.entries.firstOrNull { it.id == partId } ?: continue
                val day = SplitDay.entries.firstOrNull { it.id == splitId } ?: continue
                grouped.getOrPut(day) { mutableSetOf() }.add(part)
            }
        }
        if (grouped.isEmpty()) return ExerciseCatalog.defaultSplitPlan
        val plan = SplitDay.entries.associateWith { grouped[it].orEmpty().toSet() }
        return if (ExerciseCatalog.isValidSplitPlan(plan)) plan else ExerciseCatalog.defaultSplitPlan
    }

    @Synchronized
    fun saveSplitPlan(plan: Map<SplitDay, Set<BodyPart>>) {
        writableDatabase.transaction {
            delete("split_plan", null, null)
            if (!ExerciseCatalog.isDefaultSplitPlan(plan)) {
                SplitDay.entries.forEach { day ->
                    plan[day].orEmpty().forEach { part ->
                        val cv = ContentValues().apply {
                            put("part_id", part.id)
                            put("split_id", day.id)
                        }
                        insertWithOnConflict("split_plan", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                    }
                }
            }
        }
    }

    private fun createChoices(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE exercise_choices (exercise_id TEXT PRIMARY KEY)")
    }

    fun choices(): Set<String> = buildSet {
        readableDatabase.rawQuery("SELECT exercise_id FROM exercise_choices", null).use { c ->
            while (c.moveToNext()) add(c.getString(0))
        }
    }

    fun chooseExercises(options: Set<String>, selected: Set<String>) {
        writableDatabase.transaction {
            for (id in options) {
                if (id in selected) execSQL("INSERT OR IGNORE INTO exercise_choices VALUES (?)", arrayOf(id))
                else delete("exercise_choices", "exercise_id = ?", arrayOf(id))
            }
        }
    }

    private fun createTrainingStorage(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE exercise_plans (
            exercise_id TEXT PRIMARY KEY, sets_count INTEGER NOT NULL,
            reps INTEGER NOT NULL, kg_each REAL NOT NULL)""")
        // 旧打卡保留空值，不能用后续设定的重量回填。
        db.execSQL("ALTER TABLE exercise_completions ADD COLUMN sets_count INTEGER")
        db.execSQL("ALTER TABLE exercise_completions ADD COLUMN reps INTEGER")
        db.execSQL("ALTER TABLE exercise_completions ADD COLUMN kg_each REAL")
    }

    @Synchronized
    fun saveLoad(day: Long, exerciseId: String, load: ExerciseLoad) {
        writableDatabase.transaction {
            val values = ContentValues().apply {
                put("sets_count", load.sets)
                put("reps", load.reps)
                put("kg_each", load.kgPerDumbbell)
            }
            update("exercise_completions", values, "date_epoch_day = ? AND exercise_id = ?",
                arrayOf(day.toString(), exerciseId))
            values.put("exercise_id", exerciseId)
            replaceOrThrow("exercise_plans", null, values)
        }
    }

    fun exercisePlans(): Map<String, ExerciseLoad> = buildMap {
        readableDatabase.rawQuery("SELECT exercise_id, sets_count, reps, kg_each FROM exercise_plans", null).use { c ->
            while (c.moveToNext()) put(c.getString(0), ExerciseLoad(c.getInt(1), c.getInt(2), c.getDouble(3)))
        }
    }

    fun recentTraining(): Map<String, List<TrainingEntry>> {
        val history = mutableMapOf<String, MutableList<TrainingEntry>>()
        readableDatabase.rawQuery("""SELECT exercise_id, date_epoch_day, sets_count, reps, kg_each
            FROM exercise_completions WHERE sets_count IS NOT NULL ORDER BY date_epoch_day DESC""", null).use { c ->
            while (c.moveToNext()) {
                val entries = history.getOrPut(c.getString(0)) { mutableListOf() }
                if (entries.size < 5) entries.add(TrainingEntry(c.getLong(1),
                    ExerciseLoad(c.getInt(2), c.getInt(3), c.getDouble(4))))
            }
        }
        return history
    }

    private fun seedBuiltInMetrics(db: SQLiteDatabase) {
        val weightValues = ContentValues().apply {
            put("id", METRIC_WEIGHT)
            put("name", "体重")
            put("unit", "kg")
            put("color_hex", 0xFF165CB9L)
            put("lower_is_better", 1)
            put("is_built_in", 1)
            put("sort_order", 0)
        }
        val fatValues = ContentValues().apply {
            put("id", METRIC_BODY_FAT)
            put("name", "体脂率")
            put("unit", "%")
            put("color_hex", 0xFF7040B9L)
            put("lower_is_better", 1)
            put("is_built_in", 1)
            put("sort_order", 1)
        }
        db.insertWithOnConflict("body_metrics", null, weightValues, SQLiteDatabase.CONFLICT_IGNORE)
        db.insertWithOnConflict("body_metrics", null, fatValues, SQLiteDatabase.CONFLICT_IGNORE)
    }

    @Synchronized
    fun getAllMetrics(): List<BodyMetric> {
        val list = mutableListOf<BodyMetric>()
        readableDatabase.rawQuery(
            "SELECT id, name, unit, color_hex, lower_is_better, is_built_in, sort_order FROM body_metrics ORDER BY sort_order ASC, rowid ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    BodyMetric(
                        id = cursor.getString(0),
                        name = cursor.getString(1),
                        unit = cursor.getString(2),
                        colorHex = cursor.getLong(3),
                        lowerIsBetter = cursor.getInt(4) == 1,
                        isBuiltIn = cursor.getInt(5) == 1,
                        sortOrder = cursor.getInt(6)
                    )
                )
            }
        }
        return list
    }

    @Synchronized
    fun insertMetric(metric: BodyMetric) {
        val cv = ContentValues().apply {
            put("id", metric.id)
            put("name", metric.name)
            put("unit", metric.unit)
            put("color_hex", metric.colorHex)
            put("lower_is_better", if (metric.lowerIsBetter) 1 else 0)
            put("is_built_in", if (metric.isBuiltIn) 1 else 0)
            put("sort_order", metric.sortOrder)
        }
        writableDatabase.insert("body_metrics", null, cv)
    }

    @Synchronized
    fun deleteMetric(metricId: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("body_records", "metric_id = ?", arrayOf(metricId))
            db.delete("body_metrics", "id = ? AND is_built_in = 0", arrayOf(metricId))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun getAllBodyRecords(): List<BodyRecord> {
        val list = mutableListOf<BodyRecord>()
        readableDatabase.rawQuery(
            "SELECT id, metric_id, date_epoch_day, value, note, created_at FROM body_records ORDER BY date_epoch_day DESC, created_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    BodyRecord(
                        id = cursor.getLong(0),
                        metricId = cursor.getString(1),
                        dateEpochDay = cursor.getLong(2),
                        value = cursor.getDouble(3),
                        note = cursor.getString(4),
                        createdAt = cursor.getLong(5)
                    )
                )
            }
        }
        return list
    }

    @Synchronized
    fun insertBodyRecord(record: BodyRecord): Long {
        val cv = ContentValues().apply {
            put("metric_id", record.metricId)
            put("date_epoch_day", record.dateEpochDay)
            put("value", record.value)
            put("note", record.note)
            put("created_at", record.createdAt)
        }
        return writableDatabase.insertOrThrow("body_records", null, cv)
    }

    @Synchronized
    fun updateBodyRecord(record: BodyRecord) {
        val cv = ContentValues().apply {
            put("date_epoch_day", record.dateEpochDay)
            put("value", record.value)
            put("note", record.note)
        }
        writableDatabase.update("body_records", cv, "id = ?", arrayOf(record.id.toString()))
    }

    @Synchronized
    fun deleteBodyRecord(id: Long) {
        writableDatabase.delete("body_records", "id = ?", arrayOf(id.toString()))
    }

    @Synchronized
    fun getAllTreadmillSessions(): List<TreadmillSession> {
        val list = mutableListOf<TreadmillSession>()
        readableDatabase.rawQuery(
            "SELECT id, date_epoch_day, distance_km, duration_min, calories_kcal, note, created_at FROM treadmill_sessions ORDER BY date_epoch_day DESC, created_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    TreadmillSession(
                        id = cursor.getLong(0),
                        dateEpochDay = cursor.getLong(1),
                        distanceKm = cursor.getDouble(2),
                        durationMin = cursor.getInt(3),
                        caloriesKcal = cursor.getInt(4),
                        note = cursor.getString(5),
                        createdAt = cursor.getLong(6)
                    )
                )
            }
        }
        return list
    }

    @Synchronized
    fun insertTreadmillSession(session: TreadmillSession): Long {
        val cv = ContentValues().apply {
            put("date_epoch_day", session.dateEpochDay)
            put("distance_km", session.distanceKm)
            put("duration_min", session.durationMin)
            put("calories_kcal", session.caloriesKcal)
            put("note", session.note)
            put("created_at", session.createdAt)
        }
        return writableDatabase.insert("treadmill_sessions", null, cv)
    }

    @Synchronized
    fun deleteTreadmillSession(id: Long) {
        writableDatabase.delete("treadmill_sessions", "id = ?", arrayOf(id.toString()))
    }

    @Synchronized
    fun getAllCheckIns(): Map<Long, CheckInRecord> {
        val map = mutableMapOf<Long, CheckInRecord>()
        readableDatabase.rawQuery(
            "SELECT date_epoch_day, mask, note FROM check_ins",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val day = cursor.getLong(0)
                map[day] = CheckInRecord(
                    dateEpochDay = day,
                    mask = cursor.getInt(1),
                    note = cursor.getString(2)
                )
            }
        }
        return map
    }

    @Synchronized
    fun addCheckInFlag(dateEpochDay: Long, flag: Int, note: String = "") {
        val db = writableDatabase
        var currentMask = 0
        var currentNote = ""
        db.rawQuery(
            "SELECT mask, note FROM check_ins WHERE date_epoch_day = ?",
            arrayOf(dateEpochDay.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                currentMask = c.getInt(0)
                currentNote = c.getString(1)
            }
        }
        val newMask = currentMask or flag
        val newNote = if (note.isNotBlank()) note else currentNote
        val cv = ContentValues().apply {
            put("date_epoch_day", dateEpochDay)
            put("mask", newMask)
            put("note", newNote)
        }
        db.insertWithOnConflict("check_ins", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    @Synchronized
    fun toggleCheckInFlag(dateEpochDay: Long, flag: Int) {
        val db = writableDatabase
        var currentMask = 0
        var currentNote = ""
        db.rawQuery(
            "SELECT mask, note FROM check_ins WHERE date_epoch_day = ?",
            arrayOf(dateEpochDay.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                currentMask = c.getInt(0)
                currentNote = c.getString(1)
            }
        }
        val newMask = if ((currentMask and flag) != 0) currentMask and flag.inv() else currentMask or flag
        if (newMask == 0) {
            db.delete("check_ins", "date_epoch_day = ?", arrayOf(dateEpochDay.toString()))
        } else {
            val cv = ContentValues().apply {
                put("date_epoch_day", dateEpochDay)
                put("mask", newMask)
                put("note", currentNote)
            }
            db.insertWithOnConflict("check_ins", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    @Synchronized
    fun getCompletionsForDate(dateEpochDay: Long): Set<String> {
        val result = mutableSetOf<String>()
        readableDatabase.rawQuery(
            "SELECT split_id, exercise_id FROM exercise_completions WHERE date_epoch_day = ?",
            arrayOf(dateEpochDay.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add("${cursor.getString(0)}:${cursor.getString(1)}")
            }
        }
        return result
    }

    @Synchronized
    fun setExerciseCompleted(dateEpochDay: Long, splitId: String, exerciseId: String, completed: Boolean) {
        val db = writableDatabase
        if (completed) {
            db.execSQL("""INSERT OR IGNORE INTO exercise_completions
                (date_epoch_day, split_id, exercise_id, sets_count, reps, kg_each)
                SELECT ?, ?, input.id, p.sets_count, p.reps, p.kg_each
                FROM (SELECT ? AS id) input LEFT JOIN exercise_plans p ON p.exercise_id = input.id""",
                arrayOf(dateEpochDay, splitId, exerciseId))
        } else {
            db.delete(
                "exercise_completions",
                "date_epoch_day = ? AND split_id = ? AND exercise_id = ?",
                arrayOf(dateEpochDay.toString(), splitId, exerciseId)
            )
        }
    }

    @Synchronized
    fun seedSampleData(todayEpochDay: Long = LocalDate.now().toEpochDay()) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("body_records", null, null)
            db.delete("treadmill_sessions", null, null)
            db.delete("check_ins", null, null)
            db.delete("exercise_completions", null, null)
            db.delete("exercise_plans", null, null)
            seedBuiltInMetrics(db)

            val baseTime = System.currentTimeMillis() - 30L * 86_400_000L
            // 30-day realistic fat-loss journey: weight 74.2 -> 71.1 kg, body fat 23.4% -> 20.6%
            val weightOffsets = listOf(
                29 to 74.2, 26 to 74.0, 24 to 73.6, 21 to 73.7, 19 to 73.2,
                16 to 72.9, 14 to 72.6, 12 to 72.4, 9 to 72.5, 7 to 72.0,
                5 to 71.7, 3 to 71.5, 1 to 71.3, 0 to 71.1
            )
            for ((daysAgo, value) in weightOffsets) {
                val cv = ContentValues().apply {
                    put("metric_id", METRIC_WEIGHT)
                    put("date_epoch_day", todayEpochDay - daysAgo)
                    put("value", value)
                    put("note", if (daysAgo == 0) "晨起空腹称重" else "")
                    put("created_at", baseTime + (30 - daysAgo) * 86_400_000L)
                }
                db.insert("body_records", null, cv)
            }

            val fatOffsets = listOf(
                29 to 23.4, 24 to 23.1, 19 to 22.6, 14 to 22.0,
                9 to 21.7, 5 to 21.2, 1 to 20.8, 0 to 20.6
            )
            for ((daysAgo, value) in fatOffsets) {
                val cv = ContentValues().apply {
                    put("metric_id", METRIC_BODY_FAT)
                    put("date_epoch_day", todayEpochDay - daysAgo)
                    put("value", value)
                    put("note", "")
                    put("created_at", baseTime + (30 - daysAgo) * 86_400_000L + 60_000L)
                }
                db.insert("body_records", null, cv)
            }

            val cardioSamples = listOf(
                Triple(22, 3.2, 24),
                Triple(18, 3.6, 26),
                Triple(14, 4.0, 29),
                Triple(10, 4.2, 30),
                Triple(6, 4.6, 32),
                Triple(3, 5.0, 34),
                Triple(1, 4.5, 30)
            )
            for ((daysAgo, dist, mins) in cardioSamples) {
                val kcal = (dist * 72 * 1.02).roundToInt()
                val cv = ContentValues().apply {
                    put("date_epoch_day", todayEpochDay - daysAgo)
                    put("distance_km", dist)
                    put("duration_min", mins)
                    put("calories_kcal", kcal)
                    put("note", if (daysAgo <= 3) "坡度 2% 节奏跑" else "慢跑热身")
                    put("created_at", baseTime + (30 - daysAgo) * 86_400_000L + 3600_000L)
                }
                db.insert("treadmill_sessions", null, cv)
            }

            // Recent 8-day streak + earlier sporadic check-ins
            val checkInDays = listOf(
                26 to CheckInRecord.MASK_STRENGTH,
                24 to CheckInRecord.MASK_STRENGTH,
                22 to (CheckInRecord.MASK_STRENGTH or CheckInRecord.MASK_CARDIO),
                20 to CheckInRecord.MASK_MANUAL,
                18 to CheckInRecord.MASK_CARDIO,
                16 to CheckInRecord.MASK_STRENGTH,
                14 to (CheckInRecord.MASK_STRENGTH or CheckInRecord.MASK_CARDIO),
                12 to CheckInRecord.MASK_STRENGTH,
                10 to CheckInRecord.MASK_CARDIO,
                7 to CheckInRecord.MASK_STRENGTH,
                6 to CheckInRecord.MASK_CARDIO,
                5 to CheckInRecord.MASK_STRENGTH,
                4 to CheckInRecord.MASK_MANUAL,
                3 to (CheckInRecord.MASK_STRENGTH or CheckInRecord.MASK_CARDIO),
                2 to CheckInRecord.MASK_STRENGTH,
                1 to (CheckInRecord.MASK_STRENGTH or CheckInRecord.MASK_CARDIO)
            )
            for ((daysAgo, mask) in checkInDays) {
                val cv = ContentValues().apply {
                    put("date_epoch_day", todayEpochDay - daysAgo)
                    put("mask", mask)
                    put("note", "")
                }
                db.insertWithOnConflict("check_ins", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun clearAllUserData() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("body_records", null, null)
            db.delete("treadmill_sessions", null, null)
            db.delete("check_ins", null, null)
            db.delete("exercise_completions", null, null)
            db.delete("exercise_plans", null, null)
            db.delete("exercise_choices", null, null)
            db.delete("split_plan", null, null)
            db.delete("body_metrics", "is_built_in = 0", null)
            seedBuiltInMetrics(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        private const val DB_NAME = "qinglv_fit.db"
        private const val DB_VERSION = 6

        const val METRIC_WEIGHT = "weight"
        const val METRIC_BODY_FAT = "body_fat"
    }
}
