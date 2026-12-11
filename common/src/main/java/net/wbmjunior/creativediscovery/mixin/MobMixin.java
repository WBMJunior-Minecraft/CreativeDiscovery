package net.wbmjunior.creativediscovery.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.wbmjunior.creativediscovery.CreativeDamage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mobs drop a creative player as their target: Mob.getTarget() reads as empty when it holds one, so nothing chases or hits them.
 * A creative player who can be hurt doesn't count as creative for this check.
 */
@Mixin(net.minecraft.world.entity.Mob.class)
public abstract class MobMixin {
    @WrapOperation(method = "asValidTarget",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isCreative()Z"))
    private boolean creativediscovery$hurtableCreative(Player player, Operation<Boolean> original) {
        return CreativeDamage.notHurtableCreative(player, original.call(player));
    }
}
