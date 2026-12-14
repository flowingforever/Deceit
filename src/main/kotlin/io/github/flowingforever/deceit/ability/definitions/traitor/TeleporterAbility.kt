package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.event.MurderEndEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.mixin.MannequinAccessor
import io.github.flowingforever.deceit.util.MessageUtil
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.math.location.Location
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.casual.arcade.utils.player.sendSound
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.decoration.Mannequin
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.ResolvableProfile
import java.util.*

class TeleporterAbility : Ability("teleporter") {

    override fun registerEvents(minigame: DeceitMinigame) {
        val lastSavedPosition = HashMap<UUID, LocationWithLevel<ServerLevel>>()

        minigame.events.register<AbilityEvent> { event ->
            if (event.expectedAbility != id) return@register
            val user = event.player
            val stack = event.itemStack

            if (user.cooldowns.isOnCooldown(stack)) return@register
            user.cooldowns.addCooldown(stack, config.getInt("cooldown", 120) * 20)

            val savedPos = lastSavedPosition[user.uuid]
            if (savedPos != null) {
                val level = minigame.level
                level.sendParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    user.x, user.eyeY, user.z,
                    500,
                    1.0, 1.0, 1.0,
                    0.0
                )
                val decoy = Mannequin(EntityTypes.MANNEQUIN, level)
                decoy.setPos(user.x, user.y, user.z)
                decoy.yRot = user.yRot
                decoy.xRot = user.xRot
                (decoy as MannequinAccessor).`deceit$setProfile`(ResolvableProfile.createResolved(user.gameProfile))
                level.addFreshEntity(decoy)

                user.teleportTo(savedPos)
                user.sendSound(SoundEvents.PLAYER_TELEPORT, source = SoundSource.PLAYERS, volume = 1.0f, pitch = 1.0f)
                lastSavedPosition.remove(user.uuid)
            } else {
                lastSavedPosition[user.uuid] = LocationWithLevel(Location(user.x, user.y, user.z, user.yRot, user.xRot), minigame.level)
                user.sendSound(SoundEvents.PLAYER_TELEPORT, source = SoundSource.PLAYERS, volume = 1.0f, pitch = 2.0f)
                user.sendSystemMessage(MessageUtil.formatLang("deceit.ability.teleporter.saved"))
            }
        }

        minigame.events.register<MurderEndEvent> {
            lastSavedPosition.clear()
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.ENDER_PEARL)
}
