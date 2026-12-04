package io.github.flowingforever.deceit.minigame.decision.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.github.flowingforever.deceit.minigame.decision.DeceitDecisionMinigame
import io.github.flowingforever.deceit.minigame.decision.DeceitDecisionPhase
import net.casual.arcade.commands.CommandTree
import net.casual.arcade.commands.fail
import net.casual.arcade.commands.literal
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack

class DeceitDecisionCommand(private val voting: DeceitDecisionMinigame): CommandTree<CommandSourceStack> {

    override fun create(buildContext: CommandBuildContext): LiteralArgumentBuilder<CommandSourceStack> {
        return CommandTree.buildLiteral("deceit") {
            literal("vote")
            literal("ready") {
                executes(::ready)
            }
        }
    }

    private fun ready(context: CommandContext<CommandSourceStack>): Int {
        if (!this.voting.state.isAt(DeceitDecisionPhase.Starting)) {
            return context.source.fail("The game isn't planned on starting just yet.")
        }
        val player = context.source.playerOrException
        if (!this.voting.players.isPlaying(player)) {
            return context.source.fail("You aren't in the map voting area.")
        }
        this.voting.ready(player, !this.voting.ready(player))
        return Command.SINGLE_SUCCESS
    }

}