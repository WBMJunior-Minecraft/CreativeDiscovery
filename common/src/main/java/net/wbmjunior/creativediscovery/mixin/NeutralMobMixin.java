package net.wbmjunior.creativediscovery.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.wbmjunior.creativediscovery.CreativeDamage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Neutral mobs (wolves, endermen, bees, zombified piglins and others) calm down at once when the player who angered them is creative.
 * A creative player who can be hurt doesn't count as creative for this check.
 */
@Mixin(net.minecraft.world.entity.NeutralMob.class)
public interface NeutralMobMixin {
    @WrapOperation(method = "updatePersistentAnger",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isCreative()Z"))
    private boolean creativediscovery$stayAngry(Player player, Operation<Boolean> original) {
        return CreativeDamage.notHurtableCreative(player, original.call(player));
    }

    @WrapOperation(method = "isValidPlayerTarget",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isCreative()Z"))
    private static boolean creativediscovery$validTarget(Player player, Operation<Boolean> original) {
        return CreativeDamage.notHurtableCreative(player, original.call(player));
    }
}
