package io.github.flowingforever.deceit

import io.github.flowingforever.deceit.minigame.DeceitMinigameFactory
import io.github.flowingforever.deceit.minigame.decision.DeceitDecisionMinigameFactory
import io.github.flowingforever.deceit.module.DeceitModules
import net.casual.arcade.minigame.utils.MinigameRegistries
import net.casual.arcade.utils.serialization.codec.CodecProvider.Companion.register
import net.fabricmc.api.ModInitializer
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory

object Deceit : ModInitializer {
	const val MOD_ID: String = "deceit"

    val container = FabricLoader.getInstance().getModContainer(MOD_ID).get()

	private val LOGGER = LoggerFactory.getLogger(MOD_ID)

	override fun onInitialize() {
        DeceitModules.registerAll()

        DeceitDecisionMinigameFactory.register(MinigameRegistries.MINIGAME_FACTORY)
        DeceitMinigameFactory.register(MinigameRegistries.MINIGAME_FACTORY)
	}

	fun id(path: String): Identifier
		= Identifier.fromNamespaceAndPath(MOD_ID, path)
}
