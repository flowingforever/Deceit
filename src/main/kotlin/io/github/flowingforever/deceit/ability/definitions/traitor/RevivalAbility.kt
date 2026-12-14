package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.role.Faction
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.GlowUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.math.location.Location
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.decoration.Mannequin
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameType
import net.minecraft.world.scores.TeamColor

class RevivalAbility : Ability("revival") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerEntityInteractionEvent> { event ->
            val player = event.player
            val item = player.getItemInHand(event.hand)
            if (!RoleUtil.isAlive(player)) return@register
            if (!hasAbility(item)) return@register
            val corpse = event.target as? Mannequin ?: return@register
            if (GameFunctions.isCorpseBurning(corpse)) return@register

            val level = minigame.level
            val values = minigame.values
            val role = RoleUtil.getRole(player, values) ?: return@register

            if (countPlayersInTraitor(level, values) - countAlivePlayersInTraitor(level, values) < 1) {
                player.sendSystemMessage(FormattingUtil.translate(
                    "deceit.ability.revival.all_alive",
                    FormattingUtil.parsed("prefix", role.getPrefix())
                ))
                return@register
            }

            corpse.addTag(GameFunctions.TAG_BURNING)
            corpse.setSharedFlagOnFire(true)

            val profileId = corpse.profile.partialProfile().id
            val revived = minigame.server.playerList.getPlayer(profileId)
            if (revived == null) {
                player.sendSystemMessage(FormattingUtil.translate(
                    "deceit.ability.revival.offline",
                    FormattingUtil.parsed("prefix", role.getPrefix())
                ))
                return@register
            }

            val roles = Deceit.roleManager.getUnlimitedRoles(Faction.TRAITOR).shuffled()
            val selectedRole = roles.firstOrNull() ?: return@register
            revived.teleportTo(LocationWithLevel(Location(corpse.x, corpse.y, corpse.z, corpse.yRot, corpse.xRot), level))
            revived.setGameMode(GameType.ADVENTURE)
            corpse.discard()
            GameFunctions.assignRole(minigame, revived, selectedRole, values)

            val coloredRoleName = "<${selectedRole.getMiniMessageColor()}>${selectedRole.getName()}</${selectedRole.getMiniMessageColor()}>"
            player.sendSystemMessage(FormattingUtil.translate(
                "deceit.ability.revival.success_user",
                FormattingUtil.parsed("prefix", role.getPrefix()),
                FormattingUtil.parsed("role_prefix", selectedRole.getPrefix()),
                FormattingUtil.parsed("role_name", coloredRoleName)
            ))
            revived.sendSystemMessage(FormattingUtil.translate(
                "deceit.ability.revival.success_target",
                FormattingUtil.parsed("prefix", role.getPrefix()),
                FormattingUtil.parsed("role_prefix", selectedRole.getPrefix()),
                FormattingUtil.parsed("role_name", coloredRoleName)
            ))
            GlowUtil.setGlowOfPlayerToWorld(level, revived, TeamColor.BLACK)
        }
    }

    private fun countAlivePlayersInTraitor(level: ServerLevel, values: GameValues): Int {
        return level.players()
            .filter { RoleUtil.isAlive(it) }
            .count { RoleUtil.getRole(it, values)?.winsWith() == "traitor" }
    }

    private fun countPlayersInTraitor(level: ServerLevel, values: GameValues): Int {
        return level.players()
            .count { RoleUtil.getRole(it, values)?.winsWith() == "traitor" }
    }

    override fun getDisplayItem(): ItemStack? = null
}
