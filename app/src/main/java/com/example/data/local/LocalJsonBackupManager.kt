package com.example.data.local

import android.os.Build
import org.json.JSONArray
import org.json.JSONObject

class LocalJsonBackupManager(
    private val db: StudyFlowDatabase
) {
    suspend fun exportAllAsJson(userId: String): Pair<String, Int> {
        val root = JSONObject()
        root.put("schemaVersion", 2)
        root.put("app", "StudyFlow")
        root.put("exportedAt", System.currentTimeMillis())

        val user = db.userProfileDao().getUser(userId)
        val semesters = db.semesterDao().getAllSemesters(userId)
        val subjects = db.syllabusDao().getAllSubjects(userId)
        val units = db.syllabusDao().getAllUnits(userId)
        val chapters = db.syllabusDao().getAllChapters(userId)
        val lectures = db.syllabusDao().getAllLectures(userId)
        val dailyPlans = db.plannerDao().getAllDailyPlans(userId)
        val plannedLectures = db.plannerDao().getAllPlannedLectures(userId)
        val tasks = db.taskDao().getAllTasks(userId)
        val revisions = db.revisionDao().getAllRevisions(userId)
        val notes = db.notesBookmarksDao().getAllNotes(userId)
        val bookmarks = db.notesBookmarksDao().getAllBookmarks(userId)
        val notifPrefs = db.settingsAnalyticsDao().getNotificationPrefs(userId)
        val snapshots = db.settingsAnalyticsDao().getAllSnapshots(userId)

        if (user != null) {
            root.put("userProfile", JSONObject().apply {
                put("displayName", user.displayName)
                put("email", user.email)
                put("dailyLectureTarget", user.dailyLectureTarget)
                put("studyDaysMask", user.studyDaysMask)
                put("themeMode", user.themeMode)
                put("streakDays", user.streakDays)
                put("lastStudyDate", user.lastStudyDate)
                put("examDate", user.examDate)
                put("examTitle", user.examTitle)
            })
        }

        if (notifPrefs != null) {
            root.put("notificationPrefs", JSONObject().apply {
                put("dailyPlanEnabled", notifPrefs.dailyPlanEnabled)
                put("pendingLectureEnabled", notifPrefs.pendingLectureEnabled)
                put("pendingLectureHour", notifPrefs.pendingLectureHour)
                put("pendingLectureMinute", notifPrefs.pendingLectureMinute)
                put("revisionDueEnabled", notifPrefs.revisionDueEnabled)
                put("revisionDueHour", notifPrefs.revisionDueHour)
                put("deadlineEnabled", notifPrefs.deadlineEnabled)
                put("dailySummaryEnabled", notifPrefs.dailySummaryEnabled)
                put("dailySummaryHour", notifPrefs.dailySummaryHour)
                put("missedTargetEnabled", notifPrefs.missedTargetEnabled)
                put("missedTargetFirstHour", notifPrefs.missedTargetFirstHour)
                put("missedTargetSecondHour", notifPrefs.missedTargetSecondHour)
            })
        }

        root.put("semesters", JSONArray().apply {
            semesters.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("startDate", s.startDate)
                    put("targetEndDate", s.targetEndDate)
                    put("examDate", s.examDate)
                    put("archived", s.archived)
                    put("active", s.active)
                    put("createdAt", s.createdAt)
                    put("updatedAt", s.updatedAt)
                })
            }
        })

        root.put("subjects", JSONArray().apply {
            subjects.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("semesterId", s.semesterId)
                    put("name", s.name)
                    put("code", s.code)
                    put("priority", s.priority)
                    put("colorHex", s.colorHex)
                    put("sortOrder", s.sortOrder)
                    put("examDate", s.examDate)
                    put("createdAt", s.createdAt)
                    put("updatedAt", s.updatedAt)
                })
            }
        })

        root.put("units", JSONArray().apply {
            units.forEach { u ->
                put(JSONObject().apply {
                    put("id", u.id)
                    put("semesterId", u.semesterId)
                    put("subjectId", u.subjectId)
                    put("title", u.title)
                    put("sortOrder", u.sortOrder)
                    put("createdAt", u.createdAt)
                    put("updatedAt", u.updatedAt)
                })
            }
        })

        root.put("chapters", JSONArray().apply {
            chapters.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("semesterId", c.semesterId)
                    put("subjectId", c.subjectId)
                    put("unitId", c.unitId)
                    put("title", c.title)
                    put("sortOrder", c.sortOrder)
                    put("createdAt", c.createdAt)
                    put("updatedAt", c.updatedAt)
                })
            }
        })

        root.put("lectures", JSONArray().apply {
            lectures.forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id)
                    put("semesterId", l.semesterId)
                    put("subjectId", l.subjectId)
                    put("unitId", l.unitId)
                    put("chapterId", l.chapterId)
                    put("title", l.title)
                    put("description", l.description)
                    put("durationLabel", l.durationLabel)
                    put("completed", l.completed)
                    if (l.completedAt != null) put("completedAt", l.completedAt)
                    put("sortOrder", l.sortOrder)
                    put("createdAt", l.createdAt)
                    put("updatedAt", l.updatedAt)
                })
            }
        })

        root.put("dailyPlans", JSONArray().apply {
            dailyPlans.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("semesterId", p.semesterId)
                    put("planDate", p.planDate)
                    put("targetCount", p.targetCount)
                    put("completedCount", p.completedCount)
                    put("recalculated", p.recalculated)
                    put("timezoneId", p.timezoneId)
                    put("createdAt", p.createdAt)
                    put("updatedAt", p.updatedAt)
                })
            }
        })

        root.put("plannedLectures", JSONArray().apply {
            plannedLectures.forEach { pl ->
                put(JSONObject().apply {
                    put("id", pl.id)
                    put("dailyPlanId", pl.dailyPlanId)
                    put("lectureId", pl.lectureId)
                    put("subjectId", pl.subjectId)
                    put("planDate", pl.planDate)
                    put("completed", pl.completed)
                    put("carriedOver", pl.carriedOver)
                    put("sortOrder", pl.sortOrder)
                    put("createdAt", pl.createdAt)
                    put("updatedAt", pl.updatedAt)
                })
            }
        })

        root.put("tasks", JSONArray().apply {
            tasks.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("semesterId", t.semesterId)
                    put("subjectId", t.subjectId)
                    put("title", t.title)
                    put("details", t.details)
                    put("dueDate", t.dueDate)
                    put("taskType", t.taskType)
                    put("priority", t.priority)
                    put("completed", t.completed)
                    put("createdAt", t.createdAt)
                    put("updatedAt", t.updatedAt)
                })
            }
        })

        root.put("revisions", JSONArray().apply {
            revisions.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("semesterId", r.semesterId)
                    put("subjectId", r.subjectId)
                    put("lectureId", r.lectureId)
                    put("lectureTitle", r.lectureTitle)
                    put("scheduledDate", r.scheduledDate)
                    put("notes", r.notes)
                    put("completed", r.completed)
                    if (r.completedAt != null) put("completedAt", r.completedAt)
                    put("createdAt", r.createdAt)
                    put("updatedAt", r.updatedAt)
                })
            }
        })

        root.put("notes", JSONArray().apply {
            notes.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("semesterId", n.semesterId)
                    put("subjectId", n.subjectId)
                    put("chapterId", n.chapterId)
                    put("lectureId", n.lectureId)
                    put("title", n.title)
                    put("content", n.content)
                    put("createdAt", n.createdAt)
                    put("updatedAt", n.updatedAt)
                })
            }
        })

        root.put("bookmarks", JSONArray().apply {
            bookmarks.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("semesterId", b.semesterId)
                    put("subjectId", b.subjectId)
                    put("lectureId", b.lectureId)
                    put("lectureTitle", b.lectureTitle)
                    put("label", b.label)
                    put("createdAt", b.createdAt)
                    put("updatedAt", b.updatedAt)
                })
            }
        })

        root.put("analyticsSnapshots", JSONArray().apply {
            snapshots.forEach { sn ->
                put(JSONObject().apply {
                    put("id", sn.id)
                    put("semesterId", sn.semesterId)
                    put("snapshotDate", sn.snapshotDate)
                    put("completedLectures", sn.completedLectures)
                    put("totalLectures", sn.totalLectures)
                    put("completedRevisions", sn.completedRevisions)
                    put("progressPercent", sn.progressPercent)
                    put("createdAt", sn.createdAt)
                    put("updatedAt", sn.updatedAt)
                })
            }
        })

        val totalRecords = semesters.size + subjects.size + units.size + chapters.size +
            lectures.size + tasks.size + revisions.size + notes.size + bookmarks.size

        val now = System.currentTimeMillis()
        db.settingsAnalyticsDao().upsertBackup(
            BackupMetadataEntity(
                userId = userId,
                label = "Local JSON Export",
                recordCount = totalRecords,
                deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
                backupAt = now,
                createdAt = now,
                updatedAt = now,
                synced = true
            )
        )

        return root.toString(2) to totalRecords
    }

    suspend fun importAllFromJson(userId: String, jsonText: String): Result<Int> = runCatching {
        val root = JSONObject(jsonText)
        val now = System.currentTimeMillis()
        var importedCount = 0

        root.optJSONObject("userProfile")?.let { u ->
            val existing = db.userProfileDao().getUser(userId)
            db.userProfileDao().upsert(
                UserProfileEntity(
                    id = userId,
                    userId = userId,
                    displayName = u.optString("displayName", existing?.displayName ?: "Scholar").ifBlank { "Scholar" },
                    email = u.optString("email", existing?.email ?: ""),
                    photoUrl = "",
                    dailyLectureTarget = u.optInt("dailyLectureTarget", 4).coerceIn(1, 50),
                    studyDaysMask = u.optInt("studyDaysMask", StudyDaysMask.DEFAULT_MON_TO_SAT)
                        .let { if (it == 0) StudyDaysMask.DEFAULT_MON_TO_SAT else it },
                    themeMode = u.optString("themeMode", "OBSIDIAN_PRISM"),
                    streakDays = u.optInt("streakDays", 0).coerceAtLeast(0),
                    lastStudyDate = u.optString("lastStudyDate", ""),
                    examDate = u.optString("examDate", ""),
                    examTitle = u.optString("examTitle", ""),
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now,
                    synced = true
                )
            )
        }

        root.optJSONObject("notificationPrefs")?.let { p ->
            db.settingsAnalyticsDao().upsertNotificationPrefs(
                NotificationPreferenceEntity(
                    id = "default",
                    userId = userId,
                    dailyPlanEnabled = p.optBoolean("dailyPlanEnabled", true),
                    pendingLectureEnabled = p.optBoolean("pendingLectureEnabled", true),
                    pendingLectureHour = p.optInt("pendingLectureHour", 9),
                    pendingLectureMinute = p.optInt("pendingLectureMinute", 0),
                    revisionDueEnabled = p.optBoolean("revisionDueEnabled", true),
                    revisionDueHour = p.optInt("revisionDueHour", 10),
                    deadlineEnabled = p.optBoolean("deadlineEnabled", true),
                    dailySummaryEnabled = p.optBoolean("dailySummaryEnabled", true),
                    dailySummaryHour = p.optInt("dailySummaryHour", 21),
                    missedTargetEnabled = p.optBoolean("missedTargetEnabled", true),
                    missedTargetFirstHour = p.optInt("missedTargetFirstHour", 14),
                    missedTargetSecondHour = p.optInt("missedTargetSecondHour", 19),
                    createdAt = now,
                    updatedAt = now,
                    synced = true
                )
            )
        }

        val semesters = parseArray(root.optJSONArray("semesters")) { o ->
            SemesterEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                name = o.optString("name", "Imported Semester"),
                startDate = o.optString("startDate", ""),
                targetEndDate = o.optString("targetEndDate", ""),
                examDate = o.optString("examDate", ""),
                archived = o.optBoolean("archived", false),
                active = o.optBoolean("active", false),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }
        if (semesters.isNotEmpty()) {
            db.semesterDao().upsertAll(semesters)
            importedCount += semesters.size
        }

        val subjects = parseArray(root.optJSONArray("subjects")) { o ->
            SubjectEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                name = o.optString("name", "Subject"),
                code = o.optString("code", ""),
                priority = o.optString("priority", SubjectPriority.MEDIUM.name),
                colorHex = o.optString("colorHex", "#8B5CF6"),
                sortOrder = o.optInt("sortOrder", 0),
                examDate = o.optString("examDate", ""),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.semesterId.isNotBlank() }
        if (subjects.isNotEmpty()) {
            db.syllabusDao().upsertSubjects(subjects)
            importedCount += subjects.size
        }

        val units = parseArray(root.optJSONArray("units")) { o ->
            UnitEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                subjectId = o.optString("subjectId", ""),
                title = o.optString("title", "Unit"),
                sortOrder = o.optInt("sortOrder", 0),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.subjectId.isNotBlank() }
        if (units.isNotEmpty()) {
            db.syllabusDao().upsertUnits(units)
            importedCount += units.size
        }

        val chapters = parseArray(root.optJSONArray("chapters")) { o ->
            ChapterEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                subjectId = o.optString("subjectId", ""),
                unitId = o.optString("unitId", ""),
                title = o.optString("title", "Chapter"),
                sortOrder = o.optInt("sortOrder", 0),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.unitId.isNotBlank() }
        if (chapters.isNotEmpty()) {
            db.syllabusDao().upsertChapters(chapters)
            importedCount += chapters.size
        }

        val lectures = parseArray(root.optJSONArray("lectures")) { o ->
            LectureEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                subjectId = o.optString("subjectId", ""),
                unitId = o.optString("unitId", ""),
                chapterId = o.optString("chapterId", ""),
                title = o.optString("title", "Lecture"),
                description = o.optString("description", ""),
                durationLabel = o.optString("durationLabel", ""),
                completed = o.optBoolean("completed", false),
                completedAt = if (o.has("completedAt")) o.optLong("completedAt") else null,
                sortOrder = o.optInt("sortOrder", 0),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.chapterId.isNotBlank() }
        if (lectures.isNotEmpty()) {
            db.syllabusDao().upsertLectures(lectures)
            importedCount += lectures.size
        }

        val dailyPlans = parseArray(root.optJSONArray("dailyPlans")) { o ->
            DailyPlanEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                planDate = o.optString("planDate", ""),
                targetCount = o.optInt("targetCount", 4),
                completedCount = o.optInt("completedCount", 0),
                recalculated = o.optBoolean("recalculated", false),
                timezoneId = o.optString("timezoneId", "UTC"),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.semesterId.isNotBlank() && it.planDate.isNotBlank() }
        if (dailyPlans.isNotEmpty()) {
            db.plannerDao().upsertDailyPlans(dailyPlans)
        }

        val validPlanIds = dailyPlans.map { it.id }.toSet()
        val plannedLectures = parseArray(root.optJSONArray("plannedLectures")) { o ->
            PlannedLectureEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                dailyPlanId = o.optString("dailyPlanId", ""),
                lectureId = o.optString("lectureId", ""),
                subjectId = o.optString("subjectId", ""),
                planDate = o.optString("planDate", ""),
                completed = o.optBoolean("completed", false),
                carriedOver = o.optBoolean("carriedOver", false),
                sortOrder = o.optInt("sortOrder", 0),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.dailyPlanId in validPlanIds }
        if (plannedLectures.isNotEmpty()) {
            db.plannerDao().upsertPlannedLectures(plannedLectures)
        }

        val tasks = parseArray(root.optJSONArray("tasks")) { o ->
            TaskEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                subjectId = o.optString("subjectId", ""),
                title = o.optString("title", "Task"),
                details = o.optString("details", ""),
                dueDate = o.optString("dueDate", ""),
                taskType = o.optString("taskType", TaskType.TASK.name),
                priority = o.optString("priority", SubjectPriority.MEDIUM.name),
                completed = o.optBoolean("completed", false),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.semesterId.isNotBlank() }
        if (tasks.isNotEmpty()) {
            db.taskDao().upsertAll(tasks)
            importedCount += tasks.size
        }

        val revisions = parseArray(root.optJSONArray("revisions")) { o ->
            RevisionEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                subjectId = o.optString("subjectId", ""),
                lectureId = o.optString("lectureId", ""),
                lectureTitle = o.optString("lectureTitle", "Revision"),
                scheduledDate = o.optString("scheduledDate", ""),
                notes = o.optString("notes", ""),
                completed = o.optBoolean("completed", false),
                completedAt = if (o.has("completedAt")) o.optLong("completedAt") else null,
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.semesterId.isNotBlank() }
        if (revisions.isNotEmpty()) {
            db.revisionDao().upsertAll(revisions)
            importedCount += revisions.size
        }

        val notes = parseArray(root.optJSONArray("notes")) { o ->
            NoteEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                subjectId = o.optString("subjectId", ""),
                chapterId = o.optString("chapterId", ""),
                lectureId = o.optString("lectureId", ""),
                title = o.optString("title", "Note"),
                content = o.optString("content", ""),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.semesterId.isNotBlank() }
        if (notes.isNotEmpty()) {
            db.notesBookmarksDao().upsertNotes(notes)
            importedCount += notes.size
        }

        val bookmarks = parseArray(root.optJSONArray("bookmarks")) { o ->
            BookmarkEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                subjectId = o.optString("subjectId", ""),
                lectureId = o.optString("lectureId", ""),
                lectureTitle = o.optString("lectureTitle", "Lecture"),
                label = o.optString("label", ""),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.semesterId.isNotBlank() }
        if (bookmarks.isNotEmpty()) {
            db.notesBookmarksDao().upsertBookmarks(bookmarks)
            importedCount += bookmarks.size
        }

        val snapshots = parseArray(root.optJSONArray("analyticsSnapshots")) { o ->
            AnalyticsSnapshotEntity(
                id = o.optString("id", newEntityId()).ifBlank { newEntityId() },
                userId = userId,
                semesterId = o.optString("semesterId", ""),
                snapshotDate = o.optString("snapshotDate", ""),
                completedLectures = o.optInt("completedLectures", 0),
                totalLectures = o.optInt("totalLectures", 0),
                completedRevisions = o.optInt("completedRevisions", 0),
                progressPercent = o.optInt("progressPercent", 0),
                createdAt = o.optLong("createdAt", now),
                updatedAt = o.optLong("updatedAt", now),
                synced = true
            )
        }.filter { it.semesterId.isNotBlank() && it.snapshotDate.isNotBlank() }
        if (snapshots.isNotEmpty()) {
            db.settingsAnalyticsDao().upsertSnapshots(snapshots)
        }

        db.settingsAnalyticsDao().upsertBackup(
            BackupMetadataEntity(
                userId = userId,
                label = "Local JSON Restore",
                recordCount = importedCount,
                deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
                backupAt = now,
                createdAt = now,
                updatedAt = now,
                synced = true
            )
        )

        importedCount
    }

    private inline fun <T> parseArray(array: JSONArray?, mapper: (JSONObject) -> T): List<T> {
        if (array == null) return emptyList()
        val result = ArrayList<T>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            result.add(mapper(obj))
        }
        return result
    }
}
