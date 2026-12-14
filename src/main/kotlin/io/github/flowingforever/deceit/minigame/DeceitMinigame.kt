package io.github.flowingforever.deceit.minigame

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.command.TeamChatCommand
import io.github.flowingforever.deceit.condition.HudCondition
import io.github.flowingforever.deceit.condition.HudManager
import io.github.flowingforever.deceit.event.MurderEndEvent
import io.github.flowingforever.deceit.event.MurderInitEvent
import io.github.flowingforever.deceit.event.MurderTickEvent
import io.github.flowingforever.deceit.listener.AbilityListener
import io.github.flowingforever.deceit.listener.CorpseListener
import io.github.flowingforever.deceit.listener.PreventionListener
import io.github.flowingforever.deceit.listener.ShopListener
import io.github.flowingforever.deceit.modifier.Modifier
import io.github.flowingforever.deceit.module.DeceitMapData
import io.github.flowingforever.deceit.role.Faction
import io.github.flowingforever.deceit.role.Role
import io.github.flowingforever.deceit.util.*
import net.casual.arcade.dimensions.utils.impl.VoidChunkGenerator
import net.casual.arcade.events.GlobalEventHandler
import net.casual.arcade.minigame.Minigame
import net.casual.arcade.minigame.annotation.Listener
import net.casual.arcade.minigame.data.MinigameDataSet
import net.casual.arcade.minigame.data.impl.MinigameWorldData
import net.casual.arcade.minigame.events.MinigameInitializeEvent
import net.casual.arcade.minigame.events.MinigameSetPlayingEvent
import net.casual.arcade.minigame.managers.MinigameLevelManager
import net.casual.arcade.nametags.Nametag
import net.casual.arcade.observer.Observer
import net.casual.arcade.observer.PlayerObserver
import net.casual.arcade.utils.TimeUtils.Seconds
import net.casual.arcade.utils.TimeUtils.Ticks
import net.casual.arcade.utils.coroutine.delay
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.level.set
import net.casual.arcade.utils.math.location.LocationWithLevel
import net.casual.arcade.utils.player.sendSound
import net.casual.arcade.utils.player.sendTitle
import net.casual.arcade.utils.player.setTitleAnimation
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.dimension.BuiltinDimensionTypes
import net.minecraft.world.level.gamerules.GameRules
import java.util.*
import java.util.concurrent.ThreadLocalRandom
import kotlin.math.floor

class DeceitMinigame(
    server: MinecraftServer,
    uuid: UUID,
    val data: MinigameDataSet
) : Minigame(server, uuid, ID, DeceitPhase.entries) {

    val mapData: DeceitMapData = this.data.require(DeceitMapData.type)

    val level: ServerLevel get() = this.levels.require(ID)

    val values: GameValues = GameValues()

    val hud: HudManager = HudManager()

    fun spawn(): LocationWithLevel<ServerLevel> = mapData.spawn.with(this.level)

    @Listener
    private fun handleSetPlaying(event: MinigameSetPlayingEvent) {
        val player = event.player
        player.teleportTo(spawn())
    }

    @Listener
    private fun init(event: MinigameInitializeEvent) {
        this.initLevel()
        this.initPhases()
        this.initNametags()

        this.levels.spawn = MinigameLevelManager.SpawnLocation.global(mapData.spawn.with(level))

        // minigame scope listeners
        AbilityListener.register(this)
        CorpseListener.register(this)
        PreventionListener.register(this)
        ShopListener.register(this)
        Deceit.roleManager.registerEvents(this)
        Deceit.abilityManager.registerEvents(this)
        Deceit.modifierManager.registerEvents(this)

        // team chat commands
        this.commands.register(TeamChatCommand(this, "teamchat"))
        this.commands.register(TeamChatCommand(this, "tc"))
        this.commands.register(TeamChatCommand(this, "tchat"))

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
            set(GameRules.FALL_DAMAGE, true)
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

    private fun initNametags() {
        // role tags
        this.visuals.addNametag(object : Nametag {
            override fun getComponent(observee: Entity): Component {
                val target = observee as? ServerPlayer ?: return Component.empty()
                val role = RoleUtil.getRole(target, values) ?: return Component.empty()
                val color = role.getMiniMessageColor()
                return FormattingUtil.parse("${role.getPrefix()} <$color>${role.getName()}</$color>")
            }

            override fun isObservable(observee: Entity, observer: Observer): Boolean {
                val target = observee as? ServerPlayer ?: return false
                val viewer = (observer as? PlayerObserver)?.player ?: return false
                if (RoleUtil.getRole(target, values) == null) return false
                return RoleUtil.canSeeTeam(viewer, target, values)
                        || values.getValue("revealed_${target.uuid}", false)
            }
        })

        // doused tag
        this.visuals.addNametag(object : Nametag {
            override fun getComponent(observee: Entity): Component {
                return FormattingUtil.parse("<#ff5b42>\uD83E\uDEA3</#ff5b42>")
            }

            override fun isObservable(observee: Entity, observer: Observer): Boolean {
                val target = observee as? ServerPlayer ?: return false
                val viewer = (observer as? PlayerObserver)?.player ?: return false
                return values.getValue("doused_${target.uuid}", false)
                        && RoleUtil.canSeeDousedPlayers(viewer, values)
            }
        })

        // lover tag
        this.visuals.addNametag(object : Nametag {
            override fun getComponent(observee: Entity): Component {
                val lovers = Deceit.modifierManager.getModifier("lovers") as? MurderWinner
                return if (lovers != null) FormattingUtil.parse(lovers.getPrefix()) else Component.empty()
            }

            override fun isObservable(observee: Entity, observer: Observer): Boolean {
                val target = observee as? ServerPlayer ?: return false
                val viewer = (observer as? PlayerObserver)?.player ?: return false
                return values.getValue<UUID>("lovers_${target.uuid}") == viewer.uuid
            }
        })
    }

    /*
     * Grace period where people just run around and explore
     * Roles are revealed in this phase, though they cannot access the shop nor attack anyone
     */
    private suspend fun explorationLogic() {
        this.settings.canPvp.set(false)

        val playing = this.players.playing.toList()
        val spawnLoc = this.spawn()
        handleRoleSelection(spawnLoc, playing)

        // role announcements
        for (player in playing) {
            val role = RoleUtil.getRole(player, values) ?: continue
            this.scheduler.schedule(60.Ticks) {
                if (this.closed) return@schedule
                val sound = role.getAnnouncementSound()
                val color = role.getMiniMessageColor()
                player.sendTitle(
                    FormattingUtil.parse("<gray><< ${role.getPrefix()} >></gray>"),
                    FormattingUtil.parse("<$color>${role.getAnnouncement()}</$color>")
                )
                val soundEvent = BuiltInRegistries.SOUND_EVENT.getOptional(sound.id)
                    .orElse(SoundEvents.NOTE_BLOCK_BELL.value())
                player.sendSound(soundEvent, source = SoundSource.PLAYERS, volume = sound.volume, pitch = sound.pitch)
            }

            var delayTicks = 120
            for (text in role.getDescription()) {
                val scheduledDelay = delayTicks
                this.scheduler.schedule(scheduledDelay.Ticks) {
                    if (this.closed) return@schedule
                    player.setTitleAnimation(0.Ticks, 65.Ticks, 20.Ticks)
                    player.sendTitle(
                        FormattingUtil.parse("<gray><< ${role.getPrefix()} >></gray>"),
                        FormattingUtil.parse("<gray>$text</gray>")
                    )
                    player.sendSound(SoundEvents.NOTE_BLOCK_BIT.value(), source = SoundSource.PLAYERS, volume = 1.0f, pitch = 1.0f)
                }
                delayTicks += 60
            }
        }

        // Timers
        val initialTime = mapData.initialTime.toLong()
        val handout = mapData.bellHandoutTime.toLong()
        val explorationTime = mapData.explorationPhaseTime.toLong()

        values.setValue("tick", 0L)
        values.setValue("time_limit", initialTime)
        values.setValue("bell_handout", handout)
        values.setValue("initial_bell_handout", handout)
        values.setValue("bell_handout_count", 0)
        values.setValue("intermission_phase", explorationTime)

        hud.getOrCreateWorld("murder_time_limit") {
            object : HudCondition {
                override val isAvailable: Boolean = true
                override fun getHud(): String {
                    val duration = values.getValue("time_limit", initialTime) - values.getValue("tick", 0L)
                    return "<red>\uD83D\uDDE1 <b>${TimeUtil.ticksIntoReadableFormat(duration)}</b></red>"
                }

                override fun shouldShow(viewer: ServerPlayer): Boolean {
                    return (RoleUtil.isEvil(viewer, values) || !RoleUtil.isAlive(viewer)) && values.getValue("intermission_phase", 0L) < 0L
                }
            }
        }

        hud.getOrCreateWorld("murder_bell_handout") {
            object : HudCondition {
                override val isAvailable: Boolean = true
                override fun getHud(): String {
                    val duration = values.getValue("bell_handout", handout) - values.getValue("tick", 0L)
                    return "<yellow>\uD83D\uDD14 <b>${TimeUtil.ticksIntoReadableFormat(duration)}</b></yellow>"
                }

                override fun shouldShow(viewer: ServerPlayer): Boolean {
                    return values.getValue("intermission_phase", 0L) < 0L
                }
            }
        }

        hud.getOrCreateWorld("murder_intermission") {
            object : HudCondition {
                override val isAvailable: Boolean = true
                override fun getHud(): String {
                    val duration = values.getValue("intermission_phase", explorationTime)
                    return "<dark_gray>Intermission: <b>${TimeUtil.ticksIntoReadableFormat(duration)}</b></dark_gray>"
                }

                override fun shouldShow(viewer: ServerPlayer): Boolean {
                    return values.getValue("intermission_phase", 0L) > 0L
                }
            }
        }

        selectModifiersAndApply(playing)
        GlobalEventHandler.Server.broadcast(MurderInitEvent(this, playing, this.level))

        while (!this.closed && values.getValue("intermission_phase", 0L) > 0L) {
            values.setValue("intermission_phase", values.getValue("intermission_phase", 0L) - 1L)
            hud.tickAndRender(this.players.all)
            delay(1.Ticks)
        }
    }

    /*
     * The actual playing period where people may die
     */
    private suspend fun playingLogic() {
        this.settings.canPvp.set(true)

        while (!this.closed) {
            val allPlayers = this.players.all.toList()

            val winners = ArrayList<MurderWinner>()
            winners.addAll(getPotentialWinningModifiers(allPlayers))
            winners.addAll(getPotentialWinningRoles(allPlayers))

            if (winners.any { it.winningEndsGames() }) {
                return
            }

            val modifiers = values.getValue<List<Modifier>>("modifiers").orEmpty()
            for (modifier in modifiers) {
                modifier.tick(this, allPlayers, this.level, values)
            }

            val currentTick = values.getValue("tick", 0L)
            if (values.getValue("bell_handout", 2400L) <= currentTick) {
                for (player in allPlayers) {
                    val msg = FormattingUtil.translate("deceit.game.bell_handout", FormattingUtil.unparsed("amount", 2))
                    player.sendSystemMessage(msg)
                    GameFunctions.payout(player, values)
                }
                val initialHandout = values.getValue("initial_bell_handout", 2400L)
                val count = values.getValue("bell_handout_count", 0)
                values.setValue("bell_handout", initialHandout * (count + 2L))
                values.setValue("bell_handout_count", count + 1)
            }

            if (values.getValue("time_limit", 4800L) <= currentTick) {
                return
            }

            GlobalEventHandler.Server.broadcast(MurderTickEvent(this, allPlayers, this.level))
            hud.tickAndRender(allPlayers)

            values.setValue("tick", currentTick + 1L)
            delay(1.Ticks)
        }
    }

    /*
     * Period where the winners are broadcasted, and they may celebrate in their victory for some moments
     */
    private suspend fun endingLogic() {
        this.settings.canPvp.set(false)

        val allPlayers = this.players.all.toList()
        val winningModifiers = getPotentialWinningModifiers(allPlayers)
        val winningRoles = getPotentialWinningRoles(allPlayers)
        val winners = ArrayList<MurderWinner>(winningModifiers)

        // Only one...
        if (winningModifiers.any { it.winningEndsGames() }) {
            winners.addAll(winningRoles.filter { !it.winningEndsGames() })
        } else {
            winners.addAll(winningRoles)
        }

        val title = StringBuilder("<gray><< ")
        val subtitle = StringBuilder()

        for (winner in winners) {
            if (title.toString() != "<gray><< ") {
                title.append(" + ")
            }
            title.append(winner.getPrefix())

            if (subtitle.isNotEmpty()) {
                subtitle.append(" + ")
            }
            val color = winner.getMiniMessageColor()
            subtitle.append("<$color>${winner.getName()}s</$color>")
        }

        if (title.toString() == "<gray><< ") {
            title.append("<gray>?</gray>")
        }
        title.append(" >></gray>")

        if (subtitle.isEmpty()) {
            subtitle.append("No one")
        }
        subtitle.append(" won!")

        val titleComponent = FormattingUtil.parse(title.toString())
        val subtitleComponent = FormattingUtil.parse(subtitle.toString())

        for (player in allPlayers) {
            player.sendTitle(titleComponent, subtitleComponent)
            player.setGlowingTag(false)
            GlowUtil.removeGlowOfPlayerToWorld(this.level, player)
        }

        GlobalEventHandler.Server.broadcast(MurderEndEvent(this, allPlayers, this.level))

        delay(5.Seconds)
    }

    /*
     * Clean up the game and move players back into the decision area
     */
    private suspend fun finishLogic() {
        hud.clear()
        values.clear()
        this.close()
    }

    /*
     * selection helpers
     */

    private fun handleRoleSelection(spawn: LocationWithLevel<ServerLevel>, players: List<ServerPlayer>) {
        val innocents = players.shuffled().toMutableList()

        val hunterCount = getAmountForFaction(players, Faction.TRAITOR)
        val neutralCount = getAmountForFaction(players, Faction.NEUTRAL)

        val traitors = ArrayList<ServerPlayer>()
        repeat(hunterCount.coerceAtMost(innocents.size)) {
            traitors.add(innocents.removeLast())
        }
        selectRoles(traitors, spawn, Faction.TRAITOR)

        val neutrals = ArrayList<ServerPlayer>()
        repeat(neutralCount.coerceAtMost(innocents.size)) {
            neutrals.add(innocents.removeLast())
        }
        selectRoles(neutrals, spawn, Faction.NEUTRAL)
        selectRoles(innocents, spawn, Faction.INNOCENT)
    }

    private fun getAmountForFaction(players: List<ServerPlayer>, faction: Faction): Int {
        val key = "faction.${faction.name.lowercase()}"
        val percentage = Deceit.config.getDouble("$key.percentage", 11.7)
        val minimum = Deceit.config.getInt("$key.minimum", 0)
        return minOf(
            floor(((percentage / 100.0) * players.size) + minimum).toInt(),
            players.size
        )
    }

    private fun selectRoles(players: List<ServerPlayer>, spawn: LocationWithLevel<ServerLevel>, faction: Faction) {
        val manager = Deceit.roleManager
        val iterablePlayers = players.toMutableList()

        val limitedRoles = manager.getLimitedRoles(faction).shuffled()
        for (role in limitedRoles) {
            val count = getAmountOfRole(players, role)
            for (i in 0 until count) {
                if (iterablePlayers.isEmpty()) break
                GameFunctions.addPlayer(this, iterablePlayers.removeLast(), role, values, spawn)
            }
        }

        if (iterablePlayers.isNotEmpty()) {
            val unlimitedRoles = manager.getUnlimitedRoles(faction).shuffled()
            if (unlimitedRoles.isEmpty()) return
            var index = 0
            for (player in iterablePlayers) {
                if (index >= unlimitedRoles.size) index = 0
                GameFunctions.addPlayer(this, player, unlimitedRoles[index], values, spawn)
                index++
            }
        }
    }

    private fun getAmountOfRole(players: List<ServerPlayer>, role: Role): Int {
        return minOf(
            minOf(
                floor(((role.getSelectionPercentage() / 100.0) * players.size) + role.getMinimumCount()).toInt(),
                role.getMaximumCount()
            ),
            players.size
        )
    }

    private fun getPotentialWinningRoles(players: List<ServerPlayer>): List<Role> {
        val manager = Deceit.roleManager
        return manager.getRoles()
            .mapNotNull { manager.getRole(it.winsWith()) }
            .distinct()
            .filter { role ->
                players.any { p ->
                    val r = RoleUtil.getRole(p, values)
                    r != null && r.winsWith() == role.winsWith()
                }
            }
            .filter { it.hasWon(players, values) }
    }

    private fun getPotentialWinningModifiers(players: List<ServerPlayer>): List<MurderWinner> {
        val manager = Deceit.modifierManager
        return manager.getModifiers()
            .filterIsInstance<MurderWinner>()
            .filter { it.hasWon(players, values) }
            .distinct()
    }

    private fun selectModifiersAndApply(players: List<ServerPlayer>) {
        val potentialModifiers = Deceit.modifierManager.getModifiers().shuffled().toMutableList()
        val modChance = Deceit.config.getDouble("modifier-chance", 75.0)
        if (modChance <= 0.0) {
            values.setValue("modifiers", emptyList<Modifier>())
            return
        }
        var chance = (modChance / 100.0).coerceIn(0.0, 1.0)
        val initialChance = chance
        val modifiers = ArrayList<Modifier>()
        while (ThreadLocalRandom.current().nextFloat() < chance && potentialModifiers.isNotEmpty()) {
            val modifier = potentialModifiers.removeFirst()
            modifier.init(this, players, this.level, values)
            modifiers.add(modifier)
            chance *= initialChance
        }
        values.setValue("modifiers", modifiers)
    }

    companion object {
        val ID: Identifier = Deceit.id("murder")
    }
}
