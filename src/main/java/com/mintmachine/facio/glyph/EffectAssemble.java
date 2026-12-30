package com.mintmachine.facio.glyph;

import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import com.mintmachine.facio.work.Assembly;
import com.mintmachine.facio.work.Work;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

/** Mechanical Crafter recipes without the grid. */
public class EffectAssemble extends ArcaneEffect {
    public static final EffectAssemble INSTANCE = new EffectAssemble();

    private EffectAssemble() {
        super("glyph_assemble", "Assemble");
    }

    @Override
    protected int perform(Work work, @Nullable LivingEntity shooter, SpellStats stats, SpellContext context) {
        return Assembly.run(work);
    }

    @Override
    protected String nothingMessage() {
        return "ars_facio.message.nothing.glyph_assemble";
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.THREE;
    }

    @Override
    public int getDefaultManaCost() {
        return 100;
    }

    @Override
    public String getBookDescription() {
        return "Crafts a Mechanical Crafter recipe from the items lying around the target, without the grid: one item"
                + " for each filled square of the pattern. The biggest recipe the items can make comes first.";
    }
}
