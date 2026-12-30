package com.mintmachine.facio.machine;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Names for fan processing types that Ars Technica's Whirl can store and sync. Whirl only knows Create's own
 * four types by name and drops anything else; this gives every registered type (and a pairing of several,
 * joined with "+") a name that survives the round trip.
 */
public final class FanIds {
    private FanIds() {}

    /** A name for a type Whirl can't name itself, or null to leave it to Whirl. */
    @Nullable
    public static String idOf(@Nullable FanProcessingType type) {
        if (type == null
                || type == AllFanProcessingTypes.SPLASHING
                || type == AllFanProcessingTypes.SMOKING
                || type == AllFanProcessingTypes.BLASTING
                || type == AllFanProcessingTypes.HAUNTING) {
            return null;
        }
        if (type instanceof CompositeFanType composite) {
            List<String> ids = new ArrayList<>();
            for (FanProcessingType t : composite.types()) {
                ResourceLocation key = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(t);
                if (key != null) {
                    ids.add(key.toString());
                }
            }
            return ids.isEmpty() ? null : String.join("+", ids);
        }
        ResourceLocation key = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(type);
        return key == null ? null : key.toString();
    }

    /** The type for a name made by {@link #idOf}, or null when the name isn't one of ours. */
    @Nullable
    public static FanProcessingType parse(@Nullable String name) {
        if (name == null || name.indexOf(':') < 0) {
            return null;
        }
        List<FanProcessingType> types = new ArrayList<>();
        for (String part : name.split("\\+")) {
            ResourceLocation id = ResourceLocation.tryParse(part);
            if (id == null) {
                continue;
            }
            FanProcessingType t = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.get(id);
            if (t != null) {
                types.add(t);
            }
        }
        if (types.isEmpty()) {
            return null;
        }
        return types.size() == 1 || !WhirlSupport.compositesSafe() ? types.get(0) : new CompositeFanType(types);
    }
}
