package io.github.flowingforever.deceit.util

import io.github.flowingforever.deceit.minigame.GameValues
import net.minecraft.server.level.ServerPlayer

interface MurderWinner {
    fun getPrefix(): String
    fun getMiniMessageColor(): String
    fun getName(): String
    fun hasWon(players: List<ServerPlayer>, values: GameValues): Boolean
    fun winsWith(): String
    fun winningEndsGames(): Boolean
}
