package io.github.flowingforever.deceit.role.definitions.innocent

import io.github.flowingforever.deceit.event.MurderPostEliminationEvent
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.role.definitions.AbstractInnocentRole
import io.github.flowingforever.deceit.util.GlowUtil
import io.github.flowingforever.deceit.util.RoleUtil
import net.casual.arcade.utils.TimeUtils.Seconds

class MysticRole : AbstractInnocentRole("mystic") {

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<MurderPostEliminationEvent> { event ->
            val corpse = event.corpse
            val values = minigame.values
            val mystics = minigame.level.players()
                .filter { RoleUtil.isAlive(it) }
                .filter { RoleUtil.getRole(it, values)?.id.equals(id, ignoreCase = true) }

            val durationSec = config.getInt("duration", 3)
            for (mystic in mystics) {
                GlowUtil.setGlowing(corpse, mystic, true)
                minigame.scheduler.schedule(durationSec.Seconds) {
                    if (corpse.isAlive && !mystic.hasDisconnected()) {
                        GlowUtil.setGlowing(corpse, mystic, false)
                    }
                }
            }
        }
    }
}
