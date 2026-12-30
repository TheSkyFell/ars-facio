package com.mintmachine.facio.glyph;

import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import com.mintmachine.facio.machine.JobCatalog;
import com.mintmachine.facio.work.ProcessingRunner;
import com.mintmachine.facio.work.ReflectRunners;
import com.mintmachine.facio.work.Work;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.fml.ModList;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A glyph that does a kind of machine work with the machines' own recipes, no machine needed. The recipe
 * types come from {@link JobCatalog}. Most recipes are Create processing recipes; Create Metallurgy's casting
 * and Create Sifter's sifting are run by reflection. Tools a recipe asks for (a knife, a mould, a mesh) must
 * lie among the items.
 */
public class JobEffect extends ArcaneEffect {
    private final int mana;
    private final SpellTier tier;
    private final Set<SpellSchool> schools;
    private final boolean heat;
    private final boolean delayed;
    private final List<String> mods;
    private final String description;

    /**
     * @param delayed whether results take the recipe's processing time to appear, as in the machine
     * @param mods    the glyph is only registered when one of these mods is installed
     */
    public JobEffect(
            String path,
            String name,
            int mana,
            SpellTier tier,
            Set<SpellSchool> schools,
            boolean heat,
            boolean delayed,
            List<String> mods,
            String description) {
        super(pending(path, schools, heat), name);
        PENDING.remove();
        this.mana = mana;
        this.tier = tier;
        this.schools = schools;
        this.heat = heat;
        this.delayed = delayed;
        this.mods = mods;
        this.description = description;
    }

    /**
     * Ars Nouveau's constructor asks for the schools, the compatible augments and their descriptions (which
     * depend on heat) before this class's fields are set, so they are handed over through here first.
     */
    private record Spec(Set<SpellSchool> schools, boolean heat) {}

    private static final ThreadLocal<Spec> PENDING = new ThreadLocal<>();

    private static String pending(String path, Set<SpellSchool> schools, boolean heat) {
        PENDING.set(new Spec(schools, heat));
        return path;
    }

    public boolean available() {
        for (String m : mods) {
            if (ModList.get().isLoaded(m)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean usesHeat() {
        Spec spec = schools == null ? PENDING.get() : null;
        return spec != null ? spec.heat() : heat;
    }

    @Override
    protected int perform(Work work, @Nullable LivingEntity shooter, SpellStats stats, SpellContext context) {
        List<Recipe<?>> recipes = new ArrayList<>();
        for (ResourceLocation t : JobCatalog.INSTANCE.types(getRegistryName())) {
            recipes.addAll(ReflectRunners.recipes(work, t));
        }
        if (recipes.isEmpty()) {
            return 0;
        }
        boolean inWater = work.fluidPos != null
                        && work.level.getFluidState(work.fluidPos.above()).is(FluidTags.WATER)
                || work.level.getFluidState(BlockPos.containing(work.center)).is(FluidTags.WATER);
        int ran = 0;
        boolean progress = true;
        while (work.hasBudget() && progress) {
            progress = false;
            for (Recipe<?> r : recipes) {
                if (!work.hasBudget()) {
                    break;
                }
                boolean done;
                if (r instanceof ProcessingRecipe<?, ?> p) {
                    done = ProcessingRunner.tryOnce(work, p, delayed);
                } else if (ReflectRunners.isCasting(r)) {
                    done = ReflectRunners.castOnce(work, r, delayed);
                } else if (ReflectRunners.isSifting(r)) {
                    done = ReflectRunners.siftOnce(work, r, inWater, delayed);
                } else {
                    done = false;
                }
                if (done) {
                    ran++;
                    progress = true;
                    break;
                }
            }
        }
        return ran;
    }

    @Override
    protected String nothingMessage() {
        return "ars_facio.message.nothing." + getRegistryName().getPath();
    }

    @Override
    protected Set<SpellSchool> getSchools() {
        Spec spec = schools == null ? PENDING.get() : null;
        return spec != null ? spec.schools() : schools;
    }

    @Override
    public SpellTier defaultTier() {
        return tier;
    }

    @Override
    public int getDefaultManaCost() {
        return mana;
    }

    @Override
    public String getBookDescription() {
        return description;
    }
}
