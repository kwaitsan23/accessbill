package com.demo.kwaitsan.data

import com.demo.kwaitsan.selector.parseSelector
import kotlinx.serialization.json.Json

object GkdParser {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    fun parseJson(jsonString: String): GkdSubscription {
        return json.decodeFromString<GkdSubscription>(jsonString)
    }

    fun parseJsonArray(jsonString: String): List<GkdSubscription> {
        return try {
            json.decodeFromString<List<GkdSubscription>>(jsonString)
        } catch (_: Exception) {
            val single = parseJson(jsonString)
            listOf(single)
        }
    }
}

fun GkdSubscription.toResolvedRules(): List<ResolvedRule> {
    val rules = mutableListOf<ResolvedRule>()

    globalGroups.forEach { globalGroup ->
        globalGroup.rules.forEach { gkdRule ->
            val rawRule = gkdRule.toRawRule(globalGroup)
            rules.add(
                ResolvedRule(
                    raw = rawRule,
                    groupKey = globalGroup.key,
                    activityIds = emptyList(),
                    excludeActivityIds = emptyList(),
                    appId = null
                )
            )
        }
        globalGroup.apps.forEach { groupApp ->
            globalGroup.rules.forEach { gkdRule ->
                val rawRule = gkdRule.toRawRule(globalGroup)
                rules.add(
                    ResolvedRule(
                        raw = rawRule,
                        groupKey = globalGroup.key,
                        activityIds = groupApp.activityIds ?: emptyList(),
                        excludeActivityIds = groupApp.excludeActivityIds ?: emptyList(),
                        appId = groupApp.id
                    )
                )
            }
        }
    }

    apps.forEach { appGroup ->
        appGroup.groups.forEach { group ->
            group.rules.forEach { gkdRule ->
                val rawRule = gkdRule.toRawRule(group)
                rules.add(
                    ResolvedRule(
                        raw = rawRule,
                        groupKey = group.key,
                        activityIds = group.activityIds,
                        excludeActivityIds = group.excludeActivityIds,
                        appId = appGroup.id
                    )
                )
            }
        }
    }

    return rules
}

private fun GkdRule.toRawRule(group: Any): RawRule {
    val groupActionCd = when (group) {
        is GkdGroup -> group.actionCd
        is GkdGlobalGroup -> null
        else -> null
    }
    val groupActionDelay = when (group) {
        is GkdGroup -> group.actionDelay
        is GkdGlobalGroup -> null
        else -> null
    }
    val groupMatchDelay = when (group) {
        is GkdGroup -> group.matchDelay
        is GkdGlobalGroup -> null
        else -> null
    }
    val groupMatchTime = when (group) {
        is GkdGroup -> group.matchTime
        is GkdGlobalGroup -> null
        else -> null
    }
    val groupActionMax = when (group) {
        is GkdGroup -> group.actionMaximum
        is GkdGlobalGroup -> null
        else -> null
    }
    val groupResetMatch = when (group) {
        is GkdGroup -> group.resetMatch
        is GkdGlobalGroup -> null
        else -> null
    }
    val groupForcedTime = when (group) {
        is GkdGroup -> group.forcedTime
        is GkdGlobalGroup -> null
        else -> null
    }
    val groupFastQuery = when (group) {
        is GkdGroup -> group.fastQuery
        is GkdGlobalGroup -> null
        else -> null
    }

    return RawRule(
        matches = matches ?: emptyList(),
        excludeMatches = excludeMatches ?: emptyList(),
        anyMatches = anyMatches ?: emptyList(),
        action = action ?: "click",
        position = position?.let { Position(it.left, it.top, it.right, it.bottom, it.x, it.y) },
        preKeys = preKeys ?: emptyList(),
        key = key,
        actionCd = actionCd ?: groupActionCd ?: 1000,
        actionDelay = actionDelay ?: groupActionDelay ?: 0,
        matchDelay = matchDelay ?: groupMatchDelay ?: 0,
        matchTime = matchTime ?: groupMatchTime,
        actionMaximum = actionMaximum ?: groupActionMax,
        resetMatch = resetMatch ?: groupResetMatch ?: "activity",
        fastQuery = fastQuery ?: groupFastQuery ?: false,
        matchRoot = matchRoot ?: false,
        forcedTime = forcedTime ?: groupForcedTime ?: 0
    )
}
