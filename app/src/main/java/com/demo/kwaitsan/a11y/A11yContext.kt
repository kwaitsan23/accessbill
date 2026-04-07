package com.demo.kwaitsan.a11y

import android.util.LruCache
import android.view.accessibility.AccessibilityNodeInfo
import com.demo.kwaitsan.data.ResolvedRule
import com.demo.kwaitsan.selector.A11yTransform
import com.demo.kwaitsan.selector.FastQuery
import com.demo.kwaitsan.selector.MatchOption
import com.demo.kwaitsan.selector.SelectorExpression

class A11yContext {
    private val MAX_CACHE_SIZE = 500
    private var childCache = LruCache<Pair<AccessibilityNodeInfo, Int>, AccessibilityNodeInfo>(MAX_CACHE_SIZE)
    private var indexCache = LruCache<AccessibilityNodeInfo, Int>(MAX_CACHE_SIZE)
    private var parentCache = LruCache<AccessibilityNodeInfo, AccessibilityNodeInfo>(MAX_CACHE_SIZE)

    private var cacheRoot: AccessibilityNodeInfo? = null
    private var cacheRootTime = 0L

    fun setRoot(node: AccessibilityNodeInfo?) {
        cacheRoot = node
        cacheRootTime = System.currentTimeMillis()
    }

    fun getCacheRoot(): AccessibilityNodeInfo? {
        return cacheRoot?.takeIf { !isExpired(it, 3000) }
    }

    fun queryRule(rule: ResolvedRule, node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val queryNode = if (rule.matchRoot) getCacheRoot() ?: node else node
        var resultNode: AccessibilityNodeInfo? = null

        if (rule.anyMatches.isNotEmpty()) {
            for (selector in rule.anyMatches) {
                resultNode = querySelfOrSelector(queryNode, selector, rule.matchOption)
                if (resultNode != null) break
            }
            if (resultNode == null) return null
        }

        for (selector in rule.matches) {
            resultNode = querySelfOrSelector(queryNode, selector, rule.matchOption)
                ?: return null
        }

        for (selector in rule.excludeMatches) {
            querySelfOrSelector(queryNode, selector, rule.matchOption)?.let { return null }
        }

        return resultNode
    }

    private fun querySelfOrSelector(
        node: AccessibilityNodeInfo,
        selector: SelectorExpression,
        option: MatchOption
    ): AccessibilityNodeInfo? {
        return when (selector) {
            is SelectorExpression.Attribute -> {
                if (matchNode(node, selector)) return node
                val descendants = A11yTransform.getDescendants(node)
                for (desc in descendants) {
                    if (matchNode(desc, selector)) return desc
                }
                null
            }
            is SelectorExpression.Combinator -> {
                queryCombinator(node, selector, option)
            }
        }
    }

    private fun queryCombinator(
        node: AccessibilityNodeInfo,
        combinator: SelectorExpression.Combinator,
        option: MatchOption
    ): AccessibilityNodeInfo? {
        val rightNode = querySelfOrSelector(node, combinator.right, option) ?: return null

        return when (combinator.type) {
            SelectorExpression.CombinatorType.DESCENDANT -> {
                if (matchNode(node, combinator.left as? SelectorExpression.Attribute)) return rightNode
                val descendants = A11yTransform.getDescendants(node)
                for (desc in descendants) {
                    if (matchNode(desc, combinator.left as? SelectorExpression.Attribute)) return rightNode
                }
                null
            }
            SelectorExpression.CombinatorType.CHILD -> {
                if (matchNode(node, combinator.left as? SelectorExpression.Attribute)) return rightNode
                val children = A11yTransform.getChildren(node)
                for (child in children) {
                    if (matchNode(child, combinator.left as? SelectorExpression.Attribute)) return rightNode
                }
                null
            }
            SelectorExpression.CombinatorType.PARENT -> {
                val ancestors = A11yTransform.traverseAncestors(node)
                for (ancestor in ancestors) {
                    if (matchNode(ancestor, combinator.left as? SelectorExpression.Attribute)) return rightNode
                }
                null
            }
            SelectorExpression.CombinatorType.BROTHER -> {
                val afterBrothers = A11yTransform.traverseAfterBrothers(node)
                for (brother in afterBrothers) {
                    if (matchNode(brother, combinator.left as? SelectorExpression.Attribute)) return rightNode
                }
                null
            }
            SelectorExpression.CombinatorType.BEFORE_BROTHER -> {
                val beforeBrothers = A11yTransform.traverseBeforeBrothers(node)
                for (brother in beforeBrothers) {
                    if (matchNode(brother, combinator.left as? SelectorExpression.Attribute)) return rightNode
                }
                null
            }
        }
    }

    private fun matchNode(node: AccessibilityNodeInfo, attr: SelectorExpression.Attribute?): Boolean {
        if (attr == null) return true
        if (isExpired(node, 1000)) return false
        return A11yTransform.matchAttribute(node, attr.key, attr.operator, attr.value)
    }

    private fun isExpired(node: AccessibilityNodeInfo, expiryMillis: Long): Boolean {
        return try {
            val text = node.text
            val effectiveExpiry = if (text == null) 2000L else expiryMillis
            System.currentTimeMillis() - cacheRootTime > effectiveExpiry
        } catch (e: Exception) {
            true
        }
    }

    fun clearCache() {
        childCache.evictAll()
        indexCache.evictAll()
        parentCache.evictAll()
        cacheRoot = null
    }
}
