package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import net.casual.arcade.events.server.player.PlayerDamageEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.phys.Vec3

class BackstabAbility : Ability("backstab") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerDamageEvent>(phase = PlayerDamageEvent.PHASE_PRE) { event ->
            val victim = event.player
            val attacker = event.source.directEntity as? ServerPlayer ?: return@register
            val item = attacker.mainHandItem
            if (!hasAbility(item)) return@register

            if (attacker.cooldowns.isOnCooldown(item)) {
                event.amount = 0.0f
                return@register
            }

            attacker.cooldowns.addCooldown(item, config.getInt("cooldown", 30) * 20)
            if (!isBehindPlayer(attacker, victim)) {
                event.amount /= 2.0f
                return@register
            }
            event.amount = 2000.0f
        }
    }

    private fun isBehindPlayer(attacker: ServerPlayer, victim: ServerPlayer): Boolean {
        val look = victim.lookAngle
        val victimFacing = Vec3(look.x, 0.0, look.z)
        val victimToAttacker = Vec3(attacker.x - victim.x, 0.0, attacker.z - victim.z)

        if (victimFacing.lengthSqr() == 0.0 || victimToAttacker.lengthSqr() == 0.0) {
            return false
        }

        val behindDot = victimFacing.normalize().scale(-1.0).dot(victimToAttacker.normalize())
        return behindDot >= 0.5
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.IRON_SWORD)
}
