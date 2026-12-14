package io.github.flowingforever.deceit.util

import com.google.gson.JsonParser
import io.github.flowingforever.deceit.Deceit
import net.casual.arcade.events.GlobalEventHandler
import net.casual.arcade.events.server.ServerStartEvent
import net.casual.arcade.events.server.ServerStopEvent
import net.casual.arcade.events.utils.register
import net.kyori.adventure.platform.modcommon.MinecraftAudiences
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.MutableComponent
import java.nio.file.Files
import net.kyori.adventure.text.Component as AdventureComponent
import net.kyori.adventure.text.format.TextColor as AdventureTextColor

object FormattingUtil {

    private val miniMessage: MiniMessage = MiniMessage.miniMessage()

    private val lang: Map<String, String> by lazy { loadLang() }

    @Volatile
    private var serverAudiences: MinecraftServerAudiences? = null

    private val fallbackSerializer = MinecraftAudiences.nonWrappingSerializer { RegistryAccess.EMPTY }

    fun register() {
        GlobalEventHandler.Server.register<ServerStartEvent> { event ->
            serverAudiences = MinecraftServerAudiences.of(event.server)
        }
        GlobalEventHandler.Server.register<ServerStopEvent> {
            serverAudiences = null
        }
    }

    private fun loadLang(): Map<String, String> {
        val result = linkedMapOf<String, String>()
        try {
            val path = Deceit.container.findPath("data/${Deceit.MOD_ID}/lang/en_us.json").orElse(null)
            if (path != null && Files.exists(path)) {
                val obj = JsonParser.parseString(Files.readString(path)).asJsonObject
                for ([k, v] in obj.entrySet()) {
                    if (v.isJsonPrimitive) {
                        result[k] = v.asString
                    }
                }
            }
        } catch (e: Exception) {
            Deceit.LOGGER.warn("Failed to load lang file: {}", e.message)
        }
        return result
    }

    fun rawLang(key: String): String = lang[key] ?: key

    fun parseColor(color: String): Int {
        val cleaned = color.trim().lowercase()
        NamedTextColor.NAMES.value(cleaned)?.let { return it.value() }
        if (cleaned.startsWith("#")) {
            AdventureTextColor.fromHexString(cleaned)?.let { return it.value() }
        }
        return cleaned.toIntOrNull(16) ?: 0xFFFFFF
    }

    fun parseAdventure(input: String, vararg resolvers: TagResolver): AdventureComponent {
        return if (resolvers.isEmpty()) {
            miniMessage.deserialize(input)
        } else {
            miniMessage.deserialize(input, TagResolver.resolver(*resolvers))
        }
    }

    fun toNative(component: AdventureComponent): MutableComponent {
        val native = serverAudiences?.asNative(component)
            ?: fallbackSerializer.serialize(component)
        return native.copy()
    }

    fun parse(input: String, vararg resolvers: TagResolver): MutableComponent {
        return toNative(parseAdventure(input, *resolvers))
    }

    fun translate(key: String, vararg resolvers: TagResolver): MutableComponent {
        return parse(rawLang(key), *resolvers)
    }

    fun parsed(name: String, value: String): TagResolver = Placeholder.parsed(name, value)

    fun unparsed(name: String, value: Any): TagResolver = Placeholder.unparsed(name, value.toString())
}
