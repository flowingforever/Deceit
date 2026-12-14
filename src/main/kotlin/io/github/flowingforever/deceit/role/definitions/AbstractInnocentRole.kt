package io.github.flowingforever.deceit.role.definitions

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.menu.inventory.ShopEntry
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.role.Faction
import io.github.flowingforever.deceit.role.Role
import io.github.flowingforever.deceit.util.ItemFactory
import io.github.flowingforever.deceit.util.ItemFactory.enchant
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import io.github.flowingforever.deceit.util.RoleUtil
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments

abstract class AbstractInnocentRole(id: String) : Role(id, Faction.INNOCENT, false) {

    override fun hasWon(players: List<ServerPlayer>, values: GameValues): Boolean {
        val manager = Deceit.roleManager
        return (!RoleUtil.isTeamAlive(players, values, Faction.TRAITOR)
                || values.getValue("time_limit", 0L) <= values.getValue("tick", 0L))
                && players.filter { RoleUtil.isAlive(it) }
                    .none { RoleUtil.getRoleElseInnocent(it, values, manager).livingKeepsGameGoing() }
    }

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
        ShopEntry(ItemFactory.potion(Items.SPLASH_POTION, Potions.HEALING), 1)
    )

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> = listOf(
        ItemFactory.create(Items.BOW) { unbreakable() },
        ItemFactory.create(Items.ARROW, 20)
    )

    override fun winsWith(): String = "innocent"

    override fun getPrefix(): String = "<${getMiniMessageColor()}>◆</${getMiniMessageColor()}>"
}
