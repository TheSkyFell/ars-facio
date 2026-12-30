package com.mintmachine.facio.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * The fluid containers a spell works with: the block it was cast on and any containers touching it,
 * so a recipe with several fluid results can fill several tanks. Fluids are drawn from and poured
 * into whichever container has or takes them.
 */
public final class FluidAccess {
    private final List<IFluidHandler> handlers;
    private final List<BlockPos> positions;

    private FluidAccess(List<IFluidHandler> handlers, List<BlockPos> positions) {
        this.handlers = handlers;
        this.positions = positions;
    }

    public static FluidAccess none() {
        return new FluidAccess(List.of(), List.of());
    }

    /** The container at pos (on the hit side first) and the ones next to it. */
    public static FluidAccess around(ServerLevel level, BlockPos pos, Direction side) {
        List<IFluidHandler> found = new ArrayList<>();
        List<BlockPos> at = new ArrayList<>();
        Set<IFluidHandler> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        IFluidHandler main = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
        if (main == null) {
            main = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null);
        }
        if (main != null && seen.add(main)) {
            found.add(main);
            at.add(pos);
        }
        if (main != null) {
            for (Direction d : Direction.values()) {
                BlockPos p = pos.relative(d);
                IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, p, d.getOpposite());
                if (h == null) {
                    h = level.getCapability(Capabilities.FluidHandler.BLOCK, p, null);
                }
                if (h != null && seen.add(h) && !sameContents(h, main)) {
                    found.add(h);
                    at.add(p);
                }
            }
        }
        return new FluidAccess(found, at);
    }

    /** A multiblock tank answers for each of its blocks with its own handler; don't count it twice. */
    private static boolean sameContents(IFluidHandler a, IFluidHandler b) {
        if (a.getTanks() != b.getTanks()) {
            return false;
        }
        for (int t = 0; t < a.getTanks(); t++) {
            if (a.getTankCapacity(t) != b.getTankCapacity(t)) {
                return false;
            }
            if (!FluidStack.matches(a.getFluidInTank(t), b.getFluidInTank(t))) {
                return false;
            }
        }
        return a.getClass() == b.getClass()
                && a.getTankCapacity(0) > 0
                && !a.getFluidInTank(0).isEmpty();
    }

    /** Re-finds the containers later (for a process that finishes after the spell). */
    public static FluidAccess at(ServerLevel level, List<BlockPos> positions) {
        List<IFluidHandler> found = new ArrayList<>();
        List<BlockPos> at = new ArrayList<>();
        Set<IFluidHandler> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (BlockPos p : positions) {
            IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, p, null);
            if (h != null && seen.add(h)) {
                found.add(h);
                at.add(p);
            }
        }
        return new FluidAccess(found, at);
    }

    public boolean present() {
        return !handlers.isEmpty();
    }

    public List<BlockPos> positions() {
        return positions;
    }

    /** What the containers hold now, each fluid with the container it is in. */
    public List<Held> contents() {
        List<Held> out = new ArrayList<>();
        for (IFluidHandler h : handlers) {
            for (int t = 0; t < h.getTanks(); t++) {
                FluidStack f = h.getFluidInTank(t);
                if (!f.isEmpty()) {
                    out.add(new Held(h, f.copy()));
                }
            }
        }
        return out;
    }

    public record Held(IFluidHandler handler, FluidStack fluid) {}

    public record Drain(IFluidHandler handler, FluidStack fluid) {}

    /** Plans the fluid ingredients from a snapshot of the contents; null if one can't be met. */
    public List<Drain> plan(List<SizedFluidIngredient> ingredients) {
        List<Drain> drains = new ArrayList<>();
        if (ingredients.isEmpty()) {
            return drains;
        }
        List<Held> left = contents();
        for (SizedFluidIngredient in : ingredients) {
            Held found = null;
            for (Held f : left) {
                if (f.fluid().getAmount() >= in.amount() && in.ingredient().test(f.fluid())) {
                    found = f;
                    break;
                }
            }
            if (found == null) {
                return null;
            }
            FluidStack drain = found.fluid().copyWithAmount(in.amount());
            if (found.handler().drain(drain.copy(), FluidAction.SIMULATE).getAmount() < drain.getAmount()) {
                return null;
            }
            found.fluid().shrink(in.amount());
            drains.add(new Drain(found.handler(), drain));
        }
        return drains;
    }

    public void drain(List<Drain> drains) {
        for (Drain d : drains) {
            d.handler().drain(d.fluid().copy(), FluidAction.EXECUTE);
        }
    }

    /** Puts back what {@link #drain} took, when the recipe turns out to have no room for its results. */
    public void undrain(List<Drain> drains) {
        for (Drain d : drains) {
            d.handler().fill(d.fluid().copy(), FluidAction.EXECUTE);
        }
    }

    /** Drains up to amount of the fluid from any container. */
    public boolean drainExact(FluidStack fluid) {
        for (IFluidHandler h : handlers) {
            if (h.drain(fluid.copy(), FluidAction.SIMULATE).getAmount() >= fluid.getAmount()) {
                h.drain(fluid.copy(), FluidAction.EXECUTE);
                return true;
            }
        }
        return false;
    }

    /** Pours one fluid wholly into one container that takes it all, preferring one already holding it. */
    private IFluidHandler takerFor(FluidStack out) {
        IFluidHandler empty = null;
        for (IFluidHandler h : handlers) {
            if (h.fill(out.copy(), FluidAction.SIMULATE) < out.getAmount()) {
                continue;
            }
            for (int t = 0; t < h.getTanks(); t++) {
                if (FluidStack.isSameFluidSameComponents(h.getFluidInTank(t), out)) {
                    return h;
                }
            }
            if (empty == null) {
                empty = h;
            }
        }
        return empty;
    }

    /** Fills all the stacks or none of them. */
    public boolean fillAll(List<FluidStack> outputs) {
        if (outputs.isEmpty()) {
            return true;
        }
        List<Drain> done = new ArrayList<>();
        for (FluidStack out : outputs) {
            IFluidHandler h = takerFor(out);
            int filled = h == null ? 0 : h.fill(out.copy(), FluidAction.EXECUTE);
            if (filled > 0) {
                done.add(new Drain(h, out.copyWithAmount(filled)));
            }
            if (filled < out.getAmount()) {
                for (Drain d : done) {
                    d.handler().drain(d.fluid().copy(), FluidAction.EXECUTE);
                }
                return false;
            }
        }
        return true;
    }

    /** Fills what fits now; returns what is left over. */
    public List<FluidStack> fillSome(List<FluidStack> outputs) {
        List<FluidStack> left = new ArrayList<>();
        for (FluidStack out : outputs) {
            IFluidHandler h = takerFor(out);
            if (h == null) {
                left.add(out);
            } else {
                h.fill(out.copy(), FluidAction.EXECUTE);
            }
        }
        return left;
    }

    /** Whether each stack would fit somewhere on its own. */
    public boolean canFillAll(List<FluidStack> outputs) {
        for (FluidStack out : outputs) {
            if (takerFor(out) == null) {
                return false;
            }
        }
        return true;
    }

    public List<IFluidHandler> handlers() {
        return handlers;
    }
}
