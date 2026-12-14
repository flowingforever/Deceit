package io.github.flowingforever.deceit.condition

import net.minecraft.server.level.ServerPlayer

interface HudCondition {
    fun getHud(): String
    fun shouldShow(viewer: ServerPlayer): Boolean
    val isAvailable: Boolean
    fun tick() {}
    fun reset() {}
}
