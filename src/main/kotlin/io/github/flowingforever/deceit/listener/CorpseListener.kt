package io.github.flowingforever.deceit.listener

import com.mojang.math.Transformation
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.mixin.DisplayAccessor
import io.github.flowingforever.deceit.mixin.TextDisplayAccessor
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.events.server.player.PlayerEntityInteractionEvent
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.decoration.Mannequin
import org.joml.Quaternionf
import org.joml.Vector3f

object CorpseListener {

    fun register(minigame: DeceitMinigame) {
        minigame.events.register<PlayerEntityInteractionEvent>(priority = 100) { event ->
            if (event.hand != InteractionHand.MAIN_HAND) return@register
            val corpse = event.target as? Mannequin ?: return@register
            if (corpse.pose != Pose.SWIMMING) return@register
            if (GameFunctions.isCorpseBurning(corpse)) return@register
            if (corpse.passengers.isNotEmpty()) return@register
            if (!RoleUtil.isAlive(event.player)) return@register

            val values = minigame.values
            val profile = corpse.profile.partialProfile()
            val uuid = profile.id
            val name = profile.name

            GameFunctions.revealPlayerAsDead(uuid, values, minigame.level)

            val role = RoleUtil.getRole(uuid, values)
            val td = Display.TextDisplay(EntityTypes.TEXT_DISPLAY, minigame.level)
            td.setPos(corpse.x, corpse.y, corpse.z)
            td.yRot = corpse.yRot
            td.xRot = 0f

            val label = Component.literal(name)
                .append(Component.literal("\n"))
                .append(
                    if (role != null) {
                        FormattingUtil.parse("<${role.getMiniMessageColor()}>${role.getName()}</${role.getMiniMessageColor()}>")
                    } else {
                        FormattingUtil.translate("deceit.corpse.unknown_role")
                    }
                )
            (td as TextDisplayAccessor).`deceit$setText`(label)
            val dAccessor = td as DisplayAccessor
            dAccessor.`deceit$setTransformation`(Transformation(
                Vector3f(0f, 0.5f, 0f),
                Quaternionf(),
                Vector3f(0.5f, 0.5f, 0.5f),
                Quaternionf()
            ))
            dAccessor.`deceit$setBillboardConstraints`(Display.BillboardConstraints.VERTICAL)
            minigame.level.addFreshEntity(td)
            td.startRiding(corpse, true, false)
        }
    }
}
