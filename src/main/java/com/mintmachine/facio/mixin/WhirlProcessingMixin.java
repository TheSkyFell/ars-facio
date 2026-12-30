package com.mintmachine.facio.mixin;

import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.mintmachine.facio.machine.CompositeFanType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A whirl pairing several fan types (two mods' freezing, say) processes each item with the one type that fits
 * it, so Ars Technica's per-item timer always sees a registered type.
 */
@Pseudo
@Mixin(targets = "com.zeroregard.ars_technica.kinetics.WhirlProcessing", remap = false)
public abstract class WhirlProcessingMixin {
    @Shadow
    public static boolean applyProcessing(
            ItemEntity entity, FanProcessingType type, Level level, SpellResolver resolver) {
        throw new AssertionError();
    }

    @Inject(method = "applyProcessing", at = @At("HEAD"), cancellable = true, require = 0)
    private static void arsfacio$oneType(
            ItemEntity entity,
            FanProcessingType type,
            Level level,
            SpellResolver resolver,
            CallbackInfoReturnable<Boolean> cir) {
        if (type instanceof CompositeFanType composite) {
            FanProcessingType fit = composite.childFor(entity.getItem(), level);
            cir.setReturnValue(fit != null && applyProcessing(entity, fit, level, resolver));
        }
    }
}
