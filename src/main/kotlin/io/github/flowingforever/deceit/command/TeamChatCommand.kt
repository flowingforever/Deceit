package io.github.flowingforever.deceit.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.MessageUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.commands.CommandTree
import net.casual.arcade.commands.argument
import net.casual.arcade.utils.player.sendSound
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource

class TeamChatCommand(
    private val minigame: DeceitMinigame,
    private val alias: String = "teamchat"
) : CommandTree<CommandSourceStack> {

    override fun create(buildContext: CommandBuildContext): LiteralArgumentBuilder<CommandSourceStack> {
        return CommandTree.buildLiteral(alias) {
            argument("message", StringArgumentType.greedyString()) {
                executes(::execute)
            }
        }
    }

    private fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.source.player
        if (player == null) {
            ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.player_only"))
            return Command.SINGLE_SUCCESS
        }
        val values = minigame.values
        val role = RoleUtil.getRole(player, values) ?: return Command.SINGLE_SUCCESS
        if (RoleUtil.isInnocent(player, values)) {
            player.sendSystemMessage(MessageUtil.formatLang("deceit.command.teamchat.innocent"))
            return Command.SINGLE_SUCCESS
        }

        val team = RoleUtil.getAllInTeam(player, minigame.level.players(), values)
        val message = StringArgumentType.getString(ctx, "message")
        val formatted = FormattingUtil.parse(
            "<hover:show_text:'<gray>${player.scoreboardName}</gray>'>${player.scoreboardName}<reset><${role.getMiniMessageColor()}>: $message"
        )
        for (member in team) {
            member.sendSystemMessage(formatted)
            member.sendSound(SoundEvents.NOTE_BLOCK_BIT.value(), source = SoundSource.PLAYERS, volume = 1.0f, pitch = 1.0f)
        }
        return Command.SINGLE_SUCCESS
    }
}
