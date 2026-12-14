package io.github.flowingforever.deceit.event

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.minigame.events.MinigameEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.damagesource.DamageSource

data class MurderPreEliminationEvent(
    override val minigame: DeceitMinigame,
    val eliminated: ServerPlayer,
    val source: DamageSource?,
    val revealed: Boolean
) : MinigameEvent
