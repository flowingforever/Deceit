package io.github.flowingforever.deceit.listener

import io.github.flowingforever.deceit.menu.inventory.ShopMenu
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.server.player.PlayerSwapOffhandEvent

object ShopListener {

    fun register(minigame: DeceitMinigame) {
        minigame.events.register<PlayerSwapOffhandEvent> { event ->
            val player = event.player
            if (!RoleUtil.isAlive(player)) return@register
            if (minigame.values.getValue("intermission_phase", 0L) > 0L) return@register

            event.cancel()
            ShopMenu.createAndShowMenu(minigame, player)
        }
    }
}
