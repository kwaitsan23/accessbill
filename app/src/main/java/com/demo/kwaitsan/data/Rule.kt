package com.demo.kwaitsan.data

import com.demo.kwaitsan.selector.MatchOption
import com.demo.kwaitsan.selector.SelectorExpression
import com.demo.kwaitsan.selector.parseSelector

data class RawSubscription(
    val id: String,
    val name: String,
    val version: Int,
    val author: String? = null,
    val globalGroups: List<RawGlobalGroup> = emptyList(),
    val apps: List<RawAppGroup> = emptyList()
)

data class RawGlobalGroup(
    val key: Int,
    val name: String,
    val enable: Boolean = true,
    val matchAnyApp: Boolean = true,
    val matchSystemApp: Boolean = false,
    val matchLauncher: Boolean = false,
    val rules: List<RawRule> = emptyList(),
    val apps: List<GroupAppConfig> = emptyList()
)

data class RawAppGroup(
    val id: String,
    val name: String? = null,
    val groups: List<Group> = emptyList()
)

data class Group(
    val key: Int,
    val name: String,
    val enable: Boolean = true,
    val activityIds: List<String> = emptyList(),
    val excludeActivityIds: List<String> = emptyList(),
    val rules: List<RawRule> = emptyList()
)

data class GroupAppConfig(
    val id: String,
    val enable: Boolean? = null,
    val activityIds: List<String> = emptyList(),
    val excludeActivityIds: List<String> = emptyList()
)

data class RawRule(
    val matches: List<String> = emptyList(),
    val excludeMatches: List<String> = emptyList(),
    val anyMatches: List<String> = emptyList(),
    val action: String = "click",
    val position: Position? = null,
    val preKeys: List<Int> = emptyList(),
    val key: Int? = null,
    val actionCd: Long = 1000,
    val actionDelay: Long = 0,
    val matchDelay: Long = 0,
    val matchTime: Long? = null,
    val actionMaximum: Int? = null,
    val resetMatch: String = "activity",
    val fastQuery: Boolean = false,
    val matchRoot: Boolean = false,
    val forcedTime: Long = 0
)

data class Position(
    val left: String? = null,
    val top: String? = null,
    val right: String? = null,
    val bottom: String? = null,
    val x: String? = null,
    val y: String? = null
)

data class ResolvedRule(
    val raw: RawRule,
    val groupKey: Int,
    val activityIds: List<String>,
    val excludeActivityIds: List<String>,
    val appId: String? = null
) {
    val matches: List<SelectorExpression> = raw.matches.map { parseSelector(it) }
    val excludeMatches: List<SelectorExpression> = raw.excludeMatches.map { parseSelector(it) }
    val anyMatches: List<SelectorExpression> = raw.anyMatches.map { parseSelector(it) }

    val matchDelay = raw.matchDelay
    val actionDelay = raw.actionDelay
    val actionCd = raw.actionCd
    val matchTime = raw.matchTime
    val actionMaximum = raw.actionMaximum
    val forcedTime = raw.forcedTime
    val resetMatch = raw.resetMatch
    val matchRoot = raw.matchRoot
    val fastQuery = raw.fastQuery
    val preKeys = raw.preKeys
    val key = raw.key
    val action = raw.action

    var matchChangedTime = 0L
    var matchDelayJob: Any? = null
    var actionDelayJob: Any? = null
    var actionTriggerTime = 0L
    var actionDelayTriggerTime = 0L
    var actionCount = 0
    var lastTriggerTime = 0L

    fun matchActivity(appId: String, activityId: String): Boolean {
        if (appId.isEmpty()) return false
        if (appId != this.appId && this.appId != null) return false

        if (activityIds.isNotEmpty() && !activityIds.any { activityId.endsWith(it) }) return false
        if (excludeActivityIds.isNotEmpty() && excludeActivityIds.any { activityId.endsWith(it) }) return false

        return true
    }

    fun checkDelay(): Boolean = actionDelay > 0
    fun checkForced(): Boolean = forcedTime > 0

    fun canTrigger(now: Long): Boolean {
        if (actionMaximum != null && actionCount >= actionMaximum) return false
        if (preKeys.isNotEmpty() && actionDelayTriggerTime == 0L) return false
        if (actionTriggerTime > 0 && now - actionTriggerTime < actionCd) return false
        return true
    }

    fun trigger(now: Long) {
        actionTriggerTime = now
        actionDelayTriggerTime = now
        actionCount++
        lastTriggerTime = now
    }

    fun resetState(now: Long) {
        actionCount = 0
        actionDelayTriggerTime = 0L
        actionTriggerTime = 0
        matchChangedTime = now
    }

    val matchOption: MatchOption
        get() = MatchOption(fastQuery = fastQuery)
}
