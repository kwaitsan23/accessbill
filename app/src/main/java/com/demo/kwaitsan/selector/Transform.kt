package com.demo.kwaitsan.selector

import android.view.accessibility.AccessibilityNodeInfo

data class MatchOption(
    val fastQuery: Boolean = false
)

object A11yTransform {
    fun getChildren(node: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val result = mutableListOf<AccessibilityNodeInfo>()
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { result.add(it) }
        }
        return result
    }

    fun getParent(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        return node.parent
    }

    fun getDescendants(node: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val result = mutableListOf<AccessibilityNodeInfo>()
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        getChildren(node).forEach { queue.add(it) }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            result.add(current)
            getChildren(current).forEach { queue.add(it) }
        }
        return result
    }

    fun traverseAncestors(node: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val result = mutableListOf<AccessibilityNodeInfo>()
        var current: AccessibilityNodeInfo? = getParent(node)
        while (current != null) {
            result.add(current)
            current = getParent(current)
        }
        return result
    }

    fun traverseBeforeBrothers(node: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val parent = getParent(node) ?: return emptyList()
        val result = mutableListOf<AccessibilityNodeInfo>()
        for (i in 0 until parent.childCount) {
            val child = parent.getChild(i) ?: continue
            if (child == node) break
            result.add(child)
        }
        return result
    }

    fun traverseAfterBrothers(node: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val parent = getParent(node) ?: return emptyList()
        val result = mutableListOf<AccessibilityNodeInfo>()
        var found = false
        for (i in 0 until parent.childCount) {
            val child = parent.getChild(i) ?: continue
            if (found) result.add(child)
            if (child == node) found = true
        }
        return result
    }

    fun matchAttribute(node: AccessibilityNodeInfo, key: String, operator: String, value: String): Boolean {
        return when (key) {
            "text" -> matchText(node.text?.toString() ?: "", operator, value)
            "desc" -> matchText(node.contentDescription?.toString() ?: "", operator, value)
            "id" -> matchText(node.viewIdResourceName ?: "", operator, value)
            "vid" -> {
                val vid = node.viewIdResourceName?.let {
                    val idx = it.indexOf("/id/")
                    if (idx >= 0) it.substring(idx + 4) else it
                } ?: ""
                matchText(vid, operator, value)
            }
            "className" -> matchText(node.className?.toString() ?: "", operator, value)
            "clickable" -> matchText(node.isClickable.toString(), operator, value)
            "focusable" -> matchText(node.isFocusable.toString(), operator, value)
            "checkable" -> matchText(node.isCheckable.toString(), operator, value)
            "checked" -> matchText(node.isChecked.toString(), operator, value)
            "editable" -> matchText(node.isEditable.toString(), operator, value)
            "longClickable" -> matchText(node.isLongClickable.toString(), operator, value)
            "visibleToUser" -> matchText(node.isVisibleToUser.toString(), operator, value)
            "accessibilityFocused" -> matchText(node.isAccessibilityFocused.toString(), operator, value)
            "selected" -> matchText(node.isSelected.toString(), operator, value)
            "enabled" -> matchText(node.isEnabled.toString(), operator, value)
            "password" -> matchText(node.isPassword.toString(), operator, value)
            "scrollable" -> matchText(node.isScrollable.toString(), operator, value)
            "drawingOrder" -> matchText(node.drawingOrder.toString(), operator, value)
            "matchRoot" -> value == "true"
            else -> false
        }
    }

    private fun matchText(text: String, operator: String, value: String): Boolean {
        return when (operator) {
            "=" -> text == value
            "!=" -> text != value
            "^=" -> text.startsWith(value)
            "$=" -> text.endsWith(value)
            "*=" -> text.contains(value)
            else -> text == value
        }
    }
}
