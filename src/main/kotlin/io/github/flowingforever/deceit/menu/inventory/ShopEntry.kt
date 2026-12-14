package io.github.flowingforever.deceit.menu.inventory

import io.github.flowingforever.deceit.util.FormattingUtil
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemLore

class ShopEntry(
    val itemStacks: List<ItemStack>,
    val cost: Int
) {
    constructor(itemStack: ItemStack, cost: Int) : this(listOf(itemStack), cost)

    fun getDisplayItem(): ItemStack {
        val stack = itemStacks.first().copy()
        val existing = stack.get(DataComponents.LORE)?.lines()?.toMutableList() ?: mutableListOf()
        existing.add(Component.empty())
        existing.add(FormattingUtil.translate("deceit.shop.price", FormattingUtil.unparsed("cost", cost)))
        stack.set(DataComponents.LORE, ItemLore(existing))
        return stack
    }
}
