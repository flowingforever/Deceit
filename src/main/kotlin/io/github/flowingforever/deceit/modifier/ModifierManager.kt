package io.github.flowingforever.deceit.modifier

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.modifier.definitions.LoversModifier
import java.util.concurrent.ConcurrentHashMap

class ModifierManager {

    val registry: MutableMap<String, Modifier> = ConcurrentHashMap()

    fun registerAll() {
        register(LoversModifier())
    }

    fun registerEvents(minigame: DeceitMinigame) {
        for (modifier in registry.values) {
            modifier.registerEvents(minigame)
        }
    }

    fun <M : Modifier> register(modifier: M): M {
        registry[modifier.id] = modifier
        return modifier
    }

    fun reloadRegistry() {
        registry.clear()
        registerAll()
    }

    fun getModifier(id: String): Modifier? = registry[id]

    fun getModifiers(): Collection<Modifier> = registry.values.filter { it.isEnabled() }
}
