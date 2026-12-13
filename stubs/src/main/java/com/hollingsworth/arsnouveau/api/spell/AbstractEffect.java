package com.hollingsworth.arsnouveau.api.spell;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import java.util.Map;

/** Stub of Ars Nouveau 5.14.0. */
public abstract class AbstractEffect extends AbstractSpellPart {
    public AbstractEffect(ResourceLocation registryName, String name) {
        super(registryName, name);
        throw new AssertionError("stub");
    }

    public void onResolve(HitResult rayTraceResult, Level world, LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        throw new AssertionError("stub");
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        throw new AssertionError("stub");
    }
}
