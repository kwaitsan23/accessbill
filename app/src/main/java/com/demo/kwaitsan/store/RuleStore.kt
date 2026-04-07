package com.demo.kwaitsan.store

import android.content.Context
import com.demo.kwaitsan.data.GkdParser
import com.demo.kwaitsan.data.GkdSubscription
import com.demo.kwaitsan.data.RawRule
import com.demo.kwaitsan.data.ResolvedRule
import com.demo.kwaitsan.data.toResolvedRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class RuleGroup(
    val id: String,
    val name: String,
    val author: String?,
    val version: Int,
    val ruleCount: Int,
    val enabled: Boolean,
    val source: String,
    val subscription: GkdSubscription? = null
)

object RuleStore {
    private val _rules = mutableListOf<ResolvedRule>()
    val rules: List<ResolvedRule> get() = _rules

    private val _groups = mutableListOf<RuleGroup>()
    val groups: List<RuleGroup> get() = _groups

    private val _ruleGroupMap = mutableMapOf<ResolvedRule, String>()

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun rulesDir(): File {
        val dir = File(appContext.filesDir, "rules")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun loadDefaultRules() {
        _rules.clear()
        _groups.clear()

        val skipAdRules = listOf(
            RawRule(
                matches = listOf("[text^=\"跳過\"]"),
                action = "click",
                actionCd = 2000,
                actionMaximum = 1,
                fastQuery = true
            ),
            RawRule(
                matches = listOf("[text^=\"跳过\"]"),
                action = "click",
                actionCd = 2000,
                actionMaximum = 1,
                fastQuery = true
            ),
            RawRule(
                matches = listOf("[text^=\"關閉\"]"),
                action = "click",
                actionCd = 2000,
                actionMaximum = 1,
                fastQuery = true
            ),
            RawRule(
                matches = listOf("[text^=\"关闭\"]"),
                action = "click",
                actionCd = 2000,
                actionMaximum = 1,
                fastQuery = true
            ),
            RawRule(
                matches = listOf("[text=\"跳过广告\"]"),
                action = "click",
                actionCd = 2000,
                actionMaximum = 1,
                fastQuery = true
            ),
            RawRule(
                matches = listOf("[vid^=\"skip\"]"),
                action = "click",
                actionCd = 2000,
                actionMaximum = 1,
                fastQuery = true
            ),
            RawRule(
                matches = listOf("[vid^=\"close\"]"),
                action = "click",
                actionCd = 2000,
                actionMaximum = 1,
                fastQuery = true
            ),
            RawRule(
                matches = listOf("[text*=\"跳过\"]"),
                excludeMatches = listOf("[text*=\"設置\"]", "[text*=\"设置\"]"),
                action = "click",
                actionCd = 3000,
                actionMaximum = 1,
                fastQuery = true
            )
        )

        skipAdRules.forEach { raw ->
            val rule = ResolvedRule(
                raw = raw,
                groupKey = 0,
                activityIds = emptyList(),
                excludeActivityIds = emptyList(),
                appId = null
            )
            _rules.add(rule)
            _ruleGroupMap[rule] = "default"
        }

        _groups.add(
            RuleGroup(
                id = "default",
                name = "內置跳過廣告規則",
                author = "AccessBill",
                version = 1,
                ruleCount = skipAdRules.size,
                enabled = true,
                source = "內置"
            )
        )
    }

    suspend fun importFromJson(jsonString: String): Result<RuleGroup> = withContext(Dispatchers.IO) {
        try {
            val subscription = GkdParser.parseJson(jsonString)
            val newRules = subscription.toResolvedRules()

            val groupId = "imported_${subscription.id}_${System.currentTimeMillis()}"
            val group = RuleGroup(
                id = groupId,
                name = subscription.name,
                author = subscription.author,
                version = subscription.version,
                ruleCount = newRules.size,
                enabled = true,
                source = "導入",
                subscription = subscription
            )

            _rules.addAll(newRules)
            newRules.forEach { rule ->
                _ruleGroupMap[rule] = groupId
            }
            _groups.add(group)

            saveRuleFile(groupId, jsonString)
            Result.success(group)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importFromFile(filePath: String): Result<RuleGroup> = withContext(Dispatchers.IO) {
        try {
            val content = File(filePath).readText()
            importFromJson(content)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeGroup(groupId: String) = withContext(Dispatchers.IO) {
        _groups.removeAll { it.id == groupId }
        val rulesToRemove = _ruleGroupMap.filterValues { it == groupId }.keys.toList()
        _rules.removeAll(rulesToRemove)
        rulesToRemove.forEach { _ruleGroupMap.remove(it) }
        if (groupId != "default") {
            File(rulesDir(), "$groupId.json").delete()
        }
    }

    fun toggleGroup(groupId: String) {
        val idx = _groups.indexOfFirst { it.id == groupId }
        if (idx >= 0) {
            _groups[idx] = _groups[idx].copy(enabled = !_groups[idx].enabled)
            com.demo.kwaitsan.a11y.AccessBillA11yService.notifyRulesChanged()
        }
    }

    fun getActiveRules(): List<ResolvedRule> {
        val enabledGroupIds = _groups.filter { it.enabled }.map { it.id }.toSet()
        return _rules.filter { rule ->
            _ruleGroupMap[rule]?.let { it in enabledGroupIds } == true
        }
    }

    private fun saveRuleFile(groupId: String, content: String) {
        try {
            File(rulesDir(), "$groupId.json").writeText(content)
        } catch (_: Exception) {
        }
    }

    fun resetRules() {
        _rules.forEach { it.resetState(System.currentTimeMillis()) }
    }
}
