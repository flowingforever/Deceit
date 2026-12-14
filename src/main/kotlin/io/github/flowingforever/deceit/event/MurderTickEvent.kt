package io.github.flowingforever.deceit.event

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.minigame.events.MinigameEvent
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer

data class MurderTickEvent(
    override val minigame: DeceitMinigame,
    val players: List<ServerPlayer>,
    val level: ServerLevel
) : MinigameEvent
