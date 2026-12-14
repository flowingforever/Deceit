package io.github.flowingforever.deceit.ability.definitions.innocent

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.menu.dialog.SwapperDialogMenu
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.condition.TimedHudCondition
import io.github.flowingforever.deceit.util.RoleUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class SwapperAbility : Ability("swapper") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<AbilityEvent> { event ->
            if (event.expectedAbility != id) return@register
            val player = event.player
            val values = minigame.values
            val role = RoleUtil.getRole(player, values) ?: return@register

            val condition = minigame.hud.getOrCreatePlayer(player.uuid, "swapper_swapping") {
                TimedHudCondition(
                    hudProvider = { tc -> "${role.getPrefix()} <${role.getMiniMessageColor()}><b>${tc.duration / 20}s</b></${role.getMiniMessageColor()}>" }
                )
            }
            if (!condition.isAvailable) return@register
            player.cooldowns.addCooldown(event.itemStack, 60)
            SwapperDialogMenu.openMenu(minigame, player, condition, config.getInt("cooldown", 90), null)
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.DISPENSER)
}
