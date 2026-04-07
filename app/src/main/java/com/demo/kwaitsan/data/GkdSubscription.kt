package com.demo.kwaitsan.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GkdSubscription(
    val id: Long = 0,
    val name: String = "",
    val version: Int = 0,
    val author: String? = null,
    val updateUrl: String? = null,
    val supportUri: String? = null,
    val checkUpdateUrl: String? = null,
    @SerialName("globalGroups") val globalGroups: List<GkdGlobalGroup> = emptyList(),
    @SerialName("apps") val apps: List<GkdAppGroup> = emptyList(),
    @SerialName("categories") val categories: List<GkdCategory> = emptyList()
)

@Serializable
data class GkdCategory(
    val key: Int,
    val name: String,
    val enable: Boolean = true
)

@Serializable
data class GkdGlobalGroup(
    val key: Int = 0,
    val name: String = "",
    val desc: String? = null,
    val enable: Boolean? = null,
    val order: Int? = null,
    @SerialName("matchAnyApp") val matchAnyApp: Boolean? = null,
    @SerialName("matchSystemApp") val matchSystemApp: Boolean? = null,
    @SerialName("matchLauncher") val matchLauncher: Boolean? = null,
    @SerialName("appIds") val appIds: String? = null,
    val rules: List<GkdRule> = emptyList(),
    val apps: List<GkdGroupApp> = emptyList()
)

@Serializable
data class GkdAppGroup(
    val id: String = "",
    val name: String? = null,
    val enable: Boolean? = null,
    val groups: List<GkdGroup> = emptyList()
)

@Serializable
data class GkdGroup(
    val key: Int = 0,
    val name: String = "",
    val desc: String? = null,
    val enable: Boolean? = null,
    val order: Int? = null,
    @SerialName("activityIds") val activityIds: List<String> = emptyList(),
    @SerialName("excludeActivityIds") val excludeActivityIds: List<String> = emptyList(),
    @SerialName("actionMaximum") val actionMaximum: Int? = null,
    @SerialName("actionCd") val actionCd: Long? = null,
    @SerialName("actionDelay") val actionDelay: Long? = null,
    @SerialName("matchDelay") val matchDelay: Long? = null,
    @SerialName("matchTime") val matchTime: Long? = null,
    @SerialName("resetMatch") val resetMatch: String? = null,
    @SerialName("forcedTime") val forcedTime: Long? = null,
    @SerialName("fastQuery") val fastQuery: Boolean? = null,
    val rules: List<GkdRule> = emptyList()
)

@Serializable
data class GkdGroupApp(
    val id: String = "",
    val enable: Boolean? = null,
    @SerialName("activityIds") val activityIds: List<String>? = null,
    @SerialName("excludeActivityIds") val excludeActivityIds: List<String>? = null
)

@Serializable
data class GkdRule(
    val key: Int? = null,
    val name: String? = null,
    val desc: String? = null,
    val enable: Boolean? = null,
    val order: Int? = null,
    @SerialName("actionCd") val actionCd: Long? = null,
    @SerialName("actionDelay") val actionDelay: Long? = null,
    @SerialName("matchDelay") val matchDelay: Long? = null,
    @SerialName("matchTime") val matchTime: Long? = null,
    @SerialName("actionMaximum") val actionMaximum: Int? = null,
    @SerialName("resetMatch") val resetMatch: String? = null,
    @SerialName("forcedTime") val forcedTime: Long? = null,
    @SerialName("fastQuery") val fastQuery: Boolean? = null,
    @SerialName("matchRoot") val matchRoot: Boolean? = null,
    val action: String? = null,
    val position: GkdPosition? = null,
    @SerialName("preKeys") val preKeys: List<Int>? = null,
    val matches: List<String>? = null,
    @SerialName("excludeMatches") val excludeMatches: List<String>? = null,
    @SerialName("anyMatches") val anyMatches: List<String>? = null
)

@Serializable
data class GkdPosition(
    val left: String? = null,
    val top: String? = null,
    val right: String? = null,
    val bottom: String? = null,
    val x: String? = null,
    val y: String? = null
)
