package io.github.flowingforever.deceit.role.definitions.neutral

import io.github.flowingforever.deceit.event.MurderPreEliminationEvent
import io.github.flowingforever.deceit.menu.inventory.ShopEntry
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.role.definitions.AbstractNeutralRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.ItemFactory
import io.github.flowingforever.deceit.util.ItemFactory.ability
import io.github.flowingforever.deceit.util.ItemFactory.enchant
import io.github.flowingforever.deceit.util.ItemFactory.itemName
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import io.github.flowingforever.deceit.util.RoleUtil
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments

class JesterRole : AbstractNeutralRole("jester") {

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> = listOf(
        ItemFactory.create(Items.BOW) { unbreakable() },
        ItemFactory.create(Items.ARROW, 20)
    )

    override fun getShopItems(registries: RegistryAccess): List<ShopEntry> = listOf(
        ShopEntry(
            ItemFactory.create(Items.IRON_SWORD) {
                unbreakable()
                itemName(FormattingUtil.translate("deceit.item.fake_dagger"))
                ability("fake_dagger")
            },
            1
        ),
        ShopEntry(ItemFactory.create(Items.WOODEN_SWORD) { unbreakable() }, 1),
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

    override fun hasWon(players: List<ServerPlayer>, values: GameValues): Boolean {
        return values.getValue("jester_won", false)
    }

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<MurderPreEliminationEvent> { event ->
            val victim = event.eliminated
            val attacker = event.source?.entity as? ServerPlayer ?: return@register
            val values = minigame.values
            if (RoleUtil.isEvil(attacker, values)) return@register
            if (RoleUtil.getRole(victim, values) != this) return@register
            values.setValue("jester_won", true)
        }
    }

    override fun getPrefix(): String = "<${getMiniMessageColor()}>☻</${getMiniMessageColor()}>"
}
