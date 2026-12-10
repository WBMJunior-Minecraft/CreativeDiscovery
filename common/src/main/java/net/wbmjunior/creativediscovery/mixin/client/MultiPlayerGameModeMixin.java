package net.wbmjunior.creativediscovery.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.wbmjunior.creativediscovery.CreativeDamage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shows hearts, hunger, armor and air for a creative player who can be hurt. */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "canHurtPlayer", at = @At("RETURN"), cancellable = true)
    private void creativediscovery$showHealth(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && CreativeDamage.isHurtableCreative(Minecraft.getInstance().player)) {
            cir.setReturnValue(true);
        }
    }
}
