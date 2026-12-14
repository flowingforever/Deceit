package io.github.flowingforever.deceit.role.definitions

import io.github.flowingforever.deceit.role.Faction
import io.github.flowingforever.deceit.role.Role

abstract class AbstractNeutralRole(id: String) : Role(id, Faction.NEUTRAL, true) {

    override fun winsWith(): String = id
}
