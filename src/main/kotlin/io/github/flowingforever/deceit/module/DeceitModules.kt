package io.github.flowingforever.deceit.module

import io.github.flowingforever.deceit.Deceit
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectSet
import net.casual.arcade.events.GlobalEventHandler
import net.casual.arcade.events.server.ServerStartEvent
import net.casual.arcade.events.utils.register
import net.casual.arcade.minigame.data.MinigameDataProvider.Companion.register
import net.casual.arcade.minigame.data.MinigameDataSet
import net.casual.arcade.minigame.utils.MinigameRegistries
import net.casual.arcade.utils.file.ReadableArchive
import net.minecraft.resources.Identifier
import java.nio.file.Path
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

object DeceitModules {

    private val builtin = Deceit.container.findPath("data/deceit/maps").get()

    private val modules = Object2ObjectOpenHashMap<Identifier, MinigameDataSet>()

    fun registerAll() {
        // data modules
        DeceitMapData.register(MinigameRegistries.MINIGAME_DATA_PROVIDER)

        // actual registration
        GlobalEventHandler.Server.register<ServerStartEvent>(::onServerStart)
    }

    fun get(id: Identifier): MinigameDataSet? {
        return this.modules[id]
    }

    fun ids(): ObjectSet<Identifier> = this.modules.keys

    private fun onServerStart(event: ServerStartEvent) {
        for (path in this.paths()) {
            val archive = ReadableArchive.from(path)
            val module = MinigameDataSet.from(archive, event.server)
            val data = module.get(DeceitMapData.type)
            if (data == null) {
                module.close()
                continue
            }
            this.modules[data.id] = module
        }
    }

    private fun paths(): List<Path> = this.builtin.listDirectoryEntries().filter { it.name != ".DS_Store" }

}