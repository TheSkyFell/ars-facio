package com.mintmachine.facio.glyph;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractEffect;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAOE;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectSmelt;
import com.mintmachine.facio.ArsFacio;
import com.mintmachine.facio.work.FluidAccess;
import com.mintmachine.facio.work.ItemPool;
import com.mintmachine.facio.work.Work;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Base for this mod's glyphs: gathers the item entities around the target (like Ars Technica's
 * processing glyphs), the fluid container the spell hit, and the heat the spell supplies
 * (Ars Technica's Superheat augment: superheated; Smelt right after the glyph: heated).
 */
public abstract class ArcaneEffect extends AbstractEffect {
    public static final ResourceLocation SUPERHEAT =
            ResourceLocation.fromNamespaceAndPath("ars_technica", "glyph_superheat");

    protected ArcaneEffect(String path, String name) {
        super(ResourceLocation.fromNamespaceAndPath(ArsFacio.MOD_ID, path), name);
    }

    /** Whether this glyph reads heat from Superheat or a following Smelt. */
    protected boolean usesHeat() {
        return false;
    }

    /** Runs the work; returns how many operations ran. */
    protected abstract int perform(Work work, @Nullable LivingEntity shooter, SpellStats stats, SpellContext context);

    /** Shown to the caster when nothing could be done. */
    protected abstract String nothingMessage();

    @Override
    public void onResolve(
            HitResult hit,
            Level world,
            @Nullable LivingEntity shooter,
            SpellStats stats,
            SpellContext context,
            SpellResolver resolver) {
        if (!(world instanceof ServerLevel level)) {
            return;
        }
        Vec3 location = hit.getLocation();
        BlockPos fluidPos = null;
        FluidAccess fluids = FluidAccess.none();
        if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
            fluidPos = bhr.getBlockPos();
            fluids = FluidAccess.around(level, fluidPos, bhr.getDirection());
            location = Vec3.atCenterOf(fluidPos).add(0, 0.5, 0);
        } else if (hit instanceof EntityHitResult ehr) {
            location = ehr.getEntity().position();
        }
        double reach = 1.5 + stats.getAoeMultiplier();
        List<ItemEntity> entities =
                level.getEntitiesOfClass(ItemEntity.class, new AABB(location, location).inflate(reach));
        int budget = 8 + 8 * stats.getBuffCount(AugmentAOE.INSTANCE);
        HeatCondition heat = usesHeat() ? suppliedHeat(stats, context) : HeatCondition.NONE;
        Work work = new Work(level, location, new ItemPool(entities), fluids, fluidPos, heat, budget);
        int ran = perform(work, shooter, stats, context);
        if (ran > 0) {
            level.sendParticles(
                    ParticleTypes.ENCHANT,
                    location.x,
                    location.y + 0.5,
                    location.z,
                    12,
                    reach / 2,
                    0.3,
                    reach / 2,
                    0.5);
        } else if (shooter instanceof Player player) {
            player.displayClientMessage(Component.translatable(nothingMessage()), true);
        }
    }

    /** Superheat augment: superheated. Otherwise a Smelt straight after this glyph (which it then uses up): heated. */
    protected static HeatCondition suppliedHeat(SpellStats stats, SpellContext context) {
        AbstractSpellPart superheat = GlyphRegistry.getSpellPart(SUPERHEAT);
        if (superheat instanceof AbstractAugment aug && stats.hasBuff(aug)) {
            return HeatCondition.SUPERHEATED;
        }
        int index = context.getCurrentIndex();
        while (context.hasNextPart()) {
            AbstractSpellPart next = context.nextPart();
            if (next instanceof AbstractEffect) {
                if (next == EffectSmelt.INSTANCE) {
                    return HeatCondition.HEATED;
                }
                break;
            }
        }
        context.setCurrentIndex(index);
        return HeatCondition.NONE;
    }

    @Override
    protected Set<AbstractAugment> getCompatibleAugments() {
        Set<AbstractAugment> set = new HashSet<>(augmentSetOf(AugmentAOE.INSTANCE));
        if (usesHeat() && GlyphRegistry.getSpellPart(SUPERHEAT) instanceof AbstractAugment aug) {
            set.add(aug);
        }
        return set;
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        super.addAugmentDescriptions(map);
        map.put(AugmentAOE.INSTANCE, "Gathers items from a wider area and handles more of them per cast");
        if (usesHeat() && GlyphRegistry.getSpellPart(SUPERHEAT) instanceof AbstractAugment aug) {
            map.put(aug, "Supplies superheated heat, as a Blaze Burner fed Blaze Cake would");
        }
    }

    @Override
    protected Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.MANIPULATION);
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.TWO;
    }
}
