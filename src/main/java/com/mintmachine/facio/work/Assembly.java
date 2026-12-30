package com.mintmachine.facio.work;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Mechanical Crafter recipes without the grid: when the items lying around hold every ingredient
 * (one item per filled square of the pattern), they become the result. The biggest recipe that fits
 * wins, so a recipe isn't stolen by a smaller one using some of the same items.
 */
public final class Assembly {
    private Assembly() {}

    public static final ResourceLocation MECHANICAL_CRAFTING =
            ResourceLocation.fromNamespaceAndPath("create", "mechanical_crafting");

    public static int run(Work w) {
        if (!BuiltInRegistries.RECIPE_TYPE.containsKey(MECHANICAL_CRAFTING)) {
            return 0;
        }
        RecipeType<?> type = BuiltInRegistries.RECIPE_TYPE.get(MECHANICAL_CRAFTING);
        @SuppressWarnings({"unchecked", "rawtypes"})
        List<RecipeHolder<?>> all =
                new ArrayList<>((List) w.level.getRecipeManager().getAllRecipesFor((RecipeType) type));
        all.sort(
                Comparator.comparingInt((RecipeHolder<?> h) -> -filled(h.value().getIngredients())));
        int ran = 0;
        boolean progress = true;
        while (w.hasBudget() && progress) {
            progress = false;
            for (RecipeHolder<?> h : all) {
                Recipe<?> r = h.value();
                Map<ItemEntity, Integer> plan = w.items.plan(r.getIngredients());
                if (plan == null || plan.isEmpty()) {
                    continue;
                }
                ItemStack result = r.getResultItem(w.level.registryAccess());
                if (result.isEmpty()) {
                    continue;
                }
                Vec3 at = plan.keySet().iterator().next().position();
                ItemPool.consume(plan);
                w.spend();
                ran++;
                w.drop(List.of(result.copy()), at);
                progress = true;
                break;
            }
        }
        return ran;
    }

    private static int filled(List<Ingredient> ings) {
        int n = 0;
        for (Ingredient i : ings) {
            if (!i.isEmpty()) {
                n++;
            }
        }
        return n;
    }
}
