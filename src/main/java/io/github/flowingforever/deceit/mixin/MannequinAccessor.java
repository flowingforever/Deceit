package io.github.flowingforever.deceit.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Mannequin.class)
public interface MannequinAccessor {
    @Invoker("setProfile")
    void deceit$setProfile(ResolvableProfile profile);

    @Invoker("setImmovable")
    void deceit$setImmovable(boolean immovable);

    @Invoker("setHideDescription")
    void deceit$setHideDescription(boolean hideDescription);

    @Invoker("setDescription")
    void deceit$setDescription(Component description);
}
