package io.github.flowingforever.deceit.util

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.utils.TimeUtils.Ticks
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.phys.Vec3
import kotlin.math.sqrt

object ExplosiveUtil {

    fun handleExplosionBuildup(
        minigame: DeceitMinigame,
        thrower: ServerPlayer,
        level: ServerLevel,
        location: Vec3,
        radius: Double,
        damage: Double,
        minDmg: Double,
        veloMultiplier: Double,
        delay: Int
    ) {
        var tick = 0
        fun scheduleNext() {
            if (minigame.closed) return
            tick++
            level.playSound(
                null,
                location.x, location.y, location.z,
                SoundEvents.NOTE_BLOCK_BIT.value(),
                SoundSource.PLAYERS,
                1.0f,
                2.0f
            )
            if (tick >= delay) {
                handleExplosion(thrower, level, location, radius, damage, minDmg, veloMultiplier)
            } else {
                minigame.scheduler.schedule(2.Ticks) {
                    scheduleNext()
                }
            }
        }
        scheduleNext()
    }

    fun handleExplosion(
        thrower: ServerPlayer,
        level: ServerLevel,
        location: Vec3,
        radius: Double,
        damage: Double,
        minDmg: Double,
        veloMultiplier: Double
    ) {
        createExplosionEffect(level, location, radius / 2.0)
        damageNearbyPlayers(thrower, level, location, radius, damage, minDmg, veloMultiplier)
    }

    fun createExplosionEffect(level: ServerLevel, location: Vec3, offset: Double) {
        level.sendParticles(
            ParticleTypes.EXPLOSION,
            location.x, location.y, location.z,
            15,
            offset, 2.0, offset,
            0.0
        )
        level.sendParticles(
            ParticleTypes.LAVA,
            location.x, location.y, location.z,
            15,
            offset, 0.0, offset,
            0.0
        )
        level.playSound(
            null,
            location.x, location.y, location.z,
            SoundEvents.GENERIC_EXPLODE.value(),
            SoundSource.PLAYERS,
            1.0f,
            0.7f
        )
    }

    fun damageNearbyPlayers(
        thrower: ServerPlayer,
        level: ServerLevel,
        location: Vec3,
        radius: Double,
        damage: Double,
        minDmg: Double,
        veloMultiplier: Double
    ) {
        val radiusSq = radius * radius
        for (nearby in level.players()) {
            if (!RoleUtil.isAlive(nearby)) continue
            val distSq = nearby.position().distanceToSqr(location)
            if (distSq > radiusSq) continue

            val distance = sqrt(distSq).coerceAtLeast(0.01)
            val distanceMultiplier = (radius - distance) * veloMultiplier
            var push = nearby.position().subtract(location)
            push = if (push.lengthSqr() > 0.0) {
                push.normalize()
            } else {
                Vec3(0.0, 1.0, 0.0)
            }
            push = push.add(0.0, 0.2, 0.0).scale(distanceMultiplier)

            val dmg = maxOf(damage / distance, minDmg).toFloat()
            nearby.hurtServer(level, level.damageSources().playerAttack(thrower), dmg)
            nearby.deltaMovement = push
            nearby.needsSync = true
        }
    }
}
