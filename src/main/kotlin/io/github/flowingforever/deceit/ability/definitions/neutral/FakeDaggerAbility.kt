package io.github.flowingforever.deceit.ability.definitions.neutral

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.events.server.player.PlayerDamageEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class FakeDaggerAbility : Ability("fake_dagger") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerDamageEvent>(phase = PlayerDamageEvent.PHASE_PRE) { event ->
            val attacker = event.source.directEntity as? ServerPlayer ?: return@register
            val item = attacker.mainHandItem
            if (!hasAbility(item)) return@register
            event.amount = 0.0f
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.IRON_SWORD)
}
