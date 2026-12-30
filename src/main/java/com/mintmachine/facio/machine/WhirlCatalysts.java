package com.mintmachine.facio.machine;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hollingsworth.arsnouveau.api.item.inv.FilterableItemHandler;
import com.hollingsworth.arsnouveau.api.spell.AbstractEffect;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.mintmachine.facio.work.FanRunner;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Extra effects Ars Technica's Whirl understands: data/<namespace>/whirl_catalysts/*.json maps the glyph
 * that follows Whirl to the encased-fan processing it does, e.g.
 * <pre>{ "glyph": "ars_nouveau:glyph_freeze", "fan_types": ["create_dragons_plus:freezing", "dndesires:freezing"] }</pre>
 * or, for a glyph whose processing depends on a dye the caster holds or carries (as Wololo's colour does),
 * <pre>{ "glyph": "ars_nouveau:wololo", "fan_types_by_dye": { "red": "create_dragons_plus:coloring_red", ... } }</pre>
 * Whirl's own pairings (Conjure Water, Flare, Smelt, Hex) are never changed.
 */
public final class WhirlCatalysts extends SimpleJsonResourceReloadListener {
    private static final Logger LOG = LoggerFactory.getLogger("Ars Facio");
    public static final WhirlCatalysts INSTANCE = new WhirlCatalysts();

    private volatile Map<ResourceLocation, List<ResourceLocation>> byGlyph = Map.of();
    private volatile Map<ResourceLocation, Map<String, ResourceLocation>> byDye = Map.of();

    private WhirlCatalysts() {
        super(new Gson(), "whirl_catalysts");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, List<ResourceLocation>> map = new HashMap<>();
        Map<ResourceLocation, Map<String, ResourceLocation>> dyes = new HashMap<>();
        for (var f : files.entrySet()) {
            try {
                JsonObject o = f.getValue().getAsJsonObject();
                ResourceLocation glyph = ResourceLocation.parse(o.get("glyph").getAsString());
                if (o.has("fan_types")) {
                    List<ResourceLocation> types = map.computeIfAbsent(glyph, k -> new ArrayList<>());
                    for (JsonElement e : o.getAsJsonArray("fan_types")) {
                        types.add(ResourceLocation.parse(e.getAsString()));
                    }
                }
                if (o.has("fan_types_by_dye")) {
                    Map<String, ResourceLocation> byColour = dyes.computeIfAbsent(glyph, k -> new HashMap<>());
                    for (var e : o.getAsJsonObject("fan_types_by_dye").entrySet()) {
                        byColour.put(
                                e.getKey(), ResourceLocation.parse(e.getValue().getAsString()));
                    }
                }
            } catch (RuntimeException ex) {
                LOG.warn("[Ars Facio] skipping {}: {}", f.getKey(), ex.getMessage());
            }
        }
        byGlyph = map;
        byDye = dyes;
    }

    /**
     * The fan processing for a Whirl whose own pairings found nothing. Whirl has already read (and used up)
     * the effect that follows it, which sits just before the context's current position.
     */
    public FanProcessingType pick(SpellContext context, AbstractSpellPart whirl) {
        int i = context.getCurrentIndex() - 1;
        List<AbstractSpellPart> parts = context.getSpell().unsafeList();
        if (i < 0 || i >= parts.size()) {
            return null;
        }
        AbstractSpellPart part = parts.get(i);
        if (!(part instanceof AbstractEffect) || part == whirl) {
            return null;
        }
        List<ResourceLocation> ids = byGlyph.get(part.getRegistryName());
        Map<String, ResourceLocation> byColour = byDye.get(part.getRegistryName());
        if (byColour != null) {
            DyeColor colour = dye(context);
            ResourceLocation id = colour == null ? null : byColour.get(colour.getName());
            if (id != null) {
                ids = List.of(id);
            }
        }
        if (ids == null) {
            return null;
        }
        List<FanProcessingType> types = FanRunner.types(ids);
        if (types.isEmpty()) {
            return null;
        }
        return types.size() == 1 || !WhirlSupport.compositesSafe() ? types.get(0) : new CompositeFanType(types);
    }

    /** The dye the caster holds (main hand, then off hand), or failing that the first dye in its inventories. */
    @Nullable
    private static DyeColor dye(SpellContext context) {
        try {
            LivingEntity caster = context.getUnwrappedCaster();
            if (caster != null) {
                if (caster.getMainHandItem().getItem() instanceof DyeItem d) {
                    return d.getDyeColor();
                }
                if (caster.getOffhandItem().getItem() instanceof DyeItem d) {
                    return d.getDyeColor();
                }
            }
            for (FilterableItemHandler f : context.getCaster().getInventory()) {
                IItemHandler h = f.getHandler();
                for (int i = 0; i < h.getSlots(); i++) {
                    if (h.getStackInSlot(i).getItem() instanceof DyeItem d) {
                        return d.getDyeColor();
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // a caster without hands or inventories
        }
        return null;
    }
}
