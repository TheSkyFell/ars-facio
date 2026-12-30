package com.mintmachine.facio.mixin;

import com.mintmachine.facio.machine.FanIds;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ars Technica's whirl entity stores and syncs its fan type by name, and only knows Create's four. Without
 * this, a freezing or ending whirl turns back into a plain one as soon as it is made.
 */
@Pseudo
@Mixin(targets = "com.zeroregard.ars_technica.entity.ArcaneWhirlEntity", remap = false)
public abstract class WhirlEntityMixin {
    @Inject(method = "getProcessorLegacyId", at = @At("HEAD"), cancellable = true, require = 0)
    private void arsfacio$name(FanProcessingType type, CallbackInfoReturnable<String> cir) {
        String id = FanIds.idOf(type);
        if (id != null) {
            cir.setReturnValue(id);
        }
    }

    @Redirect(
            method = "*",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/simibubi/create/content/kinetics/fan/processing/AllFanProcessingTypes;parseLegacy(Ljava/lang/String;)Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;"),
            require = 0)
    private FanProcessingType arsfacio$parse(String name) {
        FanProcessingType type = FanIds.parse(name);
        return type != null ? type : AllFanProcessingTypes.parseLegacy(name);
    }
}
