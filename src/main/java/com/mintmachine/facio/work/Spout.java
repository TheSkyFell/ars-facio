package com.mintmachine.facio.work;

import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import net.createmod.catnip.data.Pair;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import java.util.List;

/**
 * Create's own spout and item drain logic, with the spell's target container as the tank: filling
 * recipes, potions, bottles, buckets and anything else Create can fill or empty.
 */
public final class Spout {
    private Spout() {}

    public static int fill(Work w) {
        int ran = 0;
        if (!w.fluids.present()) {
            return 0;
        }
        for (ItemEntity e : w.items.live()) {
            while (w.hasBudget() && e.isAlive() && !e.getItem().isEmpty()) {
                ItemStack one = e.getItem().copyWithCount(1);
                if (!FillingBySpout.canItemBeFilled(w.level, one)) {
                    break;
                }
                boolean filled = false;
                for (FluidAccess.Held held : w.fluids.contents()) {
                    FluidStack available = held.fluid();
                    int need = FillingBySpout.getRequiredAmountForItem(w.level, one, available.copy());
                    if (need <= 0 || need > available.getAmount()) {
                        continue;
                    }
                    FluidStack drain = available.copyWithAmount(need);
                    if (held.handler().drain(drain.copy(), FluidAction.SIMULATE).getAmount() < need) {
                        continue;
                    }
                    ItemStack result = FillingBySpout.fillItem(w.level, need, one.copy(), available.copy());
                    if (result.isEmpty()) {
                        continue;
                    }
                    held.handler().drain(drain, FluidAction.EXECUTE);
                    Vec3 at = e.position();
                    ItemPool.takeOne(e);
                    w.spend();
                    ran++;
                    w.drop(List.of(result), at);
                    filled = true;
                    break;
                }
                if (!filled) {
                    break;
                }
            }
        }
        return ran;
    }

    public static int drain(Work w) {
        int ran = 0;
        if (!w.fluids.present()) {
            return 0;
        }
        for (ItemEntity e : w.items.live()) {
            while (w.hasBudget() && e.isAlive() && !e.getItem().isEmpty()) {
                ItemStack one = e.getItem().copyWithCount(1);
                if (!GenericItemEmptying.canItemBeEmptied(w.level, one)) {
                    break;
                }
                Pair<FluidStack, ItemStack> sim = GenericItemEmptying.emptyItem(w.level, one.copy(), true);
                FluidStack fluid = sim.getFirst();
                if (fluid.isEmpty() || !w.fluids.canFillAll(List.of(fluid))) {
                    break;
                }
                Pair<FluidStack, ItemStack> done = GenericItemEmptying.emptyItem(w.level, one.copy(), false);
                if (!w.fluids.fillAll(List.of(done.getFirst().copy()))) {
                    break;
                }
                Vec3 at = e.position();
                ItemPool.takeOne(e);
                w.spend();
                ran++;
                w.drop(List.of(done.getSecond()), at);
            }
        }
        return ran;
    }
}
