package io.github.flowingforever.deceit.minigame

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.module.DeceitModules
import net.casual.arcade.minigame.Minigame
import net.casual.arcade.minigame.serialization.MinigameCreationContext
import net.casual.arcade.minigame.serialization.MinigameFactory
import net.casual.arcade.utils.serialization.codec.CodecProvider
import net.minecraft.resources.Identifier

class DeceitMinigameFactory(
    private val map: Identifier
): MinigameFactory {

    override fun create(context: MinigameCreationContext): Minigame {
        val addon = DeceitModules.get(this.map)!!
        return DeceitMinigame(context.server, context.uuid, addon)
    }

    override fun codec(): MapCodec<out MinigameFactory> = codec

    companion object: CodecProvider<DeceitMinigameFactory> {
        val DEFAULT_MAP = Deceit.id("ensconced_island")

        override val id: Identifier = DeceitMinigame.ID

        override val codec: MapCodec<out DeceitMinigameFactory> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                Identifier.CODEC.optionalFieldOf("map", DEFAULT_MAP).forGetter(DeceitMinigameFactory::map)
            ).apply(instance, ::DeceitMinigameFactory)
        }
    }

}