package com.hollingsworth.arsnouveau.common.spell.augment;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;

import java.util.Set;

/** Stub of Ars Nouveau 5.14.0. */
public class AugmentAOE extends AbstractAugment {
    public static AugmentAOE INSTANCE;

    private AugmentAOE() {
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
