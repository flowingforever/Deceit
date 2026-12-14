package io.github.flowingforever.deceit.event

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.minigame.events.MinigameEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.decoration.Mannequin

data class MurderPostEliminationEvent(
    override val minigame: DeceitMinigame,
    val eliminated: ServerPlayer,
    val corpse: Mannequin,
    val revealed: Boolean
) : MinigameEvent
