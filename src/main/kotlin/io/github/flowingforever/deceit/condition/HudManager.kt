package io.github.flowingforever.deceit.condition

import io.github.flowingforever.deceit.util.FormattingUtil
import net.casual.arcade.utils.player.sendActionBarMessage
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import java.util.LinkedHashMap
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class HudManager {
    private val worldConditions = linkedMapOf<String, HudCondition>()
    private val playerConditions = ConcurrentHashMap<UUID, LinkedHashMap<String, HudCondition>>()

    fun getOrCreateWorld(id: String, factory: () -> HudCondition): HudCondition {
        return worldConditions.getOrPut(id, factory)
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : HudCondition> getOrCreatePlayer(uuid: UUID, id: String, factory: () -> T): T {
        val map = playerConditions.computeIfAbsent(uuid) { linkedMapOf() }
        return map.getOrPut(id, factory) as T
    }

    fun tickAndRender(players: Collection<ServerPlayer>) {
        for (condition in worldConditions.values) {
            condition.tick()
        }
        for (map in playerConditions.values) {
            for (condition in map.values) {
                condition.tick()
            }
        }

        for (player in players) {
            val parts = mutableListOf<String>()
            for (condition in worldConditions.values) {
                if (condition.shouldShow(player)) {
                    val hud = condition.getHud()
                    if (hud.isNotEmpty()) parts.add(hud)
                }
            }
            val pMap = playerConditions[player.uuid]
            if (pMap != null) {
                for (condition in pMap.values) {
                    if (condition.shouldShow(player)) {
                        val hud = condition.getHud()
                        if (hud.isNotEmpty()) parts.add(hud)
                    }
                }
            }

            if (parts.isNotEmpty()) {
                val combined = parts.joinToString(" <dark_gray>|</dark_gray> ")
                player.sendActionBarMessage(FormattingUtil.parse(combined))
            } else {
                player.sendActionBarMessage(Component.empty())
            }
        }
    }

    fun clear() {
        worldConditions.clear()
        playerConditions.clear()
    }
}