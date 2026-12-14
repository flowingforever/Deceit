package io.github.flowingforever.deceit.role.definitions.innocent

import io.github.flowingforever.deceit.event.MurderEndEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.condition.TimedHudCondition
import io.github.flowingforever.deceit.role.definitions.AbstractInnocentRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.casual.arcade.utils.player.sendTitle
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import java.util.*

class SeerRole : AbstractInnocentRole("seer") {

    override fun registerEvents(minigame: DeceitMinigame) {
        val seerToPlayerMap = HashMap<UUID, UUID>()

        minigame.events.register<PlayerEntityInteractionEvent> { event ->
            if (event.hand != InteractionHand.MAIN_HAND) return@register
            val player = event.player
            if (!RoleUtil.isAlive(player)) return@register
            val target = event.target as? ServerPlayer ?: return@register
            val values = minigame.values
            val role = RoleUtil.getRole(player, values) ?: return@register
            if (role.id != id) return@register

            val condition = minigame.hud.getOrCreatePlayer(player.uuid, "seer_intuit") {
                TimedHudCondition(
                    hudProvider = { tc -> "${getPrefix()} <${getMiniMessageColor()}><b>${tc.duration / 20}s</b></${getMiniMessageColor()}>" }
                )
            }
            if (!condition.isAvailable) return@register

            val existingId = seerToPlayerMap[player.uuid]
            if (existingId != null) {
                val comparing = minigame.server.playerList.getPlayer(existingId) ?: return@register
                condition.duration = config.getInt("intuition-cooldown", 45) * 20L

                val role1 = RoleUtil.getRole(comparing, values)
                val role2 = RoleUtil.getRole(target, values)
                if (role1 == null || role2 == null) {
                    player.sendTitle(
                        Component.empty(),
                        FormattingUtil.translate("deceit.role.seer.no_data")
                    )
                    seerToPlayerMap.remove(player.uuid)
                    return@register
                }

                if (role1.winsWith() == role2.winsWith()) {
                    player.sendTitle(
                        Component.empty(),
                        FormattingUtil.translate("deceit.role.seer.similar_goals")
                    )
                } else {
                    player.sendTitle(
                        Component.empty(),
                        FormattingUtil.translate("deceit.role.seer.different_goals")
                    )
                }
                seerToPlayerMap.remove(player.uuid)
            } else {
                seerToPlayerMap[player.uuid] = target.uuid
                player.sendSystemMessage(FormattingUtil.translate(
                    "deceit.role.seer.marked",
                    FormattingUtil.parsed("prefix", getPrefix()),
                    FormattingUtil.unparsed("player", target.scoreboardName)
                ))
            }
        }

        minigame.events.register<MurderEndEvent> {
            seerToPlayerMap.clear()
        }
    }
}
