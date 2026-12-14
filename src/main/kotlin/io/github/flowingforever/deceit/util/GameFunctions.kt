package io.github.flowingforever.deceit.util

import io.github.flowingforever.deceit.event.MurderPostEliminationEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.mixin.MannequinAccessor
import io.github.flowingforever.deceit.role.Role
import net.casual.arcade.events.GlobalEventHandler
import net.casual.arcade.utils.TimeUtils.Seconds
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.casual.arcade.utils.player.clearPlayerInventory
import net.casual.arcade.utils.player.resetHealth
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.decoration.Mannequin
import net.minecraft.world.item.component.ResolvableProfile
import net.minecraft.world.level.GameType
import java.util.*

object GameFunctions {

    const val TAG_BURNING = "deceit_burning"

    fun assignRole(minigame: DeceitMinigame, player: ServerPlayer, role: Role, values: GameValues) {
        values.setValue("role_${player.uuid}", role)
        values.setValue("faction_${player.uuid}", role.faction)

        giveBells(player, values, role.getBells())

        player.clearPlayerInventory()
        player.foodData.setSaturation(2.0f)
        player.inventory.selectedSlot = 0
        val registries = minigame.server.registryAccess()
        for (item in role.getSpawnItems(registries)) {
            if (!item.isEmpty) {
                player.inventory.add(item.copy())
            }
        }
    }

    fun addPlayer(
        minigame: DeceitMinigame,
        player: ServerPlayer,
        role: Role,
        values: GameValues,
        location: LocationWithLevel<ServerLevel>
    ) {
        assignRole(minigame, player, role, values)
        player.teleportTo(location)
        player.setGameMode(GameType.ADVENTURE)
    }

    fun eliminatePlayer(
        minigame: DeceitMinigame,
        player: ServerPlayer,
        revealed: Boolean,
        burning: Boolean
    ) {
        val level = minigame.level
        val values = minigame.values
        values.setValue("revealed_${player.uuid}", revealed)
        player.resetHealth()
        player.setGameMode(GameType.SPECTATOR)

        val corpse = Mannequin(EntityTypes.MANNEQUIN, level)
        corpse.setPos(player.x, player.y, player.z)
        corpse.yRot = player.yRot
        corpse.xRot = player.xRot
        val accessor = corpse as MannequinAccessor
        accessor.`deceit$setProfile`(ResolvableProfile.createResolved(player.gameProfile))
        corpse.isCustomNameVisible = false
        accessor.`deceit$setHideDescription`(true)
        accessor.`deceit$setImmovable`(true)
        corpse.pose = Pose.SWIMMING
        corpse.isPermanentlyInvulnerable = true
        level.addFreshEntity(corpse)

        if (burning) {
            burnCorpse(minigame, corpse, 2)
        }

        // add time
        values.setValue(
            "time_limit",
            values.getValue("time_limit", 0L) + minigame.mapData.addedTime.toLong()
        )

        GlobalEventHandler.Server.broadcast(MurderPostEliminationEvent(minigame, player, corpse, revealed))
    }

    fun buyIfPossible(player: ServerPlayer, values: GameValues, cost: Int): Boolean {
        val coins = values.getValue("bells_${player.uuid}", 0)
        return if (coins >= cost) {
            values.setValue("bells_${player.uuid}", coins - cost)
            true
        } else {
            false
        }
    }

    fun payout(player: ServerPlayer, values: GameValues) {
        giveBells(player, values, 2)
    }

    fun giveBells(player: ServerPlayer, values: GameValues, bells: Int) {
        values.setValue("bells_${player.uuid}", values.getValue("bells_${player.uuid}", 0) + bells)
    }

    fun revealPlayerAsDead(uuid: UUID, values: GameValues, level: ServerLevel) {
        values.setValue("revealed_$uuid", true)
        val target = level.server.playerList.getPlayer(uuid) ?: return
        val packet = ClientboundPlayerInfoUpdatePacket(
            ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE,
            target
        )
        for (viewer in level.players()) {
            viewer.connection.send(packet)
        }
    }

    fun revealPlayerAsDead(player: ServerPlayer, values: GameValues, level: ServerLevel) {
        revealPlayerAsDead(player.uuid, values, level)
    }

    fun isCorpseBurning(corpse: Mannequin): Boolean {
        return corpse.entityTags().contains(TAG_BURNING) || corpse.isOnFire
    }

    fun burnCorpse(minigame: DeceitMinigame, corpse: Mannequin, seconds: Int) {
        corpse.addTag(TAG_BURNING)
        corpse.setSharedFlagOnFire(true)
        val level = corpse.level() as? ServerLevel ?: return
        level.playSound(
            null,
            corpse.x, corpse.y, corpse.z,
            SoundEvents.FIRECHARGE_USE,
            SoundSource.PLAYERS,
            1.0f,
            1.0f
        )

        minigame.scheduler.schedule(seconds.Seconds) {
            if (!corpse.isAlive) return@schedule
            level.playSound(
                null,
                corpse.x, corpse.y, corpse.z,
                SoundEvents.FIRE_EXTINGUISH,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
            )
            level.sendParticles(
                DustParticleOptions(0x261211, 1.5f),
                corpse.x, corpse.y, corpse.z,
                20,
                1.0, 0.3, 1.0,
                0.0
            )
            corpse.discard()
        }
    }
}
