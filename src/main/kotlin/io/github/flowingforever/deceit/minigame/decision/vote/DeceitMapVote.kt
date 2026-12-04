package io.github.flowingforever.deceit.minigame.decision.vote

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.RandomSource
import java.util.UUID

class DeceitMapVote {

    private val votes = Object2ObjectOpenHashMap<UUID, Identifier>()

    fun vote(player: ServerPlayer, option: Identifier) {
        this.votes[player.uuid] = option
    }

    fun voteOf(player: ServerPlayer): Identifier? = this.votes[player.uuid]

    fun rescind(player: ServerPlayer): Boolean {
        return this.votes.remove(player.uuid) != null
    }

    fun votes(): Map<Identifier, Int> {
        val votes = linkedMapOf<Identifier, Int>()
        for (vote in this.votes.values) {
            votes.computeIfPresent(vote) { _, count -> count + 1 }
        }
        return votes
    }

    fun clear() {
        this.votes.clear()
    }

    fun selected(random: RandomSource): Identifier? {
        val count = this.votes()
        val highest = count.values.maxOrNull() ?: 0
        if (highest == 0) return null
        val selected = count.entries.filter { it.value == highest }
        return selected[random.nextInt(selected.size)].key
    }

}