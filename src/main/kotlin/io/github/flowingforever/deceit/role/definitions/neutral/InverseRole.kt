package io.github.flowingforever.deceit.role.definitions.neutral

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.event.MurderPreEliminationEvent
import io.github.flowingforever.deceit.menu.inventory.ShopEntry
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.role.Faction
import io.github.flowingforever.deceit.role.definitions.AbstractNeutralRole
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.GameFunctions
import io.github.flowingforever.deceit.util.ItemFactory
import io.github.flowingforever.deceit.util.ItemFactory.enchant
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import io.github.flowingforever.deceit.util.RoleUtil
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments

class InverseRole : AbstractNeutralRole("inverse") {

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> = listOf(
        ItemFactory.create(Items.BOW) { unbreakable() },
        ItemFactory.create(Items.ARROW, 30),
        ItemFactory.create(Items.STONE_SWORD) {
            unbreakable()
            enchant(registries, Enchantments.SHARPNESS, 1)
        }
    )

    override fun getShopItems(registries: RegistryAccess): List<ShopEntry> = emptyList()

    override fun hasWon(players: List<ServerPlayer>, values: GameValues): Boolean = false

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<MurderPreEliminationEvent> { event ->
            val attacker = event.source?.entity as? ServerPlayer ?: return@register
            val victim = event.eliminated
            val values = minigame.values
            val attackerRole = RoleUtil.getRole(attacker, values) ?: return@register
            if (attackerRole.winsWith() != winsWith()) return@register

            when {
                RoleUtil.isTraitor(victim, values) -> assignRandomRole(minigame, attacker, values, Faction.INNOCENT)
                RoleUtil.isInnocent(victim, values) -> assignRandomRole(minigame, attacker, values, Faction.TRAITOR)
                else -> attacker.sendSystemMessage(FormattingUtil.translate(
                    "deceit.role.inverse.unappealing",
                    FormattingUtil.parsed("prefix", getPrefix())
                ))
            }
        }
    }

    private fun assignRandomRole(minigame: DeceitMinigame, attacker: ServerPlayer, values: GameValues, faction: Faction) {
        val roles = Deceit.roleManager.getUnlimitedRoles(faction).shuffled()
        val role = roles.firstOrNull() ?: return
        GameFunctions.assignRole(minigame, attacker, role, values)
        attacker.sendSystemMessage(FormattingUtil.translate(
            "deceit.role.inverse.assigned",
            FormattingUtil.parsed("prefix", getPrefix()),
            FormattingUtil.parsed("role_prefix", role.getPrefix()),
            FormattingUtil.unparsed("role_name", role.getName())
        ))
    }

    override fun getPrefix(): String = "<${getMiniMessageColor()}>◇</${getMiniMessageColor()}>"
}
