package io.github.flowingforever.deceit.role.definitions.innocent

import io.github.flowingforever.deceit.menu.inventory.ShopEntry
import io.github.flowingforever.deceit.role.definitions.AbstractInnocentRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.ItemFactory
import io.github.flowingforever.deceit.util.ItemFactory.ability
import io.github.flowingforever.deceit.util.ItemFactory.enchant
import io.github.flowingforever.deceit.util.ItemFactory.itemName
import io.github.flowingforever.deceit.util.ItemFactory.lore
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import net.minecraft.core.RegistryAccess
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments

class SheriffRole : AbstractInnocentRole("sheriff") {

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> = listOf(
        ItemFactory.create(Items.BOW) { unbreakable() },
        ItemFactory.create(Items.ARROW, 30)
    )

    override fun getShopItems(registries: RegistryAccess): List<ShopEntry> = listOf(
        ShopEntry(
            ItemFactory.create(Items.STONE_SWORD) {
                unbreakable()
                enchant(registries, Enchantments.SHARPNESS, 1)
            },
            2
        ),
        ShopEntry(
            listOf(
                ItemFactory.create(Items.BOW) {
                    unbreakable()
                    enchant(registries, Enchantments.POWER, 1)
                },
                ItemFactory.create(Items.ARROW, 20)
            ),
            2
        ),
        ShopEntry(ItemFactory.potion(Items.POTION, Potions.SWIFTNESS), 1),
        ShopEntry(ItemFactory.potion(Items.SPLASH_POTION, Potions.HEALING), 1),
        ShopEntry(
            ItemFactory.create(Items.LIGHTNING_ROD.weathering().unaffected()) {
                itemName(FormattingUtil.translate("deceit.item.scanner"))
                lore(listOf(FormattingUtil.translate("deceit.item.scanner.lore")))
                ability("scanner")
            },
            1
        ),
        ShopEntry(
            ItemFactory.create(Items.COPPER_HELMET) {
                itemName(FormattingUtil.translate("deceit.item.sheriff_cap"))
                enchant(registries, Enchantments.BINDING_CURSE, 1)
                unbreakable()
                ability("sheriff_cap")
            },
            1
        ),
        ShopEntry(
            ItemFactory.create(Items.DYED_SHULKER_BOX.red()) {
                ability("health_kit")
                itemName(FormattingUtil.translate("deceit.item.health_kit"))
            },
            1
        )
    )
}
