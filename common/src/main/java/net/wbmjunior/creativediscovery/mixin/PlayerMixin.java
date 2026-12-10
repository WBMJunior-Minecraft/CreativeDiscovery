package net.wbmjunior.creativediscovery.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Player;
import net.wbmjunior.creativediscovery.CreativeDamage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The game skips fall damage for anyone allowed to fly, which includes every creative player.
 * A creative player who can be hurt takes fall damage like anyone else. Flying itself still
 * resets the fall, so only a drop after flight is turned off hurts.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @ModifyExpressionValue(method = "causeFallDamage",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Abilities;mayfly:Z"))
    private boolean creativediscovery$fallDamage(boolean mayFly) {
        return mayFly && !CreativeDamage.isHurtableCreative((Player) (Object) this);
    }
}
