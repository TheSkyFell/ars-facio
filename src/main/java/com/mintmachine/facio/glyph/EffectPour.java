package com.mintmachine.facio.glyph;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAOE;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentDampen;
import com.mintmachine.facio.work.Spout;
import com.mintmachine.facio.work.Work;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Set;

/** Create's spout (and, with Dampen, its item drain), with the fluid container the spell hits as the tank. */
public class EffectPour extends ArcaneEffect {
    public static final EffectPour INSTANCE = new EffectPour();

    private EffectPour() {
        super("glyph_pour", "Pour");
    }

    @Override
    protected int perform(Work work, @Nullable LivingEntity shooter, SpellStats stats, SpellContext context) {
        return stats.getBuffCount(AugmentDampen.INSTANCE) > 0 ? Spout.drain(work) : Spout.fill(work);
    }

    @Override
    protected String nothingMessage() {
        return "ars_facio.message.nothing.glyph_pour";
    }

    @Override
    protected Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf(AugmentAOE.INSTANCE, AugmentDampen.INSTANCE);
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        super.addAugmentDescriptions(map);
        map.put(AugmentDampen.INSTANCE, "Empties the items into the container instead, like an Item Drain");
    }

    @Override
    protected Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.MANIPULATION, SpellSchools.ELEMENTAL_WATER);
    }

    @Override
    public int getDefaultManaCost() {
        return 30;
    }

    @Override
    public String getBookDescription() {
        return "Cast on a fluid container (a tank, basin or similar): items lying around it are filled from it exactly"
                + " as a Spout would fill them. With Dampen, they are emptied into it as an Item Drain would.";
    }
}
