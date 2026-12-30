package com.mintmachine.facio.mixin;

import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.mintmachine.facio.machine.WhirlCatalysts;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets Ars Technica's Whirl do more kinds of encased-fan processing: when the effect after Whirl isn't one
 * of Whirl's own (Conjure Water, Flare, Smelt, Hex), the pairing comes from {@link WhirlCatalysts}
 * (Freeze: freezing; Blink: ending). Without Ars Technica this mixin is skipped.
 */
@Pseudo
@Mixin(targets = "com.zeroregard.ars_technica.glyphs.EffectWhirl", remap = false)
public abstract class WhirlMixin {
    private static final ThreadLocal<SpellContext> arsfacio$context = new ThreadLocal<>();

    @Inject(method = "resolve", at = @At("HEAD"), require = 0)
    private void arsfacio$remember(
            Vec3 position,
            Level world,
            LivingEntity shooter,
            SpellStats spellStats,
            SpellContext spellContext,
            SpellResolver resolver,
            CallbackInfoReturnable<?> cir) {
        arsfacio$context.set(spellContext);
    }

    @ModifyVariable(
            method = "resolve",
            at = @At(value = "NEW", target = "com/zeroregard/ars_technica/entity/ArcaneWhirlEntity"),
            ordinal = 0,
            require = 0)
    private FanProcessingType arsfacio$moreFans(FanProcessingType type) {
        SpellContext context = arsfacio$context.get();
        arsfacio$context.remove();
        if (type != null || context == null) {
            return type;
        }
        FanProcessingType extra = WhirlCatalysts.INSTANCE.pick(context, (AbstractSpellPart) (Object) this);
        return extra != null ? extra : type;
    }
}
