package net.wbmjunior.creativediscovery.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.wbmjunior.creativediscovery.CreativeDamage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Iron golems never go after a creative player who hurt their village.
 * A creative player who can be hurt doesn't count as creative for this check.
 */
@Mixin(net.minecraft.world.entity.ai.goal.target.DefendVillageTargetGoal.class)
public abstract class DefendVillageTargetGoalMixin {
    @WrapOperation(method = "canUse",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isCreative()Z"))
    private boolean creativediscovery$hurtableCreative(Player player, Operation<Boolean> original) {
        return CreativeDamage.notHurtableCreative(player, original.call(player));
    }
}
