package com.hollingsworth.arsnouveau.api.spell;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;

/** Stub of Ars Nouveau 5.14.0. */
public abstract class AbstractSpellPart {
    public AbstractSpellPart(ResourceLocation registryName, String name) {
        throw new AssertionError("stub");
    }

    public ResourceLocation getRegistryName() {
        throw new AssertionError("stub");
    }

    protected abstract int getDefaultManaCost();

    public SpellTier defaultTier() {
        throw new AssertionError("stub");
    }

    protected abstract Set<AbstractAugment> getCompatibleAugments();

    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        throw new AssertionError("stub");
    }

    protected Set<AbstractAugment> augmentSetOf(AbstractAugment... augments) {
        throw new AssertionError("stub");
    }

    protected Set<SpellSchool> getSchools() {
        throw new AssertionError("stub");
    }

    @SafeVarargs
    protected final <T> Set<T> setOf(T... values) {
        throw new AssertionError("stub");
    }

    public String getBookDescription() {
        throw new AssertionError("stub");
    }
}
