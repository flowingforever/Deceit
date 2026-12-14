package io.github.flowingforever.deceit.role.definitions.innocent

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.condition.TimedHudCondition
import io.github.flowingforever.deceit.role.definitions.AbstractInnocentRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.GlowUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.math.location.Location
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.decoration.Mannequin
import net.minecraft.world.level.GameType
import net.minecraft.world.scores.TeamColor

class AltruistRole : AbstractInnocentRole("altruist") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerEntityInteractionEvent> { event ->
            if (event.hand != InteractionHand.MAIN_HAND) return@register
            val player = event.player
            if (!RoleUtil.isAlive(player)) return@register
            val corpse = event.target as? Mannequin ?: return@register
            if (GameFunctions.isCorpseBurning(corpse)) return@register
            val values = minigame.values
            val role = RoleUtil.getRole(player, values) ?: return@register
            if (role.id != id) return@register

            val condition = minigame.hud.getOrCreatePlayer(player.uuid, "altruist_revival") {
                TimedHudCondition(
                    hudProvider = { tc -> "${getPrefix()} <${getMiniMessageColor()}><b>${tc.duration / 20}s</b></${getMiniMessageColor()}>" }
                )
            }
            if (!condition.isAvailable) return@register

            corpse.addTag(GameFunctions.TAG_BURNING)
            corpse.setSharedFlagOnFire(true)
            condition.duration = 1000L

            val profileId = corpse.profile.partialProfile().id
            val revived = minigame.server.playerList.getPlayer(profileId)
            if (revived == null) {
                player.sendSystemMessage(FormattingUtil.translate(
                    "deceit.role.altruist.offline",
                    FormattingUtil.parsed("prefix", role.getPrefix())
                ))
                return@register
            }

            revived.teleportTo(LocationWithLevel(Location(corpse.x, corpse.y, corpse.z, corpse.yRot, corpse.xRot), minigame.level))
            revived.setGameMode(GameType.ADVENTURE)
            corpse.discard()

            player.sendSystemMessage(FormattingUtil.translate(
                "deceit.role.altruist.sacrificed",
                FormattingUtil.parsed("prefix", role.getPrefix()),
                FormattingUtil.unparsed("player", revived.scoreboardName)
            ))
            GameFunctions.eliminatePlayer(minigame, player, config.getBoolean("reveals-on-sacrifice", false), true)
            revived.sendSystemMessage(FormattingUtil.translate(
                "deceit.role.altruist.resurrected",
                FormattingUtil.parsed("prefix", role.getPrefix()),
                FormattingUtil.parsed("role_prefix", getPrefix()),
                FormattingUtil.parsed("role_name", "<${getMiniMessageColor()}>${getName()}</${getMiniMessageColor()}>")
            ))
            GlowUtil.setGlowOfPlayerToWorld(minigame.level, revived, TeamColor.BLACK)
        }
    }
}
