package io.github.flowingforever.deceit.role.definitions.innocent

import io.github.flowingforever.deceit.role.definitions.AbstractInnocentRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.ItemFactory
import io.github.flowingforever.deceit.util.ItemFactory.ability
import io.github.flowingforever.deceit.util.ItemFactory.itemName
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import net.minecraft.core.RegistryAccess
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class SwapperRole : AbstractInnocentRole("swapper") {

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> = listOf(
        ItemFactory.create(Items.BOW) { unbreakable() },
        ItemFactory.create(Items.ARROW, 20),
        ItemFactory.create(Items.ENDER_EYE) {
            ability("swapper")
            itemName(FormattingUtil.translate("deceit.item.swapper"))
        }
    )
}
