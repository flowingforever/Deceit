package io.github.flowingforever.deceit.menu.inventory

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.guis.core.container.ContainerGui
import net.casual.arcade.guis.utils.ContainerType
import net.casual.arcade.utils.player.sendSound
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource

object ShopMenu {

    fun createAndShowMenu(minigame: DeceitMinigame, player: ServerPlayer) {
        val values = minigame.values
        val role = RoleUtil.getRole(player, values) ?: return
        val items = role.getShopItems(minigame.server.registryAccess())
        val rows = (1 + (items.size / 9)).coerceIn(1, 6)
        val containerType = when (rows) {
            1 -> ContainerType.Generic9x1
            2 -> ContainerType.Generic9x2
            3 -> ContainerType.Generic9x3
            4 -> ContainerType.Generic9x4
            5 -> ContainerType.Generic9x5
            else -> ContainerType.Generic9x6
        }

        val gui = ContainerGui(player, containerType, overrideInventory = false)
        val bells = values.getValue("bells_${player.uuid}", 0)
        gui.setTitle(FormattingUtil.translate("deceit.shop.title", FormattingUtil.unparsed("bells", bells)))

        items.forEachIndexed { index, entry ->
            if (index >= containerType.slots) return@forEachIndexed
            gui.setSlot(index, entry.getDisplayItem()) {
                if (GameFunctions.buyIfPossible(player, values, entry.cost)) {
                    for (stack in entry.itemStacks) {
                        player.inventory.add(stack.copy())
                    }
                    player.sendSound(SoundEvents.ENCHANTMENT_TABLE_USE, source = SoundSource.PLAYERS, volume = 1.0f, pitch = 2.0f)
                    createAndShowMenu(minigame, player)
                } else {
                    player.sendSound(SoundEvents.NOTE_BLOCK_BIT.value(), source = SoundSource.PLAYERS, volume = 1.0f, pitch = 0.5f)
                }
            }
        }

        gui.open()
    }
}
