package io.github.flowingforever.deceit.role.definitions.traitor

import io.github.flowingforever.deceit.event.MurderPreEliminationEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.role.definitions.AbstractTraitorRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.RoleUtil

class UnderlingRole : AbstractTraitorRole("underling") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<MurderPreEliminationEvent> { event ->
            val values = minigame.values
            if (!RoleUtil.isTraitor(event.eliminated, values)) return@register
            for (underling in RoleUtil.getAllWithRole(minigame.level, values, id)) {
                GameFunctions.giveBells(underling, values, 1)
                underling.sendSystemMessage(FormattingUtil.translate(
                    "deceit.role.underling.bell_awarded",
                    FormattingUtil.parsed("prefix", getPrefix())
                ))
            }
        }
    }
}
