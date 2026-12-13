package com.hollingsworth.arsnouveau.api.spell;

import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.IWrappedCaster;
import net.minecraft.world.entity.LivingEntity;

/** Stub of Ars Nouveau 5.14.0. */
public class SpellContext implements Cloneable {
    public AbstractSpellPart nextPart() {
        throw new AssertionError("stub");
    }

    public boolean hasNextPart() {
        throw new AssertionError("stub");
    }

    public LivingEntity getUnwrappedCaster() {
        throw new AssertionError("stub");
    }

    public IWrappedCaster getCaster() {
        throw new AssertionError("stub");
    }

    public int getCurrentIndex() {
        throw new AssertionError("stub");
    }

    public void setCurrentIndex(int index) {
        throw new AssertionError("stub");
    }

    public Spell getSpell() {
        throw new AssertionError("stub");
    }
}
