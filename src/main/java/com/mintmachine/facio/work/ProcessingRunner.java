package com.mintmachine.facio.work;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Runs Create-style processing recipes (Create's own and every add-on that builds on Create's
 * ProcessingRecipe) on the items around a spell's target: same ingredients, same fluids, same heat,
 * same rolled results as the machine.
 */
public final class ProcessingRunner {
    private ProcessingRunner() {}

    /** The processing recipes of one recipe type, or none if the type doesn't exist in this pack. */
    public static List<ProcessingRecipe<?, ?>> recipes(Work w, ResourceLocation typeId) {
        List<ProcessingRecipe<?, ?>> out = new ArrayList<>();
        for (Recipe<?> r : ReflectRunners.recipes(w, typeId)) {
            if (r instanceof ProcessingRecipe<?, ?> p) {
                out.add(p);
            }
        }
        return out;
    }

    /**
     * Runs the recipes until the items, fluids or the spell's budget run out.
     * @param delayed whether results wait for the recipe's processing time (add-on machines) or come at once.
     * @return how many operations ran
     */
    public static int run(Work w, List<ProcessingRecipe<?, ?>> recipes, boolean delayed) {
        int ran = 0;
        boolean progress = true;
        while (w.hasBudget() && progress) {
            progress = false;
            for (ProcessingRecipe<?, ?> r : recipes) {
                if (!w.hasBudget()) {
                    break;
                }
                if (tryOnce(w, r, delayed)) {
                    ran++;
                    progress = true;
                    break;
                }
            }
        }
        return ran;
    }

    /** Runs one recipe once if everything it needs is there. */
    public static boolean tryOnce(Work w, ProcessingRecipe<?, ?> r, boolean delayed) {
        if (!w.heatOk(r.getRequiredHeat())) {
            return false;
        }
        List<Ingredient> ings = r.getIngredients();
        boolean needsItems = ings.stream().anyMatch(i -> !i.isEmpty());
        if (!needsItems && r.getFluidIngredients().isEmpty()) {
            return false;
        }
        // the recipe's extra conditions that aren't ingredients (a knife for Slice & Dice, a mould for Diesel
        // Generators)
        Extras.Check extra = Extras.check(w, r);
        if (extra == null) {
            return false;
        }
        Map<ItemEntity, Integer> plan = w.items.plan(ings);
        if (plan == null) {
            return false;
        }
        List<FluidAccess.Drain> drains = w.fluids.plan(r.getFluidIngredients());
        if (drains == null) {
            return false;
        }
        List<FluidStack> fluidOut = new ArrayList<>();
        for (FluidStack f : r.getFluidResults()) {
            if (!f.isEmpty()) {
                fluidOut.add(f.copy());
            }
        }
        if (!fluidOut.isEmpty() && !w.fluids.present()) {
            return false;
        }
        Vec3 at = plan.isEmpty() ? w.center : plan.keySet().iterator().next().position();
        // like a machine, empty the inputs first: a fluid can then turn into another in the same container
        w.fluids.drain(drains);
        if (delayed && r.getProcessingDuration() > 20) {
            if (!w.fluids.canFillAll(fluidOut)) {
                w.fluids.undrain(drains);
                return false;
            }
        } else if (!w.fluids.fillAll(fluidOut)) {
            w.fluids.undrain(drains);
            return false;
        } else {
            fluidOut = List.of();
        }
        ItemPool.consume(plan);
        extra.apply();
        List<ItemStack> results = r.rollResults(w.random);
        w.spend();
        w.output(results, fluidOut, at, delayed ? r.getProcessingDuration() : 0);
        return true;
    }
}
