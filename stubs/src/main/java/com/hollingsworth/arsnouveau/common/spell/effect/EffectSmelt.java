package com.hollingsworth.arsnouveau.common.spell.effect;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractEffect;

import java.util.Set;

/** Stub of Ars Nouveau 5.14.0. */
public class EffectSmelt extends AbstractEffect {
    public static EffectSmelt INSTANCE;

    private EffectSmelt() {
        super(null, null);
        throw new AssertionError("stub");
    }

    @Override
    protected int getDefaultManaCost() {
        throw new AssertionError("stub");
    }

    @Override
    protected Set<AbstractAugment> getCompatibleAugments() {
        throw new AssertionError("stub");
    }
}
