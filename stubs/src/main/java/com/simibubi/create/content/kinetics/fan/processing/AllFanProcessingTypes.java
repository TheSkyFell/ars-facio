package com.simibubi.create.content.kinetics.fan.processing;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Stub of Create 6.0.10. */
public class AllFanProcessingTypes {
    public static final BlastingType BLASTING = null;
    public static final HauntingType HAUNTING = null;
    public static final SmokingType SMOKING = null;
    public static final SplashingType SPLASHING = null;

    public static FanProcessingType parseLegacy(String name) {
        throw new AssertionError("stub");
    }

    public static class BlastingType implements FanProcessingType {
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            throw new AssertionError("stub");
        }

        @Override
        public int getPriority() {
            throw new AssertionError("stub");
        }

        @Override
        public boolean canProcess(ItemStack stack, Level level) {
            throw new AssertionError("stub");
        }

        @Override
        public List<ItemStack> process(ItemStack stack, Level level) {
            throw new AssertionError("stub");
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            throw new AssertionError("stub");
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            throw new AssertionError("stub");
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
            throw new AssertionError("stub");
        }
    }

    public static class HauntingType implements FanProcessingType {
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            throw new AssertionError("stub");
        }

        @Override
        public int getPriority() {
            throw new AssertionError("stub");
        }

        @Override
        public boolean canProcess(ItemStack stack, Level level) {
            throw new AssertionError("stub");
        }

        @Override
        public List<ItemStack> process(ItemStack stack, Level level) {
            throw new AssertionError("stub");
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            throw new AssertionError("stub");
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            throw new AssertionError("stub");
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
            throw new AssertionError("stub");
        }
    }

    public static class SmokingType implements FanProcessingType {
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            throw new AssertionError("stub");
        }

        @Override
        public int getPriority() {
            throw new AssertionError("stub");
        }

        @Override
        public boolean canProcess(ItemStack stack, Level level) {
            throw new AssertionError("stub");
        }

        @Override
        public List<ItemStack> process(ItemStack stack, Level level) {
            throw new AssertionError("stub");
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            throw new AssertionError("stub");
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            throw new AssertionError("stub");
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
            throw new AssertionError("stub");
        }
    }

    public static class SplashingType implements FanProcessingType {
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            throw new AssertionError("stub");
        }

        @Override
        public int getPriority() {
            throw new AssertionError("stub");
        }

        @Override
        public boolean canProcess(ItemStack stack, Level level) {
            throw new AssertionError("stub");
        }

        @Override
        public List<ItemStack> process(ItemStack stack, Level level) {
            throw new AssertionError("stub");
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            throw new AssertionError("stub");
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            throw new AssertionError("stub");
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
            throw new AssertionError("stub");
        }
    }
}
