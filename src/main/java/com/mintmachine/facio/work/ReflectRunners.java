package com.mintmachine.facio.work;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Machines whose recipes don't build on Create's ProcessingRecipe, run through the recipes' own
 * public getters (by reflection, so those mods aren't needed to build):
 * - Create: Metallurgy's casting table and casting basin: fluid from the target container, poured
 *   into a mould lying among the items (kept unless the recipe uses the mould up);
 * - Create Sifter: the input with a mesh lying among the items (the mesh stays); the brass recipes
 *   need a Brass Sifter, and the waterlogged ones a sifter standing in water (cast on water).
 */
public final class ReflectRunners {
    private ReflectRunners() {}

    public static List<Recipe<?>> recipes(Work w, ResourceLocation typeId) {
        RecipeManager manager = w.level.getRecipeManager();
        // spells resolve on the server thread; the cache starts over whenever the recipes are reloaded
        if (cacheOwner.get() != manager) {
            CACHE.clear();
            cacheOwner = new WeakReference<>(manager);
        }
        return CACHE.computeIfAbsent(typeId, id -> find(manager, id));
    }

    private static final Map<ResourceLocation, List<Recipe<?>>> CACHE = new HashMap<>();
    private static WeakReference<RecipeManager> cacheOwner = new WeakReference<>(null);

    /**
     * Recipes by recipe type id; when no recipes are filed under that type, by serializer id instead. Some
     * mods (Create Sifter) file their recipes under a type object that isn't the registered one.
     */
    private static List<Recipe<?>> find(RecipeManager manager, ResourceLocation id) {
        List<Recipe<?>> out = new ArrayList<>();
        if (BuiltInRegistries.RECIPE_TYPE.containsKey(id)) {
            RecipeType<?> type = BuiltInRegistries.RECIPE_TYPE.get(id);
            @SuppressWarnings({"unchecked", "rawtypes"})
            List<RecipeHolder<?>> all = (List) manager.getAllRecipesFor((RecipeType) type);
            for (RecipeHolder<?> h : all) {
                out.add(h.value());
            }
        }
        if (out.isEmpty() && BuiltInRegistries.RECIPE_SERIALIZER.containsKey(id)) {
            RecipeSerializer<?> serializer = BuiltInRegistries.RECIPE_SERIALIZER.get(id);
            for (RecipeHolder<?> h : manager.getRecipes()) {
                if (h.value().getSerializer() == serializer) {
                    out.add(h.value());
                }
            }
        }
        return List.copyOf(out);
    }

    public static boolean isCasting(Recipe<?> r) {
        return r.getClass().getName().startsWith("fr.lucreeper74.createmetallurgy.")
                && has(r, "getFluidIngredient")
                && has(r, "isMoldConsumed");
    }

    public static boolean isSifting(Recipe<?> r) {
        return r.getClass().getName().startsWith("com.oierbravo.createsifter.")
                && has(r, "getMesh")
                && has(r, "getInput");
    }

    /** Metallurgy casting, once. */
    public static boolean castOnce(Work w, Recipe<?> r, boolean delayed) {
        try {
            SizedFluidIngredient fluid = (SizedFluidIngredient) call(r, "getFluidIngredient");
            Ingredient mold = (Ingredient) call(r, "getIngredient");
            boolean consumed = (Boolean) call(r, "isMoldConsumed");
            int ticks = ((Number) call(r, "getProcessingDuration")).intValue();
            ItemStack result = r.getResultItem(w.level.registryAccess());
            if (result.isEmpty()) {
                return false;
            }
            List<FluidAccess.Drain> drains = w.fluids.plan(fluid == null ? List.of() : List.of(fluid));
            if (drains == null || drains.isEmpty()) {
                return false;
            }
            Map<ItemEntity, Integer> plan = new IdentityHashMap<>();
            ItemEntity moldHolder = null;
            if (mold != null && !mold.isEmpty()) {
                moldHolder = w.items.find(mold::test);
                if (moldHolder == null) {
                    return false;
                }
                if (consumed) {
                    plan.put(moldHolder, 1);
                }
            }
            w.fluids.drain(drains);
            ItemPool.consume(plan);
            w.spend();
            w.output(
                    List.of(result.copy()),
                    List.of(),
                    moldHolder != null ? moldHolder.position() : w.center,
                    delayed ? ticks : 0);
            return true;
        } catch (ReflectiveOperationException | ClassCastException e) {
            return false;
        }
    }

    /**
     * Create Sifter, once. Every recipe is allowed, brass-sifter ones included (none in the pack need it on
     * 12-13). Waterlogged recipes need the target to be in water, and the others need it not to be.
     */
    public static boolean siftOnce(Work w, Recipe<?> r, boolean inWater, boolean delayed) {
        try {
            Ingredient input = (Ingredient) call(r, "getInput");
            ItemStack mesh = (ItemStack) call(r, "getMesh");
            boolean waterlogged = Boolean.TRUE.equals(call(r, "isWaterlogged"));
            int ticks = ((Number) call(r, "getProcessingTime")).intValue();
            if (waterlogged != inWater) {
                return false;
            }
            if (mesh != null && !mesh.isEmpty() && w.items.find(s -> ItemStack.isSameItem(s, mesh)) == null) {
                return false;
            }
            ItemEntity in = w.items.find(input::test);
            if (in == null) {
                return false;
            }
            Vec3Holder at = new Vec3Holder(in);
            ItemPool.takeOne(in);
            @SuppressWarnings("unchecked")
            List<ItemStack> results = (List<ItemStack>)
                    r.getClass().getMethod("rollResults", RandomSource.class).invoke(r, w.random);
            w.spend();
            w.output(results, List.of(), at.pos, delayed ? ticks : 0);
            return true;
        } catch (ReflectiveOperationException | ClassCastException e) {
            return false;
        }
    }

    private record Vec3Holder(Vec3 pos) {
        Vec3Holder(ItemEntity e) {
            this(e.position());
        }
    }

    private static boolean has(Object o, String method) {
        try {
            o.getClass().getMethod(method);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Object call(Object o, String method) throws ReflectiveOperationException {
        Method m = o.getClass().getMethod(method);
        return m.invoke(o);
    }
}
