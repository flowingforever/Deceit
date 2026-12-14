package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.RoleUtil
import net.minecraft.core.GlobalPos
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.LodestoneTracker
import java.util.*

class TrackerAbility : Ability("tracker") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<AbilityEvent> { event ->
            if (event.expectedAbility != id) return@register
            val player = event.player
            val item = event.itemStack
            val values = minigame.values

            player.cooldowns.addCooldown(item, config.getInt("cooldown", 5) * 20)
            val tracked = minigame.level.players()
                .filter { it != player && RoleUtil.isAlive(it) && RoleUtil.isInnocent(it, values) }
                .minByOrNull { it.distanceToSqr(player) }
                ?: return@register

            item.set(
                DataComponents.LODESTONE_TRACKER,
                LodestoneTracker(Optional.of(GlobalPos(minigame.level.dimension(), tracked.blockPosition())), false)
            )
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.COMPASS)
}
