package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.ExplosiveUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.utils.TimeUtils.Ticks
import net.casual.arcade.utils.player.sendSound
import net.minecraft.server.level.ServerPlayer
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
import net.minecraft.world.phys.AABB

class ExplosiveAbility : Ability("explosive") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<AbilityEvent> { event ->
            if (event.expectedAbility != id) return@register
            val player = event.player
            val item = event.itemStack
            val level = minigame.level

            item.shrink(1)
            player.cooldowns.addCooldown(item, config.getInt("cooldown", 60) * 20)
            player.sendSound(SoundEvents.NOTE_BLOCK_BIT.value(), source = SoundSource.PLAYERS, volume = 1.0f, pitch = 1.0f)

            val sc = SulfurCube(EntityTypes.SULFUR_CUBE, level)
            sc.setPos(player.x, player.y, player.z)
            sc.isNoAi = true
            sc.setItemSlot(EquipmentSlot.BODY, ItemStack(Items.TNT))
            sc.deltaMovement = player.lookAngle
            sc.addEffect(MobEffectInstance(MobEffects.INVISIBILITY, MobEffectInstance.INFINITE_DURATION, 0, true, false))
            sc.getAttribute(Attributes.SCALE)?.baseValue = 0.5
            level.addFreshEntity(sc)

            val radius = config.getDouble("radius", 3.5)
            val damage = config.getDouble("damage", 40.0)
            val minimumDamage = config.getDouble("minimum-damage", 10.0)
            val velocityMultiplier = config.getDouble("velocity-multiplier", 0.5)
            val delay = config.getInt("delay", 5)

            fun pollProximity() {
                if (minigame.closed || !sc.isAlive) return
                val loc = sc.position()
                val box = AABB(
                    loc.x - radius, loc.y - radius, loc.z - radius,
                    loc.x + radius, loc.y + radius, loc.z + radius
                )
                val nearby = level.getEntitiesOfClass(ServerPlayer::class.java, box) {
                    RoleUtil.isAlive(it) && it.position().distanceToSqr(loc) <= radius * radius
                }
                if (nearby.isNotEmpty()) {
                    ExplosiveUtil.handleExplosionBuildup(
                        minigame, player, level, loc, radius, damage, minimumDamage, velocityMultiplier, delay
                    )
                    minigame.scheduler.schedule((delay * 2).Ticks) {
                        if (sc.isAlive) sc.discard()
                    }
                } else {
                    minigame.scheduler.schedule(2.Ticks) { pollProximity() }
                }
            }

            minigame.scheduler.schedule(60.Ticks) { pollProximity() }
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.TNT)
}
