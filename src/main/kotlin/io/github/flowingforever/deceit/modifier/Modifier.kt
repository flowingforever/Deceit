package io.github.flowingforever.deceit.modifier

import io.github.flowingforever.deceit.config.DeceitConfig
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.GameValues
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer

abstract class Modifier(val id: String) {

    val config: DeceitConfig = DeceitConfig("modifiers/$id.json")

    fun isEnabled(): Boolean = config.getBoolean("enabled", true)

    open fun registerEvents(minigame: DeceitMinigame) {}

    abstract fun init(minigame: DeceitMinigame, players: List<ServerPlayer>, level: ServerLevel, values: GameValues)

    abstract fun tick(minigame: DeceitMinigame, players: List<ServerPlayer>, level: ServerLevel, values: GameValues)

    fun reload() = config.reload()
    fun reset() = config.reset()
    fun save() = config.save()
}
