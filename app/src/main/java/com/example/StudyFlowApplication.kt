package com.example

import android.app.Application
import com.example.worker.NotificationHelper
import com.example.worker.StudyFlowWorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class StudyFlowApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            NotificationHelper.ensureChannels(this@StudyFlowApplication)
            StudyFlowWorkScheduler.scheduleAll(this@StudyFlowApplication)
        }
    }
}
