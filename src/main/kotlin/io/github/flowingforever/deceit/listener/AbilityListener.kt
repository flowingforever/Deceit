package io.github.flowingforever.deceit.listener

import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.ItemFactory
import net.casual.arcade.events.GlobalEventHandler
import net.casual.arcade.events.server.player.PlayerItemUseEvent
import net.casual.arcade.events.server.player.PlayerItemUseOnEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionResult
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.ItemStack

object AbilityListener {

    fun register(minigame: DeceitMinigame) {
        minigame.events.register<PlayerItemUseEvent>(phase = PlayerItemUseEvent.PHASE_PRE) { event ->
            if (tryTriggerAbility(minigame, event.player, event.stack)) {
                event.cancel(InteractionResult.SUCCESS)
            }
        }

        minigame.events.register<PlayerItemUseOnEvent> { event ->
            if (tryTriggerAbility(minigame, event.player, event.stack)) {
                event.cancel(InteractionResult.SUCCESS)
            }
        }
    }

    private fun tryTriggerAbility(minigame: DeceitMinigame, player: ServerPlayer, item: ItemStack): Boolean {
        if (player.isSpectator) return false
        if (player.hasEffect(MobEffects.UNLUCK)) return false
        if (item.isEmpty) return false
        if (player.cooldowns.isOnCooldown(item)) return false
        val abilityId = ItemFactory.getAbilityId(item) ?: return false
        if (minigame.values.getValue("intermission_phase", 0L) > 0L) return false

        GlobalEventHandler.Server.broadcast(AbilityEvent(minigame, player, item, abilityId))
        return true
    }
}
