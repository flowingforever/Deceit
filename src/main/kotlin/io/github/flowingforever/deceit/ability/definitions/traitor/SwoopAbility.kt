package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.ItemFactory
import net.casual.arcade.utils.player.sendSound
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potions

class SwoopAbility : Ability("swoop") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<AbilityEvent> { event ->
            if (event.expectedAbility != id) return@register
            val user = event.player
            val level = minigame.level
            val stack = event.itemStack

            if (user.cooldowns.isOnCooldown(stack)) return@register
            user.cooldowns.addCooldown(stack, config.getInt("cooldown", 120) * 20)

            user.addEffect(MobEffectInstance(
                MobEffects.INVISIBILITY,
                config.getInt("duration", 12) * 20,
                0,
                true,
                false,
                true
            ))
            user.arrowCount = 0

            level.sendParticles(
                ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0xFFFFFFFF.toInt()),
                user.x, user.eyeY, user.z,
                20,
                1.0, 1.0, 1.0,
                0.0
            )
            user.sendSound(SoundEvents.BREWING_STAND_BREW, source = SoundSource.PLAYERS, volume = 1.0f, pitch = 1.0f)
        }
    }

    override fun getDisplayItem(): ItemStack = ItemFactory.potion(Items.POTION, Potions.INVISIBILITY)
}
