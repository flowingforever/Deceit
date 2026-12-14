package io.github.flowingforever.deceit.role.definitions.innocent

import io.github.flowingforever.deceit.event.MurderEndEvent
import io.github.flowingforever.deceit.event.MurderTickEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.condition.TimedHudCondition
import io.github.flowingforever.deceit.role.definitions.AbstractInnocentRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.MiscUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.casual.arcade.utils.player.sendSound
import net.casual.arcade.utils.player.sendTitle
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.decoration.Mannequin
import java.util.*

class ForensicRole : AbstractInnocentRole("forensic") {

    override fun registerEvents(minigame: DeceitMinigame) {
        val forensicToCorpseMap = HashMap<UUID, UUID>()

        minigame.events.register<PlayerEntityInteractionEvent> { event ->
            if (event.hand != InteractionHand.MAIN_HAND) return@register
            val player = event.player
            if (!RoleUtil.isAlive(player)) return@register
            val values = minigame.values
            val role = RoleUtil.getRole(player, values) ?: return@register
            if (role.id != id) return@register

            when (val target = event.target) {
                is Mannequin -> {
                    if (GameFunctions.isCorpseBurning(target)) return@register
                    forensicToCorpseMap[player.uuid] = target.uuid
                    player.sendSystemMessage(FormattingUtil.translate(
                        "deceit.role.forensic.marked",
                        FormattingUtil.parsed("prefix", getPrefix())
                    ))
                }
                is ServerPlayer -> {
                    val condition = minigame.hud.getOrCreatePlayer(player.uuid, "forensic_examine") {
                        TimedHudCondition(
                            hudProvider = { tc -> "${getPrefix()} <${getMiniMessageColor()}><b>${tc.duration / 20}s</b></${getMiniMessageColor()}>" }
                        )
                    }
                    if (!condition.isAvailable) return@register
                    val corpseUuid = forensicToCorpseMap[player.uuid] ?: return@register
                    val corpse = minigame.level.getEntity(corpseUuid) as? Mannequin ?: return@register
                    val trackedUuids = corpse.entityTags().mapNotNull { MiscUtil.fromStringOrNull(it) }

                    condition.duration = config.getInt("examine-cooldown", 25) * 20L
                    if (trackedUuids.contains(target.uuid)) {
                        player.sendTitle(
                            Component.empty(),
                            FormattingUtil.translate("deceit.role.forensic.at_the_scene")
                        )
                        player.sendSound(SoundEvents.NOTE_BLOCK_BIT.value(), source = SoundSource.PLAYERS, volume = 1.0f, pitch = 0.5f)
                    } else {
                        player.sendTitle(
                            Component.empty(),
                            FormattingUtil.translate("deceit.role.forensic.not_at_the_scene")
                        )
                        player.sendSound(SoundEvents.NOTE_BLOCK_BIT.value(), source = SoundSource.PLAYERS, volume = 1.0f, pitch = 2.0f)
                    }
                }
            }
        }

        minigame.events.register<MurderTickEvent> { event ->
            val level = event.level
            val radius = config.getDouble("corpse-detection-radius", 4.0)
            val corpses = level.getEntities(EntityTypes.MANNEQUIN) { it.isAlive }
            for (corpse in corpses) {
                val box = corpse.boundingBox.inflate(radius)
                val nearbyPlayers = level.getEntitiesOfClass(ServerPlayer::class.java, box) { RoleUtil.isAlive(it) }
                for (p in nearbyPlayers) {
                    corpse.addTag(p.stringUUID)
                }
            }
        }

        minigame.events.register<MurderEndEvent> {
            forensicToCorpseMap.clear()
        }
    }
}
