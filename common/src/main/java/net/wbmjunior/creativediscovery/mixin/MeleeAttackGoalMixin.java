package net.wbmjunior.creativediscovery.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.wbmjunior.creativediscovery.CreativeDamage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Melee attackers that keep chasing out of sight (zombies, for one) give up on a creative player.
 * A creative player who can be hurt doesn't count as creative for this check.
 */
@Mixin(net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class)
public abstract class MeleeAttackGoalMixin {
    @WrapOperation(method = "canContinueToUse",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isCreative()Z"))
    private boolean creativediscovery$hurtableCreative(Player player, Operation<Boolean> original) {
        return CreativeDamage.notHurtableCreative(player, original.call(player));
    }
}
