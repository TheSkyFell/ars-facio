package com.mintmachine.facio.work;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Conditions some add-on recipes have besides their ingredients, read by reflection so this mod
 * doesn't need those mods to build:
 * - Create Slice & Dice cutting needs a matching tool (a knife), which the Slicer wears down by 1;
 * - Create: Diesel Generators compression moulding needs a Mould of the right shape, which stays.
 * The tool or mould has to lie among the spell's items.
 */
public final class Extras {
    private Extras() {}

    /** What to do once the recipe runs (wear a tool down); nothing for most recipes. */
    public interface Check {
        void apply();
    }

    private static final Check NONE = () -> {};
    private static final Map<Class<?>, Optional<Method>> TOOL = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Optional<Field>> MOLD = new ConcurrentHashMap<>();
    private static DataComponentType<?> moldComponent;
    private static boolean moldLooked;

    /** @return null if the recipe's extra conditions aren't met here. */
    public static Check check(Work w, Recipe<?> r) {
        String cls = r.getClass().getName();
        if (cls.startsWith("com.possible_triangle.sliceanddice.")) {
            return tool(w, r);
        }
        if (cls.startsWith("com.jesz.createdieselgenerators.") && cls.endsWith("CompressionMoldingRecipe")) {
            return mold(w, r);
        }
        return NONE;
    }

    private static Check tool(Work w, Recipe<?> r) {
        Ingredient tool = null;
        try {
            Method params = TOOL.computeIfAbsent(r.getClass(), c -> Optional.ofNullable(find(c, "getParams")))
                    .orElse(null);
            Object p = params == null ? null : params.invoke(r);
            if (p != null) {
                Method get = p.getClass().getMethod("getTool");
                tool = (Ingredient) get.invoke(p);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
        if (tool == null || tool.isEmpty()) {
            return NONE;
        }
        Ingredient need = tool;
        ItemEntity holder = w.items.find(need::test);
        if (holder == null) {
            return null;
        }
        return () -> {
            ItemStack stack = holder.getItem().copy();
            if (stack.isDamageableItem()) {
                stack.setDamageValue(stack.getDamageValue() + 1);
                if (stack.getDamageValue() >= stack.getMaxDamage()) {
                    stack = ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                holder.discard();
            } else {
                holder.setItem(stack);
            }
        };
    }

    private static Check mold(Work w, Recipe<?> r) {
        try {
            Field f = MOLD.computeIfAbsent(r.getClass(), c -> {
                        try {
                            return Optional.of(c.getField("moldType"));
                        } catch (NoSuchFieldException e) {
                            return Optional.empty();
                        }
                    })
                    .orElse(null);
            Object type = f == null ? null : f.get(r);
            if (type == null) {
                return NONE;
            }
            ResourceLocation id =
                    (ResourceLocation) type.getClass().getMethod("getId").invoke(type);
            DataComponentType<?> component = moldComponent();
            if (component == null) {
                return null;
            }
            ItemEntity mould = w.items.find(s -> id.equals(s.get(component)));
            return mould == null ? null : NONE;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static DataComponentType<?> moldComponent() {
        if (!moldLooked) {
            moldLooked = true;
            for (var e : BuiltInRegistries.DATA_COMPONENT_TYPE.entrySet()) {
                ResourceLocation key = e.getKey().location();
                if (key.getNamespace().equals("createdieselgenerators")
                        && key.getPath().contains("mold")) {
                    moldComponent = e.getValue();
                    break;
                }
            }
        }
        return moldComponent;
    }

    private static Method find(Class<?> c, String name) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == 0) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }
}
