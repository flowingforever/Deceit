package io.github.flowingforever.deceit.ability.definitions.innocent

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.events.server.player.PlayerDamageEvent
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class ScalpelAbility : Ability("scalpel") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerDamageEvent>(phase = PlayerDamageEvent.PHASE_PRE) { event ->
            val victim = event.player
            val attacker = event.source.directEntity as? ServerPlayer ?: return@register
            val item = attacker.mainHandItem
            if (!hasAbility(item)) return@register

            event.cancel()
            if (minigame.values.getValue("intermission_phase", 0L) > 0L) return@register
            if (attacker.cooldowns.isOnCooldown(item)) return@register

            attacker.cooldowns.addCooldown(item, config.getInt("cooldown", 100))
            victim.heal(config.getDouble("heal", 3.0).toFloat())
            victim.addEffect(MobEffectInstance(
                MobEffects.REGENERATION,
                config.getInt("duration", 5) * 20,
                0,
                true,
                true,
                true
            ))
            val level = minigame.level
            level.sendParticles(
                ParticleTypes.HEART,
                victim.x, victim.y, victim.z,
                10,
                1.0, 1.0, 1.0,
                0.0
            )
            level.playSound(
                null,
                victim.x, victim.y, victim.z,
                SoundEvents.BREWING_STAND_BREW,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
            )
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.DYE.red())
}
