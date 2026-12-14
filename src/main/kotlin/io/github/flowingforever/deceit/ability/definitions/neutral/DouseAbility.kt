package io.github.flowingforever.deceit.ability.definitions.neutral

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.casual.arcade.utils.player.sendSound
import net.minecraft.core.component.DataComponents
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class DouseAbility : Ability("douse") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerEntityInteractionEvent> { event ->
            val player = event.player
            val item = player.getItemInHand(event.hand)
            if (!hasAbility(item)) return@register
            val doused = event.target as? ServerPlayer ?: return@register
            val values = minigame.values
            if (player.cooldowns.isOnCooldown(item)) return@register
            if (values.getValue("intermission_phase", 0L) > 0L) return@register
            val role = Deceit.roleManager.getRole("pyromaniac") ?: return@register

            if (values.getValue("doused_${doused.uuid}", false)) {
                if (allAlivePlayersDoused(minigame.level, values)) {
                    player.sendSound(SoundEvents.FIRE_EXTINGUISH, source = SoundSource.PLAYERS, volume = 1.0f, pitch = 0.7f)
                    doused.sendSound(SoundEvents.FIRE_EXTINGUISH, source = SoundSource.PLAYERS, volume = 1.0f, pitch = 0.7f)
                    GameFunctions.eliminatePlayer(minigame, doused, revealed = false, burning = true)
                }
            } else {
                player.cooldowns.addCooldown(item, config.getInt("cooldown", 20) * 20)
                values.setValue("doused_${doused.uuid}", true)
                player.sendSystemMessage(FormattingUtil.translate(
                    "deceit.ability.douse.doused",
                    FormattingUtil.parsed("prefix", role.getPrefix()),
                    FormattingUtil.unparsed("player", doused.scoreboardName)
                ))
                player.sendSound(SoundEvents.BREWING_STAND_BREW, source = SoundSource.PLAYERS, volume = 1.0f, pitch = 0.5f)
                if (allAlivePlayersDoused(minigame.level, values)) {
                    val currentName = item.get(DataComponents.ITEM_NAME) ?: FormattingUtil.translate("deceit.item.magma_energy")
                    item.set(
                        DataComponents.ITEM_NAME,
                        currentName.copy().withColor(FormattingUtil.parseColor(role.getMiniMessageColor()))
                    )
                }
            }
        }
    }

    private fun allAlivePlayersDoused(level: ServerLevel, values: GameValues): Boolean {
        val targets = level.players()
            .filter { RoleUtil.isAlive(it) }
            .filter {
                val r = RoleUtil.getRole(it, values)
                r != null && r.winsWith() != "pyromaniac"
            }
        return targets.isNotEmpty() && targets.all { values.getValue("doused_${it.uuid}", false) }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.BLAZE_ROD)
}
