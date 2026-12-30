package com.mintmachine.facio.machine;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Which recipe types each job glyph runs. Read from data/<namespace>/arcane_jobs/*.json:
 * <pre>
 * { "glyph": "ars_facio:glyph_melt",
 *   "recipe_types": ["createmetallurgy:melting", "createmetallurgy:alloying"] }
 * </pre>
 * Several files may name the same glyph (a datapack can add a recipe type to a glyph). An id may be a
 * recipe type or, for mods that file their recipes under an unregistered type, a recipe serializer.
 * Ids of mods that aren't installed simply find no recipes.
 */
public final class JobCatalog extends SimpleJsonResourceReloadListener {
    private static final Logger LOG = LoggerFactory.getLogger("Ars Facio");
    public static final JobCatalog INSTANCE = new JobCatalog();

    private volatile Map<ResourceLocation, List<ResourceLocation>> byGlyph = Map.of();

    private JobCatalog() {
        super(new Gson(), "arcane_jobs");
    }

    public List<ResourceLocation> types(ResourceLocation glyph) {
        return byGlyph.getOrDefault(glyph, List.of());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, Set<ResourceLocation>> map = new HashMap<>();
        for (var f : files.entrySet()) {
            try {
                JsonObject o = f.getValue().getAsJsonObject();
                ResourceLocation glyph = ResourceLocation.parse(o.get("glyph").getAsString());
                Set<ResourceLocation> types = map.computeIfAbsent(glyph, k -> new LinkedHashSet<>());
                for (JsonElement e : o.getAsJsonArray("recipe_types")) {
                    types.add(ResourceLocation.parse(e.getAsString()));
                }
            } catch (RuntimeException ex) {
                LOG.warn("[Ars Facio] skipping {}: {}", f.getKey(), ex.getMessage());
            }
        }
        Map<ResourceLocation, List<ResourceLocation>> out = new HashMap<>();
        int n = 0;
        for (var e : map.entrySet()) {
            out.put(e.getKey(), List.copyOf(new ArrayList<>(e.getValue())));
            n += e.getValue().size();
        }
        byGlyph = out;
        LOG.info("[Ars Facio] {} recipe types for {} glyphs", n, out.size());
    }
}
