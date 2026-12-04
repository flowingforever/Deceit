package io.github.flowingforever.deceit.minigame.decision.hud

import io.github.flowingforever.deceit.minigame.decision.DeceitDecisionMinigame
import net.casual.arcade.utils.time.MinecraftTimeDuration
import net.casual.arcade.virtual.visuals.bossbar.VirtualBossbar
import net.casual.arcade.virtual.visuals.transition.Transition
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer

class DeceitDecisionCountdown(private val voting: DeceitDecisionMinigame): Transition {

    private val bossbar = VirtualBossbar()

    override fun beforeTransition(players: Collection<ServerPlayer>, interval: MinecraftTimeDuration, updates: Int) {
        this.voting.visuals.addBossbar(this.bossbar)
    }

    override fun updateTransition(
        players: Collection<ServerPlayer>,
        current: Int,
        total: Int,
        remaining: MinecraftTimeDuration
    ) {
        this.bossbar.title.set(
            Component.translatable("deceit.voting.starting", Component.literal((total - current).toString())).withColor(0xff4b33)
        )
    }

    override fun afterTransition(players: Collection<ServerPlayer>) {
        this.voting.visuals.removeBossbar(this.bossbar)
    }

}