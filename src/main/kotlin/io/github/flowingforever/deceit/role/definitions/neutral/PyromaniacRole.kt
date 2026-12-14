package io.github.flowingforever.deceit.role.definitions.neutral

import io.github.flowingforever.deceit.menu.inventory.ShopEntry
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.role.definitions.AbstractNeutralRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.ItemFactory
import io.github.flowingforever.deceit.util.ItemFactory.ability
import io.github.flowingforever.deceit.util.ItemFactory.enchant
import io.github.flowingforever.deceit.util.ItemFactory.itemName
import io.github.flowingforever.deceit.util.ItemFactory.lore
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import io.github.flowingforever.deceit.util.RoleUtil
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments

class PyromaniacRole : AbstractNeutralRole("pyromaniac") {

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> = listOf(
        ItemFactory.create(Items.BOW) { unbreakable() },
        ItemFactory.create(Items.ARROW, 15),
        ItemFactory.create(Items.MAGMA_CREAM) {
            ability("douse")
            itemName(FormattingUtil.translate("deceit.item.magma_energy"))
            lore(listOf(
                Component.empty(),
                FormattingUtil.translate("deceit.item.magma_energy.lore.1"),
                FormattingUtil.translate("deceit.item.magma_energy.lore.2"),
                FormattingUtil.translate("deceit.item.magma_energy.lore.3"),
                FormattingUtil.translate("deceit.item.magma_energy.lore.4"),
                FormattingUtil.translate("deceit.item.magma_energy.lore.5")
            ))
        }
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
        )
    )

    override fun hasWon(players: List<ServerPlayer>, values: GameValues): Boolean {
        return RoleUtil.onlyPlayersInTeamRemain(players, values, winsWith())
    }

    override fun getPrefix(): String = "<${getMiniMessageColor()}>\uD83D\uDD25</${getMiniMessageColor()}>"
}
