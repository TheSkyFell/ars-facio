package com.mintmachine.facio.entity;

import com.mintmachine.facio.ArsFacio;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import com.mintmachine.facio.work.FluidAccess;

import java.util.ArrayList;
import java.util.List;

/**
 * Work in progress for a spell that emulates a slow machine: holds the results until the recipe's
 * processing time has passed, then drops the items and pours the fluids into the containers the
 * spell used (any fluid that doesn't fit waits until there is room). Saved with the chunk like any entity.
 */
public class ArcaneProcessEntity extends Entity {
    private final List<ItemStack> items = new ArrayList<>();
    private final List<FluidStack> fluids = new ArrayList<>();
    private final List<BlockPos> fluidPositions = new ArrayList<>();
    private int remaining;

    public ArcaneProcessEntity(EntityType<? extends ArcaneProcessEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static ArcaneProcessEntity create(
            ServerLevel level,
            Vec3 at,
            List<ItemStack> items,
            List<FluidStack> fluids,
            List<BlockPos> fluidPositions,
            int ticks) {
        ArcaneProcessEntity e = new ArcaneProcessEntity(ArsFacio.PROCESS.get(), level);
        e.setPos(at.x, at.y, at.z);
        for (ItemStack s : items) {
            if (!s.isEmpty()) {
                e.items.add(s.copy());
            }
        }
        for (FluidStack f : fluids) {
            if (!f.isEmpty()) {
                e.fluids.add(f.copy());
            }
        }
        e.fluidPositions.addAll(fluidPositions);
        e.remaining = ticks;
        return e;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        if (remaining > 0) {
            remaining--;
            if (remaining % 10 == 0) {
                server.sendParticles(ParticleTypes.ENCHANT, getX(), getY() + 0.3, getZ(), 4, 0.25, 0.2, 0.25, 0.4);
            }
            return;
        }
        if (!items.isEmpty()) {
            for (ItemStack s : items) {
                ItemEntity drop = new ItemEntity(server, getX(), getY(), getZ(), s);
                drop.setDeltaMovement(0, 0.15, 0);
                server.addFreshEntity(drop);
            }
            items.clear();
            server.sendParticles(ParticleTypes.WITCH, getX(), getY() + 0.3, getZ(), 8, 0.25, 0.25, 0.25, 0.1);
        }
        if (!fluids.isEmpty()) {
            // fluids that don't fit wait here until there is room
            if (tickCount % 20 != 0) {
                return;
            }
            List<FluidStack> left = FluidAccess.at(server, fluidPositions).fillSome(fluids);
            fluids.clear();
            fluids.addAll(left);
            if (!fluids.isEmpty()) {
                return;
            }
        }
        discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        items.clear();
        fluids.clear();
        var provider = registryAccess();
        for (Tag t : tag.getList("Items", Tag.TAG_COMPOUND)) {
            ItemStack.parse(provider, t).ifPresent(items::add);
        }
        for (Tag t : tag.getList("Fluids", Tag.TAG_COMPOUND)) {
            FluidStack.parse(provider, t).ifPresent(fluids::add);
        }
        fluidPositions.clear();
        for (Tag t : tag.getList("FluidPositions", Tag.TAG_INT_ARRAY)) {
            NbtUtils.readBlockPos(wrap(t), "P").ifPresent(fluidPositions::add);
        }
        remaining = tag.getInt("Remaining");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        var provider = registryAccess();
        ListTag il = new ListTag();
        for (ItemStack s : items) {
            il.add(s.save(provider));
        }
        tag.put("Items", il);
        ListTag fl = new ListTag();
        for (FluidStack f : fluids) {
            fl.add(f.save(provider));
        }
        tag.put("Fluids", fl);
        ListTag pl = new ListTag();
        for (BlockPos p : fluidPositions) {
            pl.add(NbtUtils.writeBlockPos(p));
        }
        tag.put("FluidPositions", pl);
        tag.putInt("Remaining", remaining);
    }

    private static CompoundTag wrap(Tag t) {
        CompoundTag c = new CompoundTag();
        c.put("P", t);
        return c;
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
