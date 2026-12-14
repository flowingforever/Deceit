package io.github.flowingforever.deceit.condition

import net.minecraft.server.level.ServerPlayer

class TimedHudCondition(
    private val hudProvider: (TimedHudCondition) -> String,
    var visibilityPredicate: (TimedHudCondition, ServerPlayer) -> Boolean = { c, _ -> !c.isAvailable }
) : HudCondition {

    var duration: Long = 0L

    override val isAvailable: Boolean
        get() = duration <= 0L

    override fun getHud(): String = hudProvider(this)

    override fun shouldShow(viewer: ServerPlayer): Boolean = visibilityPredicate(this, viewer)

    override fun tick() {
        if (duration > 0L) {
            duration--
        }
    }

    override fun reset() {
        duration = 0L
    }
}