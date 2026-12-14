package io.github.flowingforever.deceit.mixin;

import net.minecraft.world.entity.Interaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Interaction.class)
public interface InteractionAccessor {
    @Invoker("setWidth")
    void deceit$setWidth(float width);

    @Invoker("setHeight")
    void deceit$setHeight(float height);

    @Invoker("setResponse")
    void deceit$setResponse(boolean response);
}
