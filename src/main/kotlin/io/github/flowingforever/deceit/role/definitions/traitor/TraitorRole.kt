package io.github.flowingforever.deceit.role.definitions.traitor

import io.github.flowingforever.deceit.role.definitions.AbstractTraitorRole
import io.github.flowingforever.deceit.util.ItemFactory
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import net.minecraft.core.RegistryAccess
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class TraitorRole : AbstractTraitorRole("traitor") {

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> = listOf(
        ItemFactory.create(Items.BOW) { unbreakable() },
        ItemFactory.create(Items.ARROW, 40)
    )
}
