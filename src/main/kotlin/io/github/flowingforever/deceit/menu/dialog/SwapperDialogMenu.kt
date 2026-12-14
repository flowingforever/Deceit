package io.github.flowingforever.deceit.menu.dialog

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.condition.TimedHudCondition
import io.github.flowingforever.deceit.role.Role
import io.github.flowingforever.deceit.role.definitions.innocent.SwapperRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.guis.utils.dialog.NoticeDialog
import net.casual.arcade.utils.TimeUtils.Minutes
import net.casual.arcade.utils.component.event.ClickEventCallback
import net.casual.arcade.utils.component.event.CustomClickEventRegistry
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.math.location.Location
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.minecraft.core.Holder
import net.minecraft.network.chat.ClickEvent
import net.minecraft.server.dialog.DialogAction
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.LivingEntity
import java.util.*

object SwapperDialogMenu {

    fun openMenu(
        minigame: DeceitMinigame,
        player: ServerPlayer,
        condition: TimedHudCondition,
        cooldown: Int,
        p1: ServerPlayer?
    ) {
        val values = minigame.values
        val role = Deceit.roleManager.getRole("swapper") as? SwapperRole ?: return
        val candidates = minigame.level.players().filter { !values.getValue("revealed_${it.uuid}", false) }

        val dialog = NoticeDialog {
            title = FormattingUtil.translate(
                "deceit.ability.swapper.title",
                FormattingUtil.unparsed("color", role.getMiniMessageColor())
            )
            afterAction = DialogAction.NONE
            pause = false

            for (candidate in candidates) {
                val labelStr = if (candidate == p1) {
                    "${candidate.scoreboardName} ${role.getPrefix()}"
                } else {
                    candidate.scoreboardName
                }

                val clickId = Deceit.id("swapper_${UUID.randomUUID()}")
                CustomClickEventRegistry.registerTemporary(
                    clickId,
                    2.Minutes,
                    ClickEventCallback.Payloadless { clicker ->
                        if (clicker != player) return@Payloadless ClickEventCallback.Result.Fail
                        if (p1 != null) {
                            condition.duration = cooldown * 20L
                            player.closeContainer()
                            swapPositions(minigame.level, player, p1, candidate, role)
                        } else {
                            openMenu(minigame, player, condition, cooldown, candidate)
                        }
                        ClickEventCallback.Result.Consume
                    }
                )

                val line = FormattingUtil.parse(labelStr).withStyle { style ->
                    style.withClickEvent(ClickEvent.Custom(clickId, Optional.empty()))
                }
                addPlainMessageBody(line)
            }

            action {
                label = FormattingUtil.translate("deceit.gui.cancel")
            }
        }

        player.openDialog(Holder.direct(dialog))
    }

    private fun swapPositions(
        level: ServerLevel,
        swapper: ServerPlayer,
        p1: ServerPlayer,
        p2: ServerPlayer,
        role: Role
    ) {
        val (tp1, loc1) = resolveEntityAndLocation(level, p1) ?: run {
            swapper.sendSystemMessage(FormattingUtil.translate("deceit.ability.swapper.failed", FormattingUtil.parsed("prefix", role.getPrefix())))
            return
        }
        val (tp2, loc2) = resolveEntityAndLocation(level, p2) ?: run {
            swapper.sendSystemMessage(FormattingUtil.translate("deceit.ability.swapper.failed", FormattingUtil.parsed("prefix", role.getPrefix())))
            return
        }

        tp1.teleportTo(loc2)
        tp2.teleportTo(loc1)

        val message = FormattingUtil.translate("deceit.ability.swapper.swapped", FormattingUtil.parsed("prefix", role.getPrefix()))
        p1.sendSystemMessage(message)
        p2.sendSystemMessage(message)
    }

    private fun resolveEntityAndLocation(
        level: ServerLevel,
        player: ServerPlayer
    ): Pair<LivingEntity, LocationWithLevel<ServerLevel>>? {
        if (!RoleUtil.isAlive(player)) {
            val corpse = level.getEntities(EntityTypes.MANNEQUIN) { it.isAlive }
                .firstOrNull { it.profile.partialProfile().id == player.uuid }
                ?: return null
            return corpse to LocationWithLevel(Location(corpse.x, corpse.y, corpse.z, corpse.yRot, corpse.xRot), level)
        }
        return player to LocationWithLevel(Location(player.x, player.y, player.z, player.yRot, player.xRot), level)
    }

    private fun text(role: SwapperRole, text: String): String {
        return "<${role.getMiniMessageColor()}>$text</${role.getMiniMessageColor()}>"
    }
}
