package com.demo.kwaitsan.a11y

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.demo.kwaitsan.data.RecordStore
import com.demo.kwaitsan.data.ResolvedRule
import com.demo.kwaitsan.util.Logger

class A11yRuleEngine(
    private val service: AccessibilityService
) {
    private val a11yContext = A11yContext()
    private var lastNode: AccessibilityNodeInfo? = null
    private var currentAppId = ""
    private var currentActivityId = ""
    private var lastTriggerTime = 0L
    private var lastContentEventTime = 0L
    private var appChangeTime = 0L
    private var effective = true

    private val rules = mutableListOf<ResolvedRule>()

    fun loadRules(newRules: List<ResolvedRule>) {
        rules.clear()
        rules.addAll(newRules)
        Logger.info("RuleEngine", "Loaded ${rules.size} rules")
    }

    fun onA11yEvent(event: AccessibilityEvent?) {
        if (!effective || event == null) return
        if (!event.isUseful()) return

        val eventType = event.eventType
        val time = System.currentTimeMillis()

        if (eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            if (time - lastContentEventTime < 100
                && time - appChangeTime > 5000
                && time - lastTriggerTime > 3000
            ) return
            lastContentEventTime = time
        }

        val packageName = event.packageName?.toString() ?: return
        val className = event.className?.toString() ?: ""

        if (packageName != currentAppId || className != currentActivityId) {
            val appChanged = packageName != currentAppId
            currentAppId = packageName
            currentActivityId = className
            if (appChanged) {
                appChangeTime = time
                resetAllRules(time)
                Logger.info("RuleEngine", "App changed to $packageName, activity: $className")
            } else {
                resetRulesForActivityChange(time)
                Logger.info("RuleEngine", "Activity changed to $className in $packageName")
            }
        }

        val rootNode = service.rootInActiveWindow
        if (rootNode != null) {
            lastNode = rootNode
            a11yContext.setRoot(rootNode)
        }

        queryAction(time)
    }

    private fun resetRulesForActivityChange(now: Long) {
        rules.forEach { rule ->
            if (rule.resetMatch == "activity") {
                rule.resetState(now)
            }
        }
    }

    private fun queryAction(now: Long) {
        val node = lastNode ?: return

        for (rule in rules) {
            if (!rule.canTrigger(now)) continue
            if (!rule.matchActivity(currentAppId, currentActivityId)) continue

            val target = a11yContext.queryRule(rule, node) ?: continue

            if (rule.checkDelay() && rule.actionDelayTriggerTime == 0L) {
                rule.actionDelayTriggerTime = now
                Logger.info("RuleEngine", "Rule matched with delay, waiting...")
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    queryAction(System.currentTimeMillis())
                }, rule.actionDelay)
                continue
            }

            val action = ClickAction.fromString(rule.action)
            Logger.info("RuleEngine", "Attempting click on rule: ${rule.matches.firstOrNull()}, action: ${rule.action}")
            val result = action.perform(service, target, 1080, 2400)

            if (result.result) {
                rule.trigger(now)
                lastTriggerTime = now
                val appName = try {
                    val pm = service.packageManager
                    val appInfo = pm.getApplicationInfo(currentAppId, 0)
                    pm.getApplicationLabel(appInfo).toString()
                } catch (_: Exception) {
                    currentAppId
                }
                val ruleDesc = rule.matches.firstOrNull()?.toString() ?: "unknown"
                Logger.info("RuleEngine", "Clicked! App: $appName, Rule: $ruleDesc")
                try {
                    RecordStore.addRecord(appName, ruleDesc)
                } catch (e: Exception) {
                    Logger.error("RuleEngine", "Failed to add record: ${e.message}")
                }
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    queryAction(System.currentTimeMillis())
                }, 300)
            } else {
                Logger.warn("RuleEngine", "Click failed for rule: ${rule.matches.firstOrNull()}")
            }
        }
    }

    private fun resetAllRules(now: Long) {
        a11yContext.clearCache()
        rules.forEach { it.resetState(now) }
    }

    fun setEffective(effective: Boolean) {
        this.effective = effective
    }

    fun onDestroy() {
        try {
            lastNode?.recycle()
        } catch (_: Exception) {
        }
        lastNode = null
        a11yContext.clearCache()
    }

    companion object {
        fun AccessibilityEvent.isUseful(): Boolean {
            return eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                    || eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        }
    }
}
