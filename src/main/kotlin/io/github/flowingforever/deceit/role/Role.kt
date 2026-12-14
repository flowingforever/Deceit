package io.github.flowingforever.deceit.role

import io.github.flowingforever.deceit.config.DeceitConfig
import io.github.flowingforever.deceit.menu.inventory.ShopEntry
import io.github.flowingforever.deceit.minigame.DeceitMinigame
import io.github.flowingforever.deceit.util.MurderWinner
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack

data class RoleSound(
    val id: Identifier,
    val volume: Float = 1.0f,
    val pitch: Float = 1.0f
)

abstract class Role(
    val id: String,
    val faction: Faction,
    val takesPriority: Boolean
) : MurderWinner {

    val config: DeceitConfig = DeceitConfig("roles/$id.json")

    open fun registerEvents(minigame: DeceitMinigame) {}

    abstract fun getSpawnItems(registries: RegistryAccess): List<ItemStack>
    abstract fun getShopItems(registries: RegistryAccess): List<ShopEntry>
    abstract override fun getPrefix(): String

    override fun getName(): String = config.getString("name", "None")

    fun isEnabled(): Boolean = config.getBoolean("enabled", true)

    fun getDescription(): List<String> = config.getStringList("description", emptyList())

    override fun winningEndsGames(): Boolean = config.getBoolean("winning-ends-games", true)

    fun getBells(): Int = config.getInt("bells", 0)

    fun getAnnouncement(): String = config.getString("announcement", getName())

    fun canSeeTeam(): Boolean = config.getBoolean("see-own-team", false)

    fun needsSelection(): Boolean = !config.getBoolean("selection.remainder", false)

    fun getSelectionPercentage(): Double {
        return if (config.getBoolean("selection.remainder", false)) {
            100.0
        } else {
            config.getDouble("selection.percentage", 100.0)
        }
    }

    fun getMinimumCount(): Int {
        return if (config.getBoolean("selection.remainder", false)) {
            0
        } else {
            config.getInt("selection.minimum", 1)
        }
    }

    fun getMaximumCount(): Int {
        return if (config.getBoolean("selection.remainder", false)) {
            Int.MAX_VALUE
        } else {
            config.getInt("selection.maximum", Int.MAX_VALUE)
        }
    }

    fun getAnnouncementSound(): RoleSound {
        val sound = config.getString("announcement-sound", "minecraft:block.note_block.bell")
        val pitch = config.getDouble("announcement-pitch", 1.0).toFloat()
        return RoleSound(
            id = Identifier.tryParse(sound) ?: Identifier.withDefaultNamespace("block.note_block.bell"),
            volume = 1.0f,
            pitch = pitch
        )
    }

    override fun getMiniMessageColor(): String = config.getString("color", "green")

    fun livingKeepsGameGoing(): Boolean = config.getBoolean("keeps-game-going", false)

    fun isSameTeam(other: Role): Boolean {
        return if (faction == Faction.NEUTRAL) {
            other == this
        } else {
            other.faction == faction
        }
    }

    fun reload() = config.reload()
    fun reset() = config.reset()
    fun save() = config.save()
}
