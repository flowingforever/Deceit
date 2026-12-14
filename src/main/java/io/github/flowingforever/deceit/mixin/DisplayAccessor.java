package io.github.flowingforever.deceit.mixin;

import com.mojang.math.Transformation;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.class)
public interface DisplayAccessor {
    @Invoker("setTransformation")
    void deceit$setTransformation(Transformation transformation);

    @Invoker("setTransformationInterpolationDuration")
    void deceit$setTransformationInterpolationDuration(int duration);

    @Invoker("setTransformationInterpolationDelay")
    void deceit$setTransformationInterpolationDelay(int delay);

    @Invoker("setBillboardConstraints")
    void deceit$setBillboardConstraints(Display.BillboardConstraints constraints);
}
