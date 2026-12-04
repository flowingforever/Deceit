package io.github.flowingforever.deceit.minigame

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.module.DeceitMapData
import net.casual.arcade.dimensions.utils.impl.VoidChunkGenerator
import net.casual.arcade.minigame.Minigame
import net.casual.arcade.minigame.annotation.Listener
import net.casual.arcade.minigame.data.MinigameDataSet
import net.casual.arcade.minigame.data.impl.MinigameWorldData
import net.casual.arcade.minigame.events.MinigameInitializeEvent
import net.casual.arcade.minigame.events.MinigameSetPlayingEvent
import net.casual.arcade.minigame.managers.MinigameLevelManager
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.level.set
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.dimension.BuiltinDimensionTypes
import net.minecraft.world.level.gamerules.GameRules
import java.util.UUID

class DeceitMinigame(
    server: MinecraftServer,
    uuid: UUID,
    val data: MinigameDataSet
): Minigame(server, uuid, ID, DeceitPhase.entries) {

    private val mapData: DeceitMapData = this.data.require(DeceitMapData.type)

    val level: ServerLevel get() = this.levels.require(ID)

    private fun spawn(): LocationWithLevel<ServerLevel> = mapData.spawn.with(this.level)

    @Listener
    private fun handleSetPlaying(event: MinigameSetPlayingEvent) {
        val player = event.player

        player.teleportTo(spawn())
    }

    @Listener
    private fun init(event: MinigameInitializeEvent) {
        this.initLevel()
        this.initPhases()

        this.levels.spawn = MinigameLevelManager.SpawnLocation.global(mapData.spawn.with(level))

        this.settings.tickFreezeOnPause.set(true)
        this.settings.canGetHungry.set(false)
        this.settings.canPvp.set(false)
        this.settings.canDropItems.set(false)
        this.settings.canPickupItems.set(false)
        this.settings.isChatGlobal = false
        this.levels.setGameRules {
            set(GameRules.KEEP_INVENTORY, true)
            set(GameRules.SPAWN_MOBS, false)
            set(GameRules.RANDOM_TICK_SPEED, 0)
            set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0)
            set(GameRules.ADVANCE_TIME, false)
            set(GameRules.ADVANCE_WEATHER, false)
            set(GameRules.LOCATOR_BAR, false)
            set(GameRules.REDUCED_DEBUG_INFO, true)
            set(GameRules.COMMAND_BLOCKS_WORK, true)
            set(GameRules.COMMAND_BLOCK_OUTPUT, false)
        }
    }

    private fun initLevel() {
        this.levels.create(ID) {
            randomDimensionKey()
            spoofedDimensionKey(mapData.id)
            dimensionType(BuiltinDimensionTypes.OVERWORLD)
            chunkGenerator(VoidChunkGenerator(server))
        }

        this.data.require(MinigameWorldData.type).extract(this.server, this.level.dimension())
    }

    private fun initPhases() {
        this.phases.coroutines[DeceitPhase.EXPLORATION] = this::explorationLogic
        this.phases.coroutines[DeceitPhase.PLAYING] = this::playingLogic
        this.phases.coroutines[DeceitPhase.ENDING] = this::endingLogic
        this.phases.coroutines[DeceitPhase.FINISH] = this::finishLogic
    }

    /*
     * Grace period where people just run around and explore
     * Roles are revealed in this phase, though they cannot access the shop nor attack anyone
     */
    private suspend fun explorationLogic() {

    }

    /*
     * The actual playing period where people may die
     * a tick loop will be under this period for
     *  - checking for a winner
     *  - ticking numerous clocks (fiend, cooldowns, bell handouts, time until game ends)
     */
    private suspend fun playingLogic() {

    }

    /*
     * Period where the winners are broadcasted, and they may celebrate in their victory for some moments
     */
    private suspend fun endingLogic() {

    }

    /*
     * Clean up the game and move players back into the decision area
     */
    private suspend fun finishLogic() {

    }

    companion object {
        val ID: Identifier = Deceit.id("murder")
    }

}