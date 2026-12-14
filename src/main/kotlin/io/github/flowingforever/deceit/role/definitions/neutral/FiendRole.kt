package io.github.flowingforever.deceit.role.definitions.neutral

import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.event.MurderInitEvent
import io.github.flowingforever.deceit.event.MurderPreEliminationEvent
import io.github.flowingforever.deceit.event.MurderTickEvent
import io.github.flowingforever.deceit.menu.inventory.ShopEntry
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.minigame.GameValues
import io.github.flowingforever.deceit.condition.HudCondition
import io.github.flowingforever.deceit.role.definitions.AbstractNeutralRole
import io.github.flowingforever.deceit.util.*
import io.github.flowingforever.deceit.util.ItemFactory.ability
import io.github.flowingforever.deceit.util.ItemFactory.customName
import io.github.flowingforever.deceit.util.ItemFactory.enchant
import io.github.flowingforever.deceit.util.ItemFactory.itemName
import io.github.flowingforever.deceit.util.ItemFactory.lore
import io.github.flowingforever.deceit.util.ItemFactory.nonConsumable
import io.github.flowingforever.deceit.util.ItemFactory.rarity
import io.github.flowingforever.deceit.util.ItemFactory.unbreakable
import net.casual.arcade.utils.player.sendSound
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.scores.TeamColor

class FiendRole : AbstractNeutralRole("fiend") {

    override fun getSpawnItems(registries: RegistryAccess): List<ItemStack> = listOf(
        ItemFactory.create(Items.BOW) { unbreakable() },
        ItemFactory.create(Items.ARROW, 20),
        ItemFactory.create(Items.WOODEN_SWORD) { unbreakable() }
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
        ),
        ShopEntry(
            ItemFactory.potion(Items.POTION, Potions.INVISIBILITY) {
                ability("swoop")
                customName(FormattingUtil.translate("deceit.item.swoop"))
                nonConsumable()
            },
            2
        )
    )

    override fun hasWon(players: List<ServerPlayer>, values: GameValues): Boolean {
        val manager = Deceit.roleManager
        val innocent = manager.getRole("innocent")!!
        val traitor = manager.getRole("traitor")!!
        return (innocent.hasWon(players, values) || traitor.hasWon(players, values))
                && RoleUtil.isTeamAlive(players, values, winsWith())
    }

    override fun registerEvents(minigame: DeceitMinigame) {
        minigame.events.register<MurderInitEvent> {
            val values = minigame.values
            val initialTimer = config.getLong("timer", 2400L)
            values.setValue("initial_fiend_timer", initialTimer)
            values.setValue("fiend_timer", initialTimer)

            minigame.hud.getOrCreateWorld("fiend_timer") {
                object : HudCondition {
                    override val isAvailable: Boolean = true
                    override fun getHud(): String {
                        if (values.getValue("fiend_locked", false)) {
                            return "<${getMiniMessageColor()}>☄ Survive.</${getMiniMessageColor()}>"
                        }
                        val duration = maxOf(0L, values.getValue("fiend_timer", 2400L))
                        val completed = if (values.getValue("fiend_got_kill", false)) "☑" else "☒"
                        return "<${getMiniMessageColor()}>☄ <b>${TimeUtil.ticksIntoReadableFormat(duration)}</b> $completed</${getMiniMessageColor()}>"
                    }

                    override fun shouldShow(viewer: ServerPlayer): Boolean {
                        val fiend = Deceit.roleManager.getRole("fiend")
                        return fiend == RoleUtil.getRole(viewer, values) || !RoleUtil.isAlive(viewer)
                    }
                }
            }
        }

        minigame.events.register<MurderTickEvent> { event ->
            val level = event.level
            val values = minigame.values
            val fiends = RoleUtil.getAllWithTeam(level, values, winsWith())
            if (fiends.isEmpty()) return@register
            if (values.getValue("intermission_phase", 0L) > 0L) return@register

            values.setValue("fiend_timer", values.getValue("fiend_timer", 2400L) - 1L)
            if (values.getValue("fiend_locked", false)) return@register
            if (values.getValue("fiend_timer", 2400L) > 0L) return@register

            if (values.getValue("fiend_got_kill", false)) {
                values.setValue("fiend_timer", values.getValue("initial_fiend_timer", 2400L))
                values.setValue("fiend_got_kill", false)
                for (fiend in fiends) {
                    fiend.sendSystemMessage(FormattingUtil.translate(
                        "deceit.role.fiend.task_restarted",
                        FormattingUtil.parsed("prefix", getPrefix())
                    ))
                }
            } else {
                values.setValue("fiend_locked", true)
                for (fiend in fiends) {
                    GlowUtil.setGlowOfPlayerToWorld(level, fiend, TeamColor.DARK_PURPLE)
                    fiend.setGlowingTag(true)
                }
                for (p in level.players()) {
                    p.sendSystemMessage(FormattingUtil.translate(
                        "deceit.role.fiend.task_failed",
                        FormattingUtil.parsed("prefix", getPrefix())
                    ))
                    p.sendSound(SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), source = SoundSource.PLAYERS, volume = 1.0f, pitch = 1.0f)
                }
            }
        }

        minigame.events.register<MurderPreEliminationEvent> { event ->
            val eliminated = event.eliminated
            val values = minigame.values
            val victimRole = RoleUtil.getRole(eliminated, values)

            // remove glow when locked fiend is killed
            if (victimRole == this && values.getValue("fiend_locked", false)) {
                eliminated.setGlowingTag(false)
                GlowUtil.removeGlowOfPlayerToWorld(minigame.level, eliminated)
            }

            // complete task when fiend kills non-fiend
            val attacker = event.source?.entity as? ServerPlayer ?: return@register
            val attackerRole = RoleUtil.getRole(attacker, values) ?: return@register
            if (attackerRole.winsWith() != winsWith()) return@register
            if (victimRole == null || victimRole.winsWith() == winsWith()) return@register
            if (values.getValue("fiend_locked", false)) return@register

            values.setValue("fiend_got_kill", true)
            for (fiend in RoleUtil.getAllWithTeam(minigame.level, values, winsWith())) {
                fiend.sendSystemMessage(FormattingUtil.translate(
                    "deceit.role.fiend.task_completed",
                    FormattingUtil.parsed("prefix", getPrefix()),
                    FormattingUtil.unparsed("attacker", attacker.scoreboardName),
                    FormattingUtil.unparsed("victim", eliminated.scoreboardName)
                ))
            }
        }
    }

    override fun getPrefix(): String = "<${getMiniMessageColor()}>☄</${getMiniMessageColor()}>"
}
