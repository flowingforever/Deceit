package io.github.flowingforever.deceit.minigame.decision

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.DeceitMinigameFactory
import io.github.flowingforever.deceit.minigame.decision.command.DeceitDecisionCommand
import io.github.flowingforever.deceit.minigame.decision.hud.DeceitDecisionCountdown
import io.github.flowingforever.deceit.minigame.decision.vote.DeceitMapVote
import io.github.flowingforever.deceit.module.DeceitModules
import kotlinx.coroutines.awaitCancellation
import net.casual.arcade.dimensions.level.CustomLevel
import net.casual.arcade.dimensions.utils.impl.VoidChunkGenerator
import net.casual.arcade.events.server.ServerTickEvent
import net.casual.arcade.events.server.player.PlayerTickEvent
import net.casual.arcade.events.server.player.PlayerVoidDamageEvent
import net.casual.arcade.events.utils.await
import net.casual.arcade.minigame.Minigame
import net.casual.arcade.minigame.annotation.Listener
import net.casual.arcade.minigame.events.MinigameAddNewPlayerEvent
import net.casual.arcade.minigame.events.MinigameAddPlayerEvent
import net.casual.arcade.minigame.events.MinigameCloseEvent
import net.casual.arcade.minigame.events.MinigameInitializeEvent
import net.casual.arcade.minigame.events.MinigameRemovePlayerEvent
import net.casual.arcade.minigame.managers.MinigameLevelManager
import net.casual.arcade.scheduler.GlobalTickedScheduler
import net.casual.arcade.utils.TimeUtils.Seconds
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.level.resetToDefault
import net.casual.arcade.utils.level.set
import net.casual.arcade.utils.math.location.Location
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.casual.arcade.utils.math.location.asTeleportTransition
import net.casual.arcade.utils.player.clearPlayerInventory
import net.casual.arcade.utils.player.clearTitle
import net.casual.arcade.utils.player.resetExperience
import net.casual.arcade.utils.player.resetHealth
import net.casual.arcade.utils.player.resetHunger
import net.casual.arcade.utils.player.sendActionBarMessage
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.dimension.BuiltinDimensionTypes
import net.minecraft.world.level.gamerules.GameRules
import java.util.*

class DeceitDecisionMinigame(
    server: MinecraftServer,
    uuid: UUID
): Minigame(server, uuid, ID, DeceitDecisionPhase.entries) {
    private var deceit: DeceitMinigame? = null

    val level: ServerLevel get() = this.levels.require(ID)

    val votes: DeceitMapVote = DeceitMapVote()
    val countdown: DeceitDecisionCountdown = DeceitDecisionCountdown(this)

    fun ready(player: ServerPlayer, ready: Boolean): Boolean {
        val changed = when {
            ready -> this.tags.add(player, READY)
            else -> this.tags.remove(player, READY)
        }
        this.checkAllReady()
        return changed
    }

    fun readyCount(): Int {
        return this.tags.getUUIDsFor(READY).size
    }

    fun ready(player: ServerPlayer): Boolean {
        return this.tags.has(player, READY)
    }

    fun clearReadyPlayers() {
        this.tags.clear(READY)
    }

    private fun checkAllReady() {
        if (!this.state.isAt(DeceitDecisionPhase.Starting)) return
        val playing = this.players.playing
        if (playing.isNotEmpty() && playing.all(this::ready)) {
            this.phases.set(DeceitDecisionPhase.Playing)
        }
    }

    fun spawn(player: ServerPlayer): LocationWithLevel<ServerLevel>? {
        return this.levels.spawn.get(player)
    }

    fun teleport(player: ServerPlayer) {
        player.teleportTo(spawn(player)!!)
    }

    fun initDeceitMinigame(deceit: DeceitMinigame) {
        deceit.scopes.root.register<MinigameCloseEvent> { this.returnToDecision(deceit) }

        var emptyTicks = 0
        deceit.scopes.root.register<ServerTickEvent> {
            if (deceit.players.onlinePlayerCount == 0) {
                emptyTicks++
                if (emptyTicks > 10.Seconds.ticks) {
                    deceit.close()
                }
            } else {
                emptyTicks = 0
            }
        }
    }

    private fun returnToDecision(deceit: DeceitMinigame) {
        if (this.closed) {
            return
        }
        if (this.deceit === deceit) {
            this.deceit = null
            this.phases.set(DeceitDecisionPhase.Waiting)
        }
        deceit.players.transferTo(this)
    }

    private fun createDeceit(random: Boolean = true): DeceitMinigame? {
        if (this.players.onlinePlayerCount == 0) return null

        val modules = if (random) DeceitModules.get(DeceitMinigameFactory.DEFAULT_MAP) ?: return null
        else DeceitModules.get(votes.selected(this.level.random)!!) ?: return null

        return DeceitMinigame(
            this.server,
            UUID.randomUUID(),
            modules
        )
    }

    @Listener
    private fun init(event: MinigameInitializeEvent) {
        this.initLevel()
        this.initPhases()

        this.levels.spawn = MinigameLevelManager.SpawnLocation.global(
            LocationWithLevel(
                Location(0.0, 11.0, 0.0, 0f, 0f),
                this.level
            )
        )

        this.commands.register(DeceitDecisionCommand(this))

        this.settings.pauseOnServerStop = false
        this.settings.canPvp.set(false)
        this.settings.canGetHungry.set(false)
        this.settings.canTakeDamage.set(false)
        this.settings.canBreakBlocks.set(false)
        this.settings.canPlaceBlocks.set(false)
        this.settings.canDropItems.set(false)
        this.settings.canPickupItems.set(false)
        this.settings.canInteractAll = false
    }

    @Listener
    private fun handleAddPlayer(event: MinigameAddNewPlayerEvent) {
        val player = event.player

        player.resetHealth()
        player.resetHunger()
        player.resetExperience()
        player.removeAllEffects()

        teleport(player)
    }

    @Listener
    private fun handleAddPlayer(event: MinigameAddPlayerEvent) {
        val player = event.player

        val deceit = this.deceit
        if (deceit != null) {
            GlobalTickedScheduler.Server.later {
                deceit.players.add(player)
            }
            return
        }

        player.clearPlayerInventory()
        player.clearTitle()

        if (!this.players.isAdmin(player)) {
            player.setGameMode(GameType.ADVENTURE)
        }
    }

    @Listener
    private fun handleRemovePlayer(event: MinigameRemovePlayerEvent) {
        this.votes.rescind(event.player)

        if (this.state.isAt(DeceitDecisionPhase.Playing)) return

        if (this.players.onlinePlayerCount == 0) {
            this.phases.set(DeceitDecisionPhase.Waiting)
            return
        }

        this.checkAllReady()
    }

    @Listener
    private fun handleVoidDamage(event: PlayerVoidDamageEvent) {
        val player = event.player
        teleport(player)
        event.cancel()
    }

    @Listener
    private fun handlePlayerTick(event: PlayerTickEvent) {
        val player = event.player
        val ready = ready(player)
        val icon = if (ready) "✔" else "❌"
        val key = if (ready) "deceit.voting.ready" else "deceit.voting.not_ready"
        val color = if (ready) 0x74ff5e else 0xff4b33
        player.sendActionBarMessage(Component.translatable(key, Component.literal(icon)).withColor(color))
    }

    private fun initLevel() {
        val level = this.levels.create(ID) {
            randomDimensionKey()
            dimensionType(BuiltinDimensionTypes.OVERWORLD)
            chunkGenerator(VoidChunkGenerator(server))
            defaultLevelProperties()
            viewDistance(16)
            gameRules {
                resetToDefault()
                set(GameRules.KEEP_INVENTORY, true)
                set(GameRules.SPAWN_MOBS, false)
                set(GameRules.MOB_DROPS, false)
                set(GameRules.BLOCK_DROPS, false)
                set(GameRules.ENTITY_DROPS, false)
                set(GameRules.FALL_DAMAGE, false)
                set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0)
                set(GameRules.RANDOM_TICK_SPEED, 0)
                set(GameRules.ADVANCE_WEATHER, false)
                set(GameRules.LOCATOR_BAR, false)
            }
            clockState(paused = true, totalTicks = 6000)
        }

        /*
         * hopefully making changes to the world while it's in this state works??
         * Okay it does :3
         */
        for (x in -5..4) {
            for (z in -5..4) {
                level.setBlock(
                    BlockPos(x, 10, z),
                    Blocks.GRASS_BLOCK.defaultBlockState(),
                    Block.UPDATE_ALL
                )
            }
        }

        level.worldBorder.size = 10.0
    }

    private fun initPhases() {
        this.phases.coroutines[DeceitDecisionPhase.Waiting] = this::waitingLogic
        this.phases.coroutines[DeceitDecisionPhase.Starting] = this::startingLogic
        this.phases.coroutines[DeceitDecisionPhase.Playing] = this::playingLogic
    }

    private suspend fun waitingLogic() {
        this.votes.clear()
        this.clearReadyPlayers()

        while (this.players.onlinePlayerCount == 0) {
            this.events.await<MinigameAddPlayerEvent>()
        }
    }

    private suspend fun startingLogic() {
        try {
            this.countdown.transition(players = this.players::all)
        } finally {
            this.countdown.afterTransition(this.players.all)
        }
    }

    private suspend fun playingLogic() {
        val deceit = this.createDeceit()
        if (deceit == null) {
            this.phases.set(DeceitDecisionPhase.Waiting)
            return
        }

        this.initDeceitMinigame(deceit)

        this.deceit = deceit
        this.players.transferTo(deceit)
        deceit.start()

        awaitCancellation()
    }

    companion object {
        val ID: Identifier = Deceit.id("decision")

        private val READY = Deceit.id("ready")
    }

}