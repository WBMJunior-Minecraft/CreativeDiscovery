package net.wbmjunior.creativediscovery.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.wbmjunior.creativediscovery.CreativeDamage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

/**
 * Some mobs check "not creative" instead of the invulnerable flag: melee attackers give up on a
 * creative target, and the Warden, the Breeze and the Ender Dragon pass over creative players.
 * A creative player who can be hurt counts as fair game for all of them.
 */
@Mixin(EntitySelector.class)
public abstract class EntitySelectorMixin {
    @Shadow
    @Final
    @Mutable
    public static Predicate<Entity> NO_CREATIVE_OR_SPECTATOR;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void creativediscovery$hurtableCreative(CallbackInfo ci) {
        Predicate<Entity> vanilla = NO_CREATIVE_OR_SPECTATOR;
        NO_CREATIVE_OR_SPECTATOR = entity -> vanilla.test(entity) || CreativeDamage.isHurtableCreative(entity);
    }
}
