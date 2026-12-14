package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.minecraft.world.entity.decoration.Mannequin
import net.minecraft.world.item.ItemStack

class TorchAbility : Ability("torch") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerEntityInteractionEvent> { event ->
            val player = event.player
            val item = player.getItemInHand(event.hand)
            if (!RoleUtil.isAlive(player)) return@register
            if (!hasAbility(item)) return@register
            val corpse = event.target as? Mannequin ?: return@register
            if (GameFunctions.isCorpseBurning(corpse)) return@register

            item.shrink(1)
            GameFunctions.burnCorpse(minigame, corpse, config.getInt("burn-time", 2))
        }
    }

    override fun getDisplayItem(): ItemStack? = null
}
