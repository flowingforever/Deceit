package io.github.flowingforever.deceit.ability.definitions.innocent

import com.mojang.math.Transformation
import io.github.flowingforever.deceit.ability.Ability
import io.github.flowingforever.deceit.event.AbilityEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.mixin.DisplayAccessor
import io.github.flowingforever.deceit.mixin.TextDisplayAccessor
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.utils.TimeUtils.Ticks
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LightningBolt
import net.minecraft.world.entity.monster.cubemob.SulfurCube
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.joml.Quaternionf
import org.joml.Vector3f
import java.util.concurrent.atomic.AtomicBoolean

class ScannerAbility : Ability("scanner") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<AbilityEvent> { event ->
            if (event.expectedAbility != id) return@register
            val player = event.player
            val item = event.itemStack
            val values = minigame.values
            val level = minigame.level

            item.shrink(1)
            player.cooldowns.addCooldown(item, config.getInt("cooldown", 60) * 20)

            val sc = SulfurCube(EntityTypes.SULFUR_CUBE, level)
            sc.setPos(player.x, player.y, player.z)
            sc.setItemSlot(EquipmentSlot.BODY, ItemStack(Items.LIGHTNING_ROD.weathering().unaffected()))
            sc.isInvisible = true
            sc.isSilent = true
            sc.isNoAi = true
            sc.addTag("no_collide")
            level.addFreshEntity(sc)

            val delay = config.getInt("delay", 5)
            minigame.scheduler.schedule(delay.Ticks) {
                if (!sc.isAlive) return@schedule

                val radius = config.getDouble("radius", 3.0)
                val nearbyPlayers = level.getEntitiesOfClass(
                    ServerPlayer::class.java,
                    sc.boundingBox.inflate(radius)
                ) { it != player && RoleUtil.isAlive(it) }

                val hasTraitor = AtomicBoolean(false)
                strikeVisualLightning(level, sc.x, sc.y, sc.z)

                var tick = 1
                for (p in nearbyPlayers) {
                    val strikeTick = tick++
                    minigame.scheduler.schedule(strikeTick.Ticks) {
                        strikeVisualLightning(level, p.x, p.y, p.z)
                        if (RoleUtil.isTraitor(p, values)) {
                            hasTraitor.set(true)
                        }
                    }
                }

                minigame.scheduler.schedule(tick.Ticks) {
                    if (!sc.isAlive) return@schedule
                    val td = Display.TextDisplay(EntityTypes.TEXT_DISPLAY, level)
                    td.setPos(sc.x, sc.y, sc.z)
                    (td as TextDisplayAccessor).`deceit$setText`(
                        if (hasTraitor.get()) {
                            FormattingUtil.translate("deceit.ability.scanner.traitor_detected")
                        } else {
                            FormattingUtil.translate("deceit.ability.scanner.no_traitors")
                        }
                    )
                    val dAccessor = td as DisplayAccessor
                    dAccessor.`deceit$setTransformation`(Transformation(
                        Vector3f(0f, 0.5f, 0f),
                        Quaternionf(),
                        Vector3f(0.75f, 0.75f, 0.75f),
                        Quaternionf()
                    ))
                    dAccessor.`deceit$setBillboardConstraints`(Display.BillboardConstraints.VERTICAL)
                    level.addFreshEntity(td)
                    td.startRiding(sc, true, false)
                }
            }
        }
    }

    private fun strikeVisualLightning(level: net.minecraft.server.level.ServerLevel, x: Double, y: Double, z: Double) {
        val bolt = LightningBolt(EntityTypes.LIGHTNING_BOLT, level)
        bolt.setPos(x, y, z)
        bolt.setVisualOnly(true)
        level.addFreshEntity(bolt)
    }

    override fun getDisplayItem(): ItemStack = ItemStack(Items.LIGHTNING_ROD.weathering().unaffected())
}
