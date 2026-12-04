package io.github.flowingforever.deceit.minigame.decision

import com.mojang.serialization.MapCodec
import net.casual.arcade.minigame.Minigame
import net.casual.arcade.minigame.serialization.MinigameCreationContext
import net.casual.arcade.minigame.serialization.MinigameFactory
import net.casual.arcade.utils.serialization.codec.CodecProvider
import net.minecraft.resources.Identifier

object DeceitDecisionMinigameFactory: MinigameFactory, CodecProvider<DeceitDecisionMinigameFactory> {

    override val id: Identifier = DeceitDecisionMinigame.ID
    override val codec: MapCodec<out DeceitDecisionMinigameFactory> = MapCodec.unit(this)

    override fun create(context: MinigameCreationContext): Minigame = DeceitDecisionMinigame(context.server, context.uuid)

    override fun codec(): MapCodec<out MinigameFactory> = this.codec

}