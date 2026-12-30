package com.mintmachine.facio.work;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** The item entities a spell works on. Items are taken from the entities' stacks as recipes run. */
public final class ItemPool {
    private final List<ItemEntity> entities;

    public ItemPool(List<ItemEntity> entities) {
        this.entities = new ArrayList<>(entities);
    }

    public List<ItemEntity> live() {
        List<ItemEntity> out = new ArrayList<>();
        for (ItemEntity e : entities) {
            if (e.isAlive() && !e.getItem().isEmpty()) {
                out.add(e);
            }
        }
        return out;
    }

    public boolean isEmpty() {
        return live().isEmpty();
    }

    /** Plans one unit for each ingredient (an empty ingredient needs nothing). Null when something is missing. */
    public Map<ItemEntity, Integer> plan(List<Ingredient> ingredients) {
        List<Predicate<ItemStack>> reqs = new ArrayList<>();
        for (Ingredient i : ingredients) {
            if (!i.isEmpty()) {
                reqs.add(i);
            }
        }
        return planFor(reqs);
    }

    public Map<ItemEntity, Integer> planFor(List<Predicate<ItemStack>> reqs) {
        List<Matcher.Slot<ItemEntity>> pool = new ArrayList<>();
        for (ItemEntity e : live()) {
            pool.add(new Matcher.Slot<>(e, e.getItem().getCount()));
        }
        if (reqs.isEmpty()) {
            return new IdentityHashMap<>();
        }
        return Matcher.assign(reqs, pool, ItemEntity::getItem);
    }

    /** True if some live stack matches, without taking anything (tools, moulds, meshes). */
    public ItemEntity find(Predicate<ItemStack> test) {
        for (ItemEntity e : live()) {
            if (test.test(e.getItem())) {
                return e;
            }
        }
        return null;
    }

    public static void consume(Map<ItemEntity, Integer> plan) {
        for (var e : plan.entrySet()) {
            ItemStack stack = e.getKey().getItem().copy();
            stack.shrink(e.getValue());
            if (stack.isEmpty()) {
                e.getKey().discard();
            } else {
                e.getKey().setItem(stack);
            }
        }
    }

    /** Takes one unit of the given entity's stack and returns it (count 1). */
    public static ItemStack takeOne(ItemEntity e) {
        ItemStack stack = e.getItem().copy();
        ItemStack one = stack.split(1);
        if (stack.isEmpty()) {
            e.discard();
        } else {
            e.setItem(stack);
        }
        return one;
    }
}
