package io.github.flowingforever.deceit.modifier.definitions

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.modifier.Modifier
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.MurderWinner
import io.github.flowingforever.deceit.util.RoleUtil
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import java.util.*

class LoversModifier : Modifier("lovers"), MurderWinner {

    override fun getPrefix(): String = "<${getMiniMessageColor()}>❤</${getMiniMessageColor()}>"

    override fun getMiniMessageColor(): String = config.getString("color", "#FF66CC")

    override fun getName(): String = config.getString("name", "Lover")

    override fun hasWon(players: List<ServerPlayer>, values: GameValues): Boolean {
        val alive = players.filter { RoleUtil.isAlive(it) }
        return alive.isNotEmpty() && alive.all { p ->
            val partnerId = values.getValue<UUID>("lovers_${p.uuid}") ?: return@all false
            val partner = players.firstOrNull { it.uuid == partnerId } ?: return@all false
            RoleUtil.isAlive(partner)
        }
    }

    override fun winsWith(): String = "lovers"

    override fun winningEndsGames(): Boolean = true

    override fun init(minigame: DeceitMinigame, players: List<ServerPlayer>, level: ServerLevel, values: GameValues) {
        if (players.size <= 2) return

        val candidates = players.shuffled().toMutableList()
        val candidateOne = candidates.removeFirst()
        val candidateTwo = candidates.firstOrNull { !RoleUtil.isTraitor(it, values) } ?: return

        values.setValue("lovers_${candidateOne.uuid}", candidateTwo.uuid)
        values.setValue("lovers_${candidateTwo.uuid}", candidateOne.uuid)

        candidateOne.sendSystemMessage(FormattingUtil.translate(
            "deceit.modifier.lovers.assigned",
            FormattingUtil.parsed("prefix", getPrefix()),
            FormattingUtil.unparsed("player", candidateTwo.scoreboardName)
        ))
        candidateTwo.sendSystemMessage(FormattingUtil.translate(
            "deceit.modifier.lovers.assigned",
            FormattingUtil.parsed("prefix", getPrefix()),
            FormattingUtil.unparsed("player", candidateOne.scoreboardName)
        ))
    }

    override fun tick(minigame: DeceitMinigame, players: List<ServerPlayer>, level: ServerLevel, values: GameValues) {
        val aliveLovers = players.filter { RoleUtil.isAlive(it) && values.has("lovers_${it.uuid}") }
        if (aliveLovers.size == 1) {
            for (player in aliveLovers) {
                GameFunctions.eliminatePlayer(minigame, player, revealed = false, burning = false)
            }
        }
    }
}
