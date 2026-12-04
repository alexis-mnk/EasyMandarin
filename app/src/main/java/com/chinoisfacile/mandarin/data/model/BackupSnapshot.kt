package com.chinoisfacile.mandarin.data.model

import com.chinoisfacile.mandarin.data.cloud.UnsupportedBackupSchemaException
import com.chinoisfacile.mandarin.data.local.entity.DailyStudyTimeEntity
import com.chinoisfacile.mandarin.data.local.entity.LessonEntity
import com.chinoisfacile.mandarin.data.local.entity.UserStatsEntity
import com.chinoisfacile.mandarin.data.local.entity.WordProgressEntity
import com.chinoisfacile.mandarin.domain.time.DailyStudyTime
import java.time.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

@Serializable
data class BackupSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val updatedAtEpochMillis: Long = 0L,
    val wordProgress: List<WordProgressBackup> = emptyList(),
    val userStats: UserStatsBackup = UserStatsBackup(),
    val preferences: BackupPreferences = BackupPreferences(),
    val lessonProgress: List<LessonProgressBackup> = emptyList(),
    val dailyStudyTime: List<DailyStudyTimeBackup> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class WordProgressBackup(
    val wordId: String,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val nextReviewEpochDay: Long = 0L,
    val lastReviewedEpochDay: Long? = null,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
)

@Serializable
data class UserStatsBackup(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val sessionsCompleted: Int = 0,
    val lastStudyEpochDay: Long? = null,
)

@Serializable
data class BackupPreferences(
    val completedStepLessons: Set<String> = emptySet(),
    val studyEpochDays: Set<String> = emptySet(),
    val sessionAccuracySum: Int = 0,
    val sessionAccuracyCount: Int = 0,
    val showPinyinByDefault: Boolean? = null,
    val toneColorsEnabled: Boolean? = null,
    val soundEffectsEnabled: Boolean? = null,
    val selectedHskLevel: Int? = null,
)

@Serializable
data class LessonProgressBackup(
    val lessonId: String,
    val isUnlocked: Boolean = false,
    val isCompleted: Boolean = false,
    val bestScore: Int = 0,
    val completedCount: Int = 0,
)

@Serializable
data class DailyStudyTimeBackup(
    val date: String,
    val durationSeconds: Long = 0L,
)

val BackupJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

val BackupPrettyJson: Json = Json(BackupJson) {
    prettyPrint = true
}

class InvalidBackupFormatException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

object BackupSnapshotParser {
    private val recognizedTopLevelKeys = setOf(
        "schemaVersion",
        "updatedAtEpochMillis",
        "wordProgress",
        "userStats",
        "preferences",
        "lessonProgress",
        "dailyStudyTime",
    )

    fun encodePretty(snapshot: BackupSnapshot): String =
        BackupPrettyJson.encodeToString(BackupSnapshot.serializer(), snapshot)

    fun parseAndValidate(rawJson: String): Result<BackupSnapshot> {
        if (rawJson.isBlank()) {
            return Result.failure(InvalidBackupFormatException("Backup file is empty."))
        }

        return try {
            val element = BackupJson.parseToJsonElement(rawJson)
            if (element !is JsonObject) {
                return Result.failure(
                    InvalidBackupFormatException("Backup root must be a JSON object."),
                )
            }
            if (element.keys.none { it in recognizedTopLevelKeys }) {
                return Result.failure(
                    InvalidBackupFormatException("JSON does not match EasyMandarin backup schema."),
                )
            }

            val snapshot = BackupJson.decodeFromJsonElement(BackupSnapshot.serializer(), element)

            if (snapshot.schemaVersion < 1) {
                return Result.failure(
                    InvalidBackupFormatException("Invalid schemaVersion: ${snapshot.schemaVersion}"),
                )
            }
            if (snapshot.schemaVersion > BackupSnapshot.CURRENT_SCHEMA_VERSION) {
                return Result.failure(
                    UnsupportedBackupSchemaException(
                        remoteVersion = snapshot.schemaVersion,
                        maxSupportedVersion = BackupSnapshot.CURRENT_SCHEMA_VERSION,
                    ),
                )
            }
            for (wp in snapshot.wordProgress) {
                if (wp.wordId.isBlank() || !wp.easeFactor.isFinite()) {
                    return Result.failure(
                        InvalidBackupFormatException("Invalid wordProgress entry."),
                    )
                }
            }
            for (lp in snapshot.lessonProgress) {
                if (lp.lessonId.isBlank()) {
                    return Result.failure(
                        InvalidBackupFormatException("Invalid lessonProgress entry."),
                    )
                }
            }
            for (dt in snapshot.dailyStudyTime) {
                if (dt.durationSeconds < 0L) {
                    return Result.failure(
                        InvalidBackupFormatException("Negative dailyStudyTime duration."),
                    )
                }
                if (runCatching { LocalDate.parse(dt.date.trim()) }.isFailure) {
                    return Result.failure(
                        InvalidBackupFormatException("Invalid dailyStudyTime date: ${dt.date}"),
                    )
                }
            }

            Result.success(snapshot)
        } catch (t: Throwable) {
            Result.failure(InvalidBackupFormatException("Malformed backup JSON.", t))
        }
    }
}

fun WordProgressEntity.toBackup(): WordProgressBackup = WordProgressBackup(
    wordId = wordId,
    easeFactor = easeFactor,
    intervalDays = intervalDays,
    repetitions = repetitions,
    nextReviewEpochDay = nextReviewEpochDay,
    lastReviewedEpochDay = lastReviewedEpochDay,
    correctCount = correctCount,
    wrongCount = wrongCount,
)

fun WordProgressBackup.toEntity(): WordProgressEntity = WordProgressEntity(
    wordId = wordId,
    repetitions = repetitions,
    easeFactor = easeFactor,
    intervalDays = intervalDays,
    nextReviewEpochDay = nextReviewEpochDay,
    lastReviewedEpochDay = lastReviewedEpochDay,
    correctCount = correctCount,
    wrongCount = wrongCount,
)

fun UserStatsEntity.toBackup(): UserStatsBackup = UserStatsBackup(
    currentStreak = currentStreak,
    bestStreak = longestStreak,
    sessionsCompleted = sessionsCompleted,
    lastStudyEpochDay = lastStudyEpochDay,
)

fun UserStatsBackup.toEntity(): UserStatsEntity = UserStatsEntity(
    id = 1,
    totalXp = 0,
    currentStreak = currentStreak.coerceAtLeast(0),
    longestStreak = bestStreak.coerceAtLeast(0),
    lastStudyEpochDay = lastStudyEpochDay,
    sessionsCompleted = sessionsCompleted.coerceAtLeast(0),
)

fun LessonEntity.toBackupOrNull(): LessonProgressBackup? {
    if (!isUnlocked && !isCompleted && bestScore <= 0 && completedCount <= 0) {
        return null
    }
    return LessonProgressBackup(
        lessonId = id,
        isUnlocked = isUnlocked,
        isCompleted = isCompleted,
        bestScore = bestScore,
        completedCount = completedCount,
    )
}

fun DailyStudyTimeEntity.toBackup(): DailyStudyTimeBackup = DailyStudyTimeBackup(
    date = date,
    durationSeconds = durationSeconds.coerceAtLeast(0L),
)

fun DailyStudyTimeEntity.toDomain(): DailyStudyTime = DailyStudyTime(
    date = date,
    durationSeconds = durationSeconds.coerceAtLeast(0L),
)

fun DailyStudyTimeBackup.toEntityOrNull(): DailyStudyTimeEntity? {
    if (durationSeconds <= 0L) return null
    val parsed = runCatching { LocalDate.parse(date.trim()) }.getOrNull() ?: return null
    return DailyStudyTimeEntity(
        date = parsed.toString(),
        durationSeconds = durationSeconds,
    )
}
