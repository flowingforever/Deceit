package io.github.flowingforever.deceit.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SulfurCube.class)
public class SulfurCubeMixin {
    @Inject(method = "doPush", at = @At("HEAD"), cancellable = true)
    private void deceit$cancelPush(Entity entity, CallbackInfo ci) {
        SulfurCube self = (SulfurCube) (Object) this;
        if (self.entityTags().contains("no_collide") || entity.entityTags().contains("no_collide")) {
            ci.cancel();
        }
    }

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void deceit$cancelPlayerTouch(Player player, CallbackInfo ci) {
        SulfurCube self = (SulfurCube) (Object) this;
        if (self.entityTags().contains("no_collide")) {
            ci.cancel();
        }
    }
}
