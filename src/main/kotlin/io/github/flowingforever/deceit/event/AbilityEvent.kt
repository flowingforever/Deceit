package io.github.flowingforever.deceit.event

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.events.server.player.PlayerEvent
import net.casual.arcade.minigame.events.MinigameEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack

data class AbilityEvent(
    override val minigame: DeceitMinigame,
    override val player: ServerPlayer,
    val itemStack: ItemStack,
    val expectedAbility: String
) : MinigameEvent, PlayerEvent
