package io.github.flowingforever.deceit.listener

import io.github.flowingforever.deceit.event.MurderPreEliminationEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.mixin.PlayerInfoUpdatePacketAccessor
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.GlobalEventHandler
import net.casual.arcade.events.server.player.PlayerChatEvent
import net.casual.arcade.events.server.player.PlayerClientboundPacketEvent
import net.casual.arcade.events.server.player.PlayerClientboundPacketEvent.Companion.replacePacketRecursively
import net.casual.arcade.events.server.player.PlayerDamageEvent
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.math.location.Location
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.level.GameType

object PreventionListener {

    fun register(minigame: DeceitMinigame) {
        minigame.events.register<PlayerDamageEvent>(priority = 100, phase = PlayerDamageEvent.PHASE_POST) { event ->
            val victim = event.player
            if (!RoleUtil.isAlive(victim)) return@register
            if (event.amount < victim.health) return@register

            event.amount = 0.0f
            event.cancel()

            val source = event.source
            var discovered = false
            if (source.`is`(DamageTypes.FELL_OUT_OF_WORLD) || source.`is`(DamageTypes.GENERIC_KILL)) {
                val spawn = minigame.spawn()
                victim.teleportTo(LocationWithLevel(Location(spawn.position.x, spawn.position.y + 20.0, spawn.position.z, spawn.yRot, spawn.xRot), minigame.level))
                discovered = true
            }

            val onFire = source.`is`(DamageTypeTags.IS_FIRE)

            GlobalEventHandler.Server.broadcast(MurderPreEliminationEvent(minigame, victim, source, discovered))
            GameFunctions.eliminatePlayer(minigame, victim, discovered, onFire)
        }

        // i'd rather Not have people see that Someone is dead Thanks
        minigame.events.register<PlayerClientboundPacketEvent> { event ->
            val viewer = event.player
            if (!RoleUtil.isAlive(viewer)) return@register
            val values = minigame.values

            event.replacePacketRecursively { _, packet ->
                if (packet is ClientboundPlayerInfoUpdatePacket &&
                    packet.actions().contains(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE)
                ) {
                    var modified = false
                    val newEntries = packet.entries().map { entry ->
                        if (entry.profileId() != viewer.uuid &&
                            entry.gameMode() == GameType.SPECTATOR &&
                            !values.getValue("revealed_${entry.profileId()}", true)
                        ) {
                            modified = true
                            ClientboundPlayerInfoUpdatePacket.Entry(
                                entry.profileId(),
                                entry.profile(),
                                entry.listed(),
                                entry.latency(),
                                GameType.ADVENTURE,
                                entry.displayName(),
                                entry.showHat(),
                                entry.listOrder(),
                                entry.chatSession()
                            )
                        } else {
                            entry
                        }
                    }
                    if (modified) {
                        (packet as PlayerInfoUpdatePacketAccessor).`deceit$setEntries`(newEntries)
                    }
                }
                packet
            }
        }

        // todo: introduce svc support
        minigame.events.register<PlayerChatEvent>(priority = 100) { event ->
            val sender = event.player
            if (!RoleUtil.isAlive(sender)) {
                event.addFilter { viewer -> !RoleUtil.isAlive(viewer) && viewer.level() == sender.level() }
            } else {
                if (sender.hasEffect(MobEffects.UNLUCK)) {
                    event.cancel()
                    return@register
                }
                event.addFilter { viewer -> viewer.level() == sender.level() }
            }
        }
    }
}
