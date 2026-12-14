package io.github.flowingforever.deceit.ability.definitions.traitor

import com.mojang.math.Transformation
import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.mixin.DisplayAccessor
import io.github.flowingforever.deceit.mixin.InteractionAccessor
import io.github.flowingforever.deceit.mixin.ItemDisplayAccessor
import io.github.flowingforever.deceit.util.FormattingUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.casual.arcade.utils.TimeUtils.Seconds
import net.casual.arcade.utils.TimeUtils.Ticks
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.Interaction
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.joml.Quaternionf
import org.joml.Vector3f
import kotlin.math.sin

class FakeHealthKitAbility : Ability("fake_health_kit") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<AbilityEvent> { event ->
            if (event.expectedAbility != id) return@register
            val player = event.player
            val item = event.itemStack
            val level = minigame.level

            item.shrink(1)

            val interaction = Interaction(EntityTypes.INTERACTION, level)
            interaction.setPos(player.x, player.y + 1.0, player.z)
            val iAccessor = interaction as InteractionAccessor
            iAccessor.`deceit$setWidth`(1.0f)
            iAccessor.`deceit$setHeight`(1.0f)
            iAccessor.`deceit$setResponse`(true)
            interaction.addTag("fake_heal")
            level.addFreshEntity(interaction)

            val display = Display.ItemDisplay(EntityTypes.ITEM_DISPLAY, level)
            display.setPos(interaction.x, interaction.y, interaction.z)
            (display as ItemDisplayAccessor).`deceit$setItemStack`(ItemStack(Items.DYED_SHULKER_BOX.red()))
            val dAccessor = display as DisplayAccessor
            dAccessor.`deceit$setTransformation`(Transformation(
                Vector3f(0f, 0f, 0f),
                Quaternionf(),
                Vector3f(0.5f, 0.5f, 0.5f),
                Quaternionf()
            ))
            level.addFreshEntity(display)
            display.startRiding(interaction, true, false)

            var ticks = 0
            val rot = Quaternionf()
            fun animate() {
                if (minigame.closed || !display.isAlive) return
                val yOffset = (sin(ticks++ * 0.1) * 0.25).toFloat()
                rot.rotateY(Math.toRadians(5.0).toFloat())
                dAccessor.`deceit$setTransformationInterpolationDuration`(1)
                dAccessor.`deceit$setTransformationInterpolationDelay`(0)
                dAccessor.`deceit$setTransformation`(Transformation(
                    Vector3f(0f, yOffset, 0f),
                    Quaternionf(),
                    Vector3f(0.5f, 0.5f, 0.5f),
                    Quaternionf(rot)
                ))
                minigame.scheduler.schedule(1.Ticks) { animate() }
            }
            minigame.scheduler.schedule(1.Ticks) { animate() }
        }

        minigame.events.register<PlayerEntityInteractionEvent> { event ->
            if (event.hand != InteractionHand.MAIN_HAND) return@register
            val player = event.player
            val interaction = event.target as? Interaction ?: return@register
            if (!interaction.entityTags().contains("fake_heal")) return@register
            if (interaction.entityTags().contains("on_cooldown")) {
                player.sendSystemMessage(FormattingUtil.translate("deceit.ability.health_kit.cooldown"))
                return@register
            }

            interaction.addTag("on_cooldown")
            val level = minigame.level
            player.hurtServer(level, level.damageSources().magic(), config.getDouble("damage", 7.0).toFloat())
            player.addEffect(MobEffectInstance(
                MobEffects.WITHER,
                config.getInt("duration", 3) * 20,
                0,
                true,
                true,
                true
            ))
            level.sendParticles(
                ParticleTypes.DAMAGE_INDICATOR,
                player.x, player.eyeY, player.z,
                10,
                1.0, 1.0, 1.0,
                0.0
            )
            level.playSound(
                null,
                player.x, player.y, player.z,
                SoundEvents.WITHER_AMBIENT,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
            )

            minigame.scheduler.schedule(config.getInt("cooldown", 1).Seconds) {
                if (interaction.isAlive) {
                    interaction.removeTag("on_cooldown")
                }
            }
        }
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.DYED_SHULKER_BOX.red())
}
