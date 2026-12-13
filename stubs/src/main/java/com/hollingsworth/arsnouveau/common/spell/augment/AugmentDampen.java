package com.hollingsworth.arsnouveau.common.spell.augment;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;

import java.util.Set;

/** Stub of Ars Nouveau 5.14.0. */
public class AugmentDampen extends AbstractAugment {
    public static AugmentDampen INSTANCE;

    private AugmentDampen() {
        super(null, null);
        throw new AssertionError("stub");
    }

    @Override
    protected int getDefaultManaCost() {
        throw new AssertionError("stub");
    }

    @Override
    protected Set<com.hollingsworth.arsnouveau.api.spell.AbstractAugment> getCompatibleAugments() {
        throw new AssertionError("stub");
    }
}
