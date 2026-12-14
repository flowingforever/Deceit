package io.github.flowingforever.deceit.ability.definitions.innocent

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.events.server.player.PlayerTickEvent
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class SheriffCapAbility : Ability("sheriff_cap") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerTickEvent> { event ->
            val player = event.player
            val values = minigame.values
            if (values.getValue("revealed_${player.uuid}", false)) return@register
            val head = player.getItemBySlot(EquipmentSlot.HEAD)
            if (hasAbility(head)) {
                values.setValue("revealed_${player.uuid}", true)
            }
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.COPPER_HELMET)
}
