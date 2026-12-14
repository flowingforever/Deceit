package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.ExplosiveUtil
import net.casual.arcade.utils.TimeUtils.Ticks
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.cubemob.SulfurCube
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.phys.Vec3

class CreepanadeAbility : Ability("creepanade") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<AbilityEvent> { event ->
            if (event.expectedAbility != id) return@register
            val player = event.player
            val item = event.itemStack
            val level = minigame.level

            player.cooldowns.addCooldown(item, config.getInt("cooldown", 60) * 20)
            level.playSound(
                null,
                player.x, player.y, player.z,
                SoundEvents.CREEPER_HURT,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
            )

            val sc = SulfurCube(EntityTypes.SULFUR_CUBE, level)
            sc.setPos(player.x, player.eyeY, player.z)
            sc.setItemSlot(EquipmentSlot.BODY, ItemStack(Items.CREEPER_HEAD))
            sc.deltaMovement = player.lookAngle
            sc.addEffect(MobEffectInstance(MobEffects.INVISIBILITY, MobEffectInstance.INFINITE_DURATION, 0, true, false))
            sc.getAttribute(Attributes.SCALE)?.baseValue = 0.5
            sc.getAttribute(Attributes.AIR_DRAG_MODIFIER)?.baseValue = 0.5
            sc.getAttribute(Attributes.GRAVITY)?.baseValue = 0.05
            sc.getAttribute(Attributes.BOUNCINESS)?.baseValue = 1.0
            level.addFreshEntity(sc)

            val radius = config.getDouble("radius", 5.0)
            val damage = config.getDouble("damage", 20.0)
            val minimumDamage = config.getDouble("minimum-damage", 5.0)
            val velocityMultiplier = config.getDouble("velocity-multiplier", 0.5)
            val delay = config.getInt("delay", 5)

            minigame.scheduler.schedule(60.Ticks) {
                if (!sc.isAlive) return@schedule
                val loc = sc.position()
                sc.isNoGravity = true
                sc.deltaMovement = Vec3.ZERO
                ExplosiveUtil.handleExplosionBuildup(
                    minigame, player, level, loc, radius, damage, minimumDamage, velocityMultiplier, delay
                )
                minigame.scheduler.schedule((delay * 2).Ticks) {
                    if (sc.isAlive) sc.discard()
                }
            }
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.CREEPER_SPAWN_EGG)
}
