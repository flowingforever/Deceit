package io.github.flowingforever.deceit.role.definitions.traitor

import io.github.flowingforever.deceit.menu.inventory.ShopEntry
import io.github.flowingforever.deceit.role.definitions.AbstractTraitorRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.ItemFactory
import io.github.flowingforever.deceit.util.ItemFactory.ability
import io.github.flowingforever.deceit.util.ItemFactory.customName
import io.github.flowingforever.deceit.util.ItemFactory.enchant
import io.github.flowingforever.deceit.util.ItemFactory.itemName
import io.github.flowingforever.deceit.util.ItemFactory.lore
import io.github.flowingforever.deceit.util.ItemFactory.nonConsumable
import io.github.flowingforever.deceit.util.ItemFactory.rarity
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments

class SwooperRole : AbstractTraitorRole("swooper") {

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> =
        super.getSpawnItems(registries) + ItemFactory.potion(Items.POTION, Potions.INVISIBILITY) {
            ability("swoop")
            customName(FormattingUtil.translate("deceit.item.swoop"))
            nonConsumable()
        }

    override fun getShopItems(registries: RegistryAccess): List<ShopEntry> = listOf(
        ShopEntry(
            ItemFactory.create(Items.IRON_SWORD) {
                unbreakable()
                itemName(FormattingUtil.translate("deceit.item.dagger"))
                lore(listOf(
                    Component.empty(),
                    FormattingUtil.translate("deceit.item.dagger.lore.1"),
                    FormattingUtil.translate("deceit.item.dagger.lore.2")
                ))
                ability("backstab")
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
            ItemFactory.create(Items.COMPASS) {
                ability("tracker")
                itemName(FormattingUtil.translate("deceit.item.tracker"))
            },
            1
        ),
        ShopEntry(
            ItemFactory.create(Items.CREEPER_HEAD) {
                ability("creepanade")
                rarity(Rarity.COMMON)
                itemName(FormattingUtil.translate("deceit.item.creepanade"))
            },
            2
        ),
        ShopEntry(
            ItemFactory.create(Items.TNT) {
                ability("explosive")
                itemName(FormattingUtil.translate("deceit.item.explosive"))
            },
            2
        ),
        ShopEntry(
            ItemFactory.create(Items.TORCH, 4) {
                ability("torch")
            },
            1
        ),
        ShopEntry(
            ItemFactory.create(Items.DYED_SHULKER_BOX.red()) {
                ability("fake_health_kit")
                itemName(FormattingUtil.translate("deceit.item.fake_health_kit"))
            },
            1
        ),
        ShopEntry(
            ItemFactory.create(Items.ENDER_EYE) {
                ability("teleporter")
                itemName(FormattingUtil.translate("deceit.item.teleporter"))
                lore(listOf(
                    Component.empty(),
                    FormattingUtil.translate("deceit.item.teleporter.lore")
                ))
            },
            2
        ),
        ShopEntry(
            ItemFactory.create(Items.SLIME_BALL) {
                ability("muzzle")
                itemName(FormattingUtil.translate("deceit.item.muzzle"))
            },
            2
        )
    )
}
