package io.github.flowingforever.deceit.role

import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.role.definitions.innocent.*
import io.github.flowingforever.deceit.role.definitions.neutral.FiendRole
import io.github.flowingforever.deceit.role.definitions.neutral.InverseRole
import io.github.flowingforever.deceit.role.definitions.neutral.JesterRole
import io.github.flowingforever.deceit.role.definitions.neutral.PyromaniacRole
import io.github.flowingforever.deceit.role.definitions.traitor.NecromancerRole
import io.github.flowingforever.deceit.role.definitions.traitor.SwooperRole
import io.github.flowingforever.deceit.role.definitions.traitor.TraitorRole
import io.github.flowingforever.deceit.role.definitions.traitor.UnderlingRole
import java.util.concurrent.ConcurrentHashMap

class RoleManager {

    val registry: MutableMap<String, Role> = ConcurrentHashMap(16)

    fun registerAll() {
        // neutral
        register(JesterRole())
        register(FiendRole())
        register(InverseRole())
        register(PyromaniacRole())

        // traitor
        register(TraitorRole())
        register(UnderlingRole())
        register(NecromancerRole())
        register(SwooperRole())

        // innocent
        register(InnocentRole())
        register(SheriffRole())
        register(DoctorRole())
        register(ForensicRole())
        register(SeerRole())
        register(AltruistRole())
        register(SwapperRole())
        register(MysticRole())
    }

    fun registerEvents(minigame: DeceitMinigame) {
        for (role in registry.values) {
            role.registerEvents(minigame)
        }
    }

    fun <R : Role> register(role: R): R {
        registry[role.id] = role
        return role
    }

    fun reloadRegistry() {
        registry.clear()
        registerAll()
    }

    fun getRole(id: String): Role? = registry[id]

    fun getRoles(): Collection<Role> = registry.values

    fun getRoles(faction: Faction): List<Role> =
        getRoles().filter { it.isEnabled() && it.faction == faction }

    fun getLimitedRoles(): List<Role> =
        getRoles().filter { it.isEnabled() && it.needsSelection() }

    fun getLimitedRoles(faction: Faction): List<Role> =
        getRoles().filter { it.isEnabled() && it.faction == faction && it.needsSelection() }

    fun getUnlimitedRoles(): List<Role> =
        getRoles().filter { it.isEnabled() && !it.needsSelection() }

    fun getUnlimitedRoles(faction: Faction): List<Role> =
        getRoles().filter { it.isEnabled() && it.faction == faction && !it.needsSelection() }
}
