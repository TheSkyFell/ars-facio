package com.mintmachine.facio.work;

import com.mintmachine.facio.entity.ArcaneProcessEntity;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * Everything one spell cast works with: the items lying around the target, the fluid container it
 * was cast on, the heat the spell supplies, and how many operations it may still run.
 */
public final class Work {
    public final ServerLevel level;
    public final Vec3 center;
    public final ItemPool items;
    public final FluidAccess fluids;
    /** The block the spell hit (null for an entity), for reading the world around it. */
    public final BlockPos fluidPos;

    public final HeatCondition heat;
    public final RandomSource random;
    private int budget;
    private int done;

    public Work(
            ServerLevel level,
            Vec3 center,
            ItemPool items,
            FluidAccess fluids,
            BlockPos fluidPos,
            HeatCondition heat,
            int budget) {
        this.level = level;
        this.center = center;
        this.items = items;
        this.fluids = fluids;
        this.fluidPos = fluidPos;
        this.heat = heat;
        this.random = level.getRandom();
        this.budget = budget;
    }

    public boolean hasBudget() {
        return budget > 0;
    }

    public void spend() {
        budget--;
        done++;
    }

    public int done() {
        return done;
    }

    /** Whether the heat this spell supplies is enough (superheated also covers heated, as with a Blaze Burner). */
    public boolean heatOk(HeatCondition required) {
        if (required == null || required == HeatCondition.NONE) {
            return true;
        }
        if (required == HeatCondition.HEATED) {
            return heat == HeatCondition.HEATED || heat == HeatCondition.SUPERHEATED;
        }
        return heat == HeatCondition.SUPERHEATED;
    }

    /** Drops results near where their input lay. */
    public void drop(List<ItemStack> stacks, Vec3 at) {
        for (ItemStack s : stacks) {
            if (s.isEmpty()) {
                continue;
            }
            ItemEntity e = new ItemEntity(level, at.x, at.y, at.z, s.copy());
            e.setDeltaMovement(0, 0.15, 0);
            level.addFreshEntity(e);
        }
    }

    /**
     * Hands finished work back: at once for quick recipes, or after the recipe's processing time
     * (in ticks) through a lingering arcane process, as the machine would take.
     */
    public void output(List<ItemStack> stacks, List<FluidStack> fluidsOut, Vec3 at, int ticks) {
        if (ticks <= 20 && fluidsOut.isEmpty()) {
            drop(stacks, at);
            return;
        }
        if (ticks <= 20 && fluids.fillAll(fluidsOut)) {
            drop(stacks, at);
            return;
        }
        level.addFreshEntity(
                ArcaneProcessEntity.create(level, at, stacks, fluidsOut, fluids.positions(), Math.max(ticks, 1)));
    }
}
