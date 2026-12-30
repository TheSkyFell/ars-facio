package com.mintmachine.facio.machine;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import org.jetbrains.annotations.Nullable;

/** Several fan processing types tried in order, for one Whirl pairing (two mods' freezing fans, say). */
public final class CompositeFanType implements FanProcessingType {
    private final List<FanProcessingType> types;

    public CompositeFanType(List<FanProcessingType> types) {
        this.types = List.copyOf(types);
    }

    public List<FanProcessingType> types() {
        return types;
    }

    /** The first of the types that can process this stack, or null. */
    @Nullable
    public FanProcessingType childFor(ItemStack stack, Level level) {
        for (FanProcessingType t : types) {
            if (t.canProcess(stack, level)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        return false;
    }

    @Override
    public int getPriority() {
        return types.get(0).getPriority();
    }

    @Override
    public boolean canProcess(ItemStack stack, Level level) {
        for (FanProcessingType t : types) {
            if (t.canProcess(stack, level)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<ItemStack> process(ItemStack stack, Level level) {
        for (FanProcessingType t : types) {
            if (t.canProcess(stack, level)) {
                return t.process(stack, level);
            }
        }
        return null;
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        types.get(0).spawnProcessingParticles(level, pos);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        types.get(0).morphAirFlow(particleAccess, random);
    }

    @Override
    public void affectEntity(Entity entity, Level level) {
        types.get(0).affectEntity(entity, level);
    }
}
