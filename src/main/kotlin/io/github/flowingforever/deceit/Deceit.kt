package io.github.flowingforever.deceit

import io.github.flowingforever.deceit.ability.AbilityManager
import io.github.flowingforever.deceit.command.ConfigCommand
import io.github.flowingforever.deceit.config.DeceitConfig
import io.github.flowingforever.deceit.minigame.DeceitMinigameFactory
import io.github.flowingforever.deceit.minigame.decision.DeceitDecisionMinigameFactory
import io.github.flowingforever.deceit.modifier.ModifierManager
import io.github.flowingforever.deceit.module.DeceitModules
import io.github.flowingforever.deceit.role.RoleManager
import io.github.flowingforever.deceit.util.FormattingUtil
import net.casual.arcade.commands.register
import net.casual.arcade.events.GlobalEventHandler
import net.casual.arcade.events.server.ServerRegisterCommandEvent
import net.casual.arcade.events.utils.register
import net.casual.arcade.minigame.utils.MinigameRegistries
import net.casual.arcade.utils.serialization.codec.CodecProvider.Companion.register
import net.fabricmc.api.ModInitializer
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object Deceit : ModInitializer {
    const val MOD_ID: String = "deceit"

    val container = FabricLoader.getInstance().getModContainer(MOD_ID).get()

    val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

    lateinit var config: DeceitConfig
        private set
    lateinit var roleManager: RoleManager
        private set
    lateinit var abilityManager: AbilityManager
        private set
    lateinit var modifierManager: ModifierManager
        private set

    override fun onInitialize() {
        FormattingUtil.register()
        config = DeceitConfig("config.json")

        roleManager = RoleManager().also { it.registerAll() }
        abilityManager = AbilityManager().also { it.registerAll() }
        modifierManager = ModifierManager().also { it.registerAll() }

        DeceitModules.registerAll()

        DeceitDecisionMinigameFactory.register(MinigameRegistries.MINIGAME_FACTORY)
        DeceitMinigameFactory.register(MinigameRegistries.MINIGAME_FACTORY)

        GlobalEventHandler.Server.register<ServerRegisterCommandEvent> { event ->
            event.register(ConfigCommand)
        }
    }

    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)
}
