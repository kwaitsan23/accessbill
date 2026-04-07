package com.demo.kwaitsan.a11y

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import com.demo.kwaitsan.util.Logger
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

sealed class ClickAction {
    abstract fun perform(
        service: AccessibilityService,
        node: AccessibilityNodeInfo,
        screenWidth: Int,
        screenHeight: Int
    ): ActionResult

    data object Click : ClickAction() {
        override fun perform(
            service: AccessibilityService,
            node: AccessibilityNodeInfo,
            screenWidth: Int,
            screenHeight: Int
        ): ActionResult {
            if (node.isClickable) {
                val result = ClickNode.perform(service, node, screenWidth, screenHeight)
                if (result.result) return result
            }
            return ClickCenter.perform(service, node, screenWidth, screenHeight)
        }
    }

    data object ClickNode : ClickAction() {
        override fun perform(
            service: AccessibilityService,
            node: AccessibilityNodeInfo,
            screenWidth: Int,
            screenHeight: Int
        ): ActionResult {
            return try {
                val success = node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                if (success) {
                    Logger.info("ClickAction", "ClickNode success on ${node.className}")
                } else {
                    Logger.warn("ClickAction", "ClickNode returned false on ${node.className}")
                }
                ActionResult(success, "ClickNode")
            } catch (e: Exception) {
                Logger.error("ClickAction", "ClickNode error: ${e.message}")
                ActionResult(false, "ClickNode error: ${e.message}")
            }
        }
    }

    data object ClickCenter : ClickAction() {
        override fun perform(
            service: AccessibilityService,
            node: AccessibilityNodeInfo,
            screenWidth: Int,
            screenHeight: Int
        ): ActionResult {
            return try {
                val rect = Rect()
                node.getBoundsInScreen(rect)
                val x = ((rect.right + rect.left) / 2f)
                val y = ((rect.bottom + rect.top) / 2f)
                val path = Path()
                path.moveTo(x, y)
                val gesture = GestureDescription.Builder()
                    .addStroke(GestureDescription.StrokeDescription(path, 0, 100))
                    .build()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    val latch = CountDownLatch(1)
                    val success = AtomicBoolean(false)
                    service.dispatchGesture(gesture, object : AccessibilityService.GestureResultCallback() {
                        override fun onCompleted(gestureDescription: GestureDescription) {
                            success.set(true)
                            latch.countDown()
                        }
                        override fun onCancelled(gestureDescription: GestureDescription) {
                            success.set(false)
                            latch.countDown()
                        }
                    }, null)
                    latch.await(500, TimeUnit.MILLISECONDS)
                    val result = success.get()
                    if (result) {
                        Logger.info("ClickAction", "ClickCenter success at ($x, $y)")
                    } else {
                        Logger.warn("ClickAction", "ClickCenter cancelled/timeout at ($x, $y)")
                    }
                    ActionResult(result, "ClickCenter at ($x, $y)", x, y)
                } else {
                    Logger.error("ClickAction", "ClickCenter not supported on this API level")
                    ActionResult(false, "ClickCenter not supported")
                }
            } catch (e: Exception) {
                Logger.error("ClickAction", "ClickCenter error: ${e.message}")
                ActionResult(false, "ClickCenter error: ${e.message}")
            }
        }
    }

    data object Back : ClickAction() {
        override fun perform(
            service: AccessibilityService,
            node: AccessibilityNodeInfo,
            screenWidth: Int,
            screenHeight: Int
        ): ActionResult {
            return try {
                val success = service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                if (success) {
                    Logger.info("ClickAction", "Back success")
                } else {
                    Logger.warn("ClickAction", "Back returned false")
                }
                ActionResult(success, "Back")
            } catch (e: Exception) {
                Logger.error("ClickAction", "Back error: ${e.message}")
                ActionResult(false, "Back error: ${e.message}")
            }
        }
    }

    companion object {
        fun fromString(action: String): ClickAction {
            return when (action.lowercase()) {
                "clicknode" -> ClickNode
                "clickcenter" -> ClickCenter
                "back" -> Back
                else -> Click
            }
        }
    }
}

data class ActionResult(
    val result: Boolean,
    val message: String = "",
    val x: Float? = null,
    val y: Float? = null
)
