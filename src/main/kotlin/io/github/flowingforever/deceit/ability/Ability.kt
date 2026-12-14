package io.github.flowingforever.deceit.ability

import io.github.flowingforever.deceit.config.DeceitConfig
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.ItemFactory
import net.minecraft.world.item.ItemStack

abstract class Ability(val id: String) {

    val config: DeceitConfig = DeceitConfig("abilities/$id.json")

    open fun registerEvents(minigame: DeceitMinigame) {}

    fun hasAbility(stack: ItemStack?): Boolean = ItemFactory.hasAbility(stack, id)

    abstract fun getDisplayItem(): ItemStack?

    fun reload() = config.reload()
    fun reset() = config.reset()
    fun save() = config.save()
}
