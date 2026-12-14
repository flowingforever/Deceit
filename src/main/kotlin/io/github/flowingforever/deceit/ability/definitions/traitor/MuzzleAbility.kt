package io.github.flowingforever.deceit.ability.definitions.traitor

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.FormattingUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.casual.arcade.utils.TimeUtils.Ticks
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import java.util.concurrent.ThreadLocalRandom

class MuzzleAbility : Ability("muzzle") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<PlayerEntityInteractionEvent> { event ->
            if (event.hand != InteractionHand.MAIN_HAND) return@register
            val user = event.player
            val victim = event.target as? ServerPlayer ?: return@register
            val item = user.mainHandItem
            if (!hasAbility(item)) return@register
            if (user.cooldowns.isOnCooldown(item)) return@register

            user.cooldowns.addCooldown(item, config.getInt("cooldown", 60) * 20)
            val role = Deceit.roleManager.getRole("traitor") ?: return@register
            val duration = config.getInt("duration", 12)
            item.shrink(1)

            if (config.getBoolean("instant", false)) {
                user.sendSystemMessage(FormattingUtil.translate(
                    "deceit.ability.muzzle.muzzled",
                    FormattingUtil.parsed("prefix", role.getPrefix()),
                    FormattingUtil.unparsed("player", victim.scoreboardName),
                    FormattingUtil.unparsed("duration", duration)
                ))
                victim.addEffect(MobEffectInstance(MobEffects.UNLUCK, duration * 20, 0, false, false, false))
            } else {
                val minWait = maxOf(config.getInt("minimum-wait-time", 3), 0)
                val maxWait = config.getInt("maximum-wait-time", 10).coerceIn(minWait, 30)
                val waitTicks = if (maxWait > minWait) {
                    ThreadLocalRandom.current().nextInt(minWait * 20, maxWait * 20)
                } else {
                    minWait * 20
                }

                user.sendSystemMessage(FormattingUtil.translate(
                    "deceit.ability.muzzle.pending",
                    FormattingUtil.parsed("prefix", role.getPrefix()),
                    FormattingUtil.unparsed("player", victim.scoreboardName),
                    FormattingUtil.unparsed("delay", waitTicks / 20)
                ))
                minigame.scheduler.schedule(waitTicks.Ticks) {
                    if (minigame.closed) return@schedule
                    user.sendSystemMessage(FormattingUtil.translate(
                        "deceit.ability.muzzle.muzzled",
                        FormattingUtil.parsed("prefix", role.getPrefix()),
                        FormattingUtil.unparsed("player", victim.scoreboardName),
                        FormattingUtil.unparsed("duration", duration)
                    ))
                    victim.addEffect(MobEffectInstance(MobEffects.UNLUCK, duration * 20, 0, false, false, false))
                }
            }
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.SLIME_BALL)
}
