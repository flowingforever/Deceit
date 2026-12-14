package io.github.flowingforever.deceit.minigame.decision.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.github.flowingforever.deceit.minigame.decision.DeceitDecisionMinigame
import io.github.flowingforever.deceit.minigame.decision.DeceitDecisionPhase
import io.github.flowingforever.deceit.minigame.decision.menu.MapVoteMenu
import net.casual.arcade.commands.CommandTree
import net.casual.arcade.commands.fail
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack

class DeceitDecisionVoteCommand(private val voting: DeceitDecisionMinigame): CommandTree<CommandSourceStack> {

    override fun create(buildContext: CommandBuildContext): LiteralArgumentBuilder<CommandSourceStack> {
        return CommandTree.buildLiteral("vote") {
            executes(::vote)
        }
    }

    private fun vote(context: CommandContext<CommandSourceStack>): Int {
        if (this.voting.state.isAt(DeceitDecisionPhase.Playing)) {
            return context.source.fail("A game is already in progress.")
        }
        val player = context.source.playerOrException
        if (!this.voting.players.isPlaying(player)) {
            return context.source.fail("You aren't in the map voting area.")
        }
        MapVoteMenu.open(this.voting, player)
        return Command.SINGLE_SUCCESS
    }



}