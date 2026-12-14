package io.github.flowingforever.deceit.module

import io.github.flowingforever.deceit.Deceit
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectSet
import net.casual.arcade.events.GlobalEventHandler
import net.casual.arcade.events.server.ServerStartEvent
import net.casual.arcade.events.utils.register
import net.casual.arcade.minigame.data.MinigameDataProvider.Companion.register
import net.casual.arcade.minigame.data.MinigameDataSet
import net.casual.arcade.minigame.utils.MinigameRegistries
import net.casual.arcade.utils.file.ReadableArchive
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

object DeceitModules {

    private val builtin: Path = Deceit.container.findPath("data/deceit/maps").get()
    private val custom: Path = FabricLoader.getInstance().configDir
        .resolve(Deceit.MOD_ID)
        .resolve("maps")

    private val modules = Object2ObjectLinkedOpenHashMap<Identifier, MinigameDataSet>()

    fun registerAll() {
        // data modules
        DeceitMapData.register(MinigameRegistries.MINIGAME_DATA_PROVIDER)

        // actual registration
        GlobalEventHandler.Server.register<ServerStartEvent>(::onServerStart)
    }

    fun get(id: Identifier): MinigameDataSet? = this.modules[id]

    fun getData(id: Identifier): DeceitMapData? = this.modules[id]?.get(DeceitMapData.type)

    fun allData(): List<DeceitMapData> = this.modules.values.mapNotNull { it.get(DeceitMapData.type) }

    fun ids(): ObjectSet<Identifier> = this.modules.keys

    fun reload(server: MinecraftServer) {
        for (module in this.modules.values) {
            try {
                module.close()
            } catch (_: Exception) {
            }
        }
        this.modules.clear()

        try {
            Files.createDirectories(this.custom)
        } catch (e: Exception) {
            Deceit.LOGGER.warn("Failed to create custom maps directory {}: {}", this.custom, e.message)
        }

        loadFromDirectory(this.builtin, server)
        loadFromDirectory(this.custom, server)
    }

    private fun onServerStart(event: ServerStartEvent) {
        reload(event.server)
    }

    private fun loadFromDirectory(dir: Path, server: MinecraftServer) {
        if (!Files.isDirectory(dir)) return
        val entries = dir.listDirectoryEntries()
            .filter { it.name != ".DS_Store" }
            .filter { it.isDirectory() || it.extension.equals("zip", ignoreCase = true) }

        for (path in entries) {
            try {
                val archive = ReadableArchive.from(path)
                val module = MinigameDataSet.from(archive, server)
                val data = module.get(DeceitMapData.type)
                if (data == null) {
                    module.close()
                    Deceit.LOGGER.warn("Missing deceit_map_data.json at {}, map skipped. ", path)
                    continue
                }
                this.modules.put(data.id, module)?.close()
            } catch (e: Exception) {
                Deceit.LOGGER.warn("Failed to load Deceit map from {}: {}", path, e.message)
            }
        }
    }
}
