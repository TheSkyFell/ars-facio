package com.simibubi.create.content.processing.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

/** Stub of Create 6.0.10. */
public abstract class ProcessingRecipe<I extends RecipeInput, P extends ProcessingRecipeParams> implements Recipe<I> {
    @Override
    public NonNullList<Ingredient> getIngredients() {
        throw new AssertionError("stub");
    }

    public NonNullList<SizedFluidIngredient> getFluidIngredients() {
        throw new AssertionError("stub");
    }

    public NonNullList<FluidStack> getFluidResults() {
        throw new AssertionError("stub");
    }

    public List<ItemStack> rollResults(RandomSource randomSource) {
        throw new AssertionError("stub");
    }

    public int getProcessingDuration() {
        throw new AssertionError("stub");
    }

    public HeatCondition getRequiredHeat() {
        throw new AssertionError("stub");
    }
}
