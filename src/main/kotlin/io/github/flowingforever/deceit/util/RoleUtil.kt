package io.github.flowingforever.deceit.util

import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.role.Faction
import io.github.flowingforever.deceit.role.Role
import io.github.flowingforever.deceit.role.RoleManager
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import java.util.*

object RoleUtil {

    fun isAlive(player: ServerPlayer): Boolean {
        return !player.isSpectator && !player.isCreative
    }

    fun getRole(uuid: UUID, values: GameValues): Role? {
        return values.getValue("role_$uuid")
    }

    fun getRole(player: ServerPlayer, values: GameValues): Role? {
        return getRole(player.uuid, values)
    }

    fun getRoleElseInnocent(player: ServerPlayer, values: GameValues, manager: RoleManager): Role {
        return getRole(player, values) ?: manager.getRole("innocent")!!
    }

    fun areSameTeam(p1: ServerPlayer, p2: ServerPlayer, values: GameValues): Boolean {
        val r1 = getRole(p1, values)
        val r2 = getRole(p2, values)
        return r1 != null && r2 != null && r1.isSameTeam(r2)
    }

    fun canSeeTeam(viewer: ServerPlayer, target: ServerPlayer, values: GameValues): Boolean {
        val r1 = getRole(viewer, values)
        val r2 = getRole(target, values)
        return (r1 != null && r2 != null && r1.isSameTeam(r2) && r1.canSeeTeam())
                || viewer == target
    }

    fun isEvil(player: ServerPlayer, values: GameValues): Boolean {
        val role = getRole(player, values)
        return role != null && role.faction != Faction.INNOCENT
    }

    fun isInnocent(player: ServerPlayer, values: GameValues): Boolean {
        val role = getRole(player, values)
        return role != null && role.faction == Faction.INNOCENT
    }

    fun isTraitor(player: ServerPlayer, values: GameValues): Boolean {
        val role = getRole(player, values)
        return role != null && role.faction == Faction.TRAITOR
    }

    fun isTeamAlive(players: List<ServerPlayer>, values: GameValues, faction: Faction): Boolean {
        return players
            .filter { isAlive(it) }
            .any { values.getValue("faction_${it.uuid}", Faction.INNOCENT) == faction }
    }

    fun isTeamAlive(players: List<ServerPlayer>, values: GameValues, winsWith: String): Boolean {
        return players
            .filter { isAlive(it) }
            .any { getRole(it, values)?.winsWith() == winsWith }
    }

    fun onlyPlayersInFactionRemain(players: List<ServerPlayer>, values: GameValues, faction: Faction): Boolean {
        val alive = players.filter { isAlive(it) }
        return alive.isNotEmpty() && alive.all { values.getValue("faction_${it.uuid}", Faction.INNOCENT) == faction }
    }

    fun onlyPlayersInTeamRemain(players: List<ServerPlayer>, values: GameValues, team: String): Boolean {
        val alive = players.filter { isAlive(it) }
        return alive.isNotEmpty() && alive.all { getRole(it, values)?.winsWith() == team }
    }

    fun getAllInTeam(focus: ServerPlayer, players: List<ServerPlayer>, values: GameValues): List<ServerPlayer> {
        return players
            .filter { areSameTeam(focus, it, values) }
            .filter { isAlive(it) }
    }

    fun getAllWithTeam(level: ServerLevel, values: GameValues, team: String): List<ServerPlayer> {
        return level.players()
            .filter { isAlive(it) }
            .filter { getRole(it, values)?.winsWith() == team }
    }

    fun getAllWithRole(level: ServerLevel, values: GameValues, roleId: String): List<ServerPlayer> {
        return level.players()
            .filter { isAlive(it) }
            .filter { getRole(it, values)?.id == roleId }
    }

    fun canSeeDousedPlayers(viewer: ServerPlayer, values: GameValues): Boolean {
        val role = getRole(viewer, values)
        return role != null && role.winsWith().equals("pyromaniac", ignoreCase = true)
    }
}
