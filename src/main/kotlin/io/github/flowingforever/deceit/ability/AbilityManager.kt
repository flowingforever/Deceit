package io.github.flowingforever.deceit.ability

import io.github.flowingforever.deceit.ability.definitions.innocent.*
import io.github.flowingforever.deceit.ability.definitions.neutral.DouseAbility
import io.github.flowingforever.deceit.ability.definitions.neutral.FakeDaggerAbility
import io.github.flowingforever.deceit.ability.definitions.traitor.*
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import java.util.concurrent.ConcurrentHashMap

class AbilityManager {

    val registry: MutableMap<String, Ability> = ConcurrentHashMap()

    fun registerAll() {
        // traitor
        register(CreepanadeAbility())
        register(ExplosiveAbility())
        register(TrackerAbility())
        register(BackstabAbility())
        register(FakeHealthKitAbility())
        register(TorchAbility())
        register(TeleporterAbility())
        register(RevivalAbility())
        register(SwoopAbility())
        register(MuzzleAbility())

        // neutral
        register(FakeDaggerAbility())
        register(DouseAbility())

        // innocent
        register(SheriffCapAbility())
        register(ScannerAbility())
        register(HealthKitAbility())
        register(ScalpelAbility())
        register(SwapperAbility())
    }

    fun registerEvents(minigame: DeceitMinigame) {
        for (ability in registry.values) {
            ability.registerEvents(minigame)
        }
    }

    fun reloadRegistry() {
        registry.clear()
        registerAll()
    }

    fun <T : Ability> register(ability: T): T {
        registry[ability.id] = ability
        return ability
    }

    fun getAbility(id: String): Ability? = registry[id]
}
