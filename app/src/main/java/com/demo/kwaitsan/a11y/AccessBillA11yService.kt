package com.demo.kwaitsan.a11y

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.demo.kwaitsan.NotificationHelper
import com.demo.kwaitsan.store.RuleStore
import com.demo.kwaitsan.store.SettingsStore
import com.demo.kwaitsan.data.RecordStore
import com.demo.kwaitsan.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AccessBillA11yService : AccessibilityService() {
    private val ruleEngine by lazy { A11yRuleEngine(this) }
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning = true
        instance = this

        try {
            if (!settingsInitialized) {
                SettingsStore.init(this)
                settingsInitialized = true
                Logger.info("A11yService", "SettingsStore initialized")
            }
        } catch (e: Exception) {
            Logger.error("A11yService", "Failed to init SettingsStore: ${e.message}")
        }

        try {
            if (!recordsInitialized) {
                RecordStore.init(this)
                recordsInitialized = true
                Logger.info("A11yService", "RecordStore initialized")
            }
        } catch (e: Exception) {
            Logger.error("A11yService", "Failed to init RecordStore: ${e.message}")
        }

        ensureRulesLoaded()
        ruleEngine.loadRules(RuleStore.getActiveRules())

        Logger.info("A11yService", "Service connected, keepAlive=${SettingsStore.keepAliveEnabled}, rules=${RuleStore.getActiveRules().size}")
        updateKeepAliveNotification()
    }

    private fun ensureRulesLoaded() {
        if (RuleStore.groups.isEmpty()) {
            RuleStore.loadDefaultRules()
            Logger.info("A11yService", "Loaded default rules: ${RuleStore.groups.size} groups, ${RuleStore.rules.size} rules")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        serviceScope.launch {
            try {
                ruleEngine.onA11yEvent(event)
            } catch (e: Exception) {
                Logger.error("A11yService", "Event error: ${e.message}")
            }
        }
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        serviceScope.cancel()
        ruleEngine.onDestroy()
    }

    fun updateKeepAliveNotification() {
        try {
            if (SettingsStore.keepAliveEnabled) {
                val notification = NotificationHelper.createKeepAliveNotification(this).build()
                androidx.core.app.ServiceCompat.startForeground(this, NotificationHelper.KEEPALIVE_NOTIFICATION_ID, notification, 0)
                Logger.info("A11yService", "Keep-alive notification started")
            } else {
                stopForeground(STOP_FOREGROUND_REMOVE)
                Logger.info("A11yService", "Keep-alive notification stopped")
            }
        } catch (e: Exception) {
            Logger.error("A11yService", "Notification error: ${e.message}")
        }
    }

    fun reloadRules() {
        ruleEngine.loadRules(RuleStore.getActiveRules())
        Logger.info("A11yService", "Rules reloaded: ${RuleStore.getActiveRules().size} active")
    }

    companion object {
        var isRunning = false
        var instance: AccessBillA11yService? = null
            private set

        private var settingsInitialized = false
        private var recordsInitialized = false

        fun notifyRulesChanged() {
            instance?.reloadRules()
        }

        fun notifyKeepAliveChanged() {
            instance?.updateKeepAliveNotification()
        }
    }

    init {
        instance = this
    }
}
