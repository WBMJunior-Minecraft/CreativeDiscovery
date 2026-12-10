package net.wbmjunior.creativediscovery.fabric.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.wbmjunior.creativediscovery.CreativeDiscovery;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric API's death event fires after the player's items have dropped, which is too late to take
 * forgotten items away. By the time die() runs, a totem or Fabric's ALLOW_DEATH could no longer
 * have saved the player, so the start of die() is the right moment.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void creativediscovery$beforeDeathDrops(DamageSource source, CallbackInfo ci) {
        CreativeDiscovery.onPlayerDeath((ServerPlayer) (Object) this);
    }
}
