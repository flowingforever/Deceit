package io.github.flowingforever.deceit.util

import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ItemLore
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.util.Unit as McUnit

object ItemFactory {

    const val ABILITY_TAG = "deceit_ability"

    fun create(item: Item, count: Int = 1, configure: ItemStack.() -> Unit = {}): ItemStack {
        return ItemStack(item, count).apply(configure)
    }

    fun potion(item: Item, potion: Holder<Potion>, configure: ItemStack.() -> Unit = {}): ItemStack {
        return PotionContents.createItemStack(item, potion).apply(configure)
    }

    fun ItemStack.unbreakable(): ItemStack {
        this.set(DataComponents.UNBREAKABLE, McUnit.INSTANCE)
        return this
    }

    fun ItemStack.itemName(component: Component): ItemStack {
        this.set(DataComponents.ITEM_NAME, component)
        return this
    }

    fun ItemStack.customName(component: Component): ItemStack {
        this.set(DataComponents.CUSTOM_NAME, component)
        return this
    }

    fun ItemStack.lore(lines: List<Component>): ItemStack {
        this.set(DataComponents.LORE, ItemLore(lines))
        return this
    }

    fun ItemStack.rarity(rarity: Rarity): ItemStack {
        this.set(DataComponents.RARITY, rarity)
        return this
    }

    fun ItemStack.nonConsumable(): ItemStack {
        this.remove(DataComponents.CONSUMABLE)
        return this
    }

    fun ItemStack.ability(abilityId: String): ItemStack {
        CustomData.update(DataComponents.CUSTOM_DATA, this) { tag ->
            tag.putString(ABILITY_TAG, abilityId)
        }
        return this
    }

    fun ItemStack.enchant(registries: RegistryAccess, key: ResourceKey<Enchantment>, level: Int): ItemStack {
        val lookup = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val holder = lookup.getOrThrow(key)
        this.enchant(holder, level)
        return this
    }

    fun getAbilityId(stack: ItemStack?): String? {
        if (stack == null || stack.isEmpty) return null
        val customData = stack.get(DataComponents.CUSTOM_DATA) ?: return null
        val tag = customData.copyTag()
        return tag.getString(ABILITY_TAG).orElse(null)?.takeIf { it.isNotEmpty() }
    }

    fun hasAbility(stack: ItemStack?, abilityId: String): Boolean {
        return getAbilityId(stack) == abilityId
    }
}
