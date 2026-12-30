package com.mintmachine.facio.work;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** Encased-fan processing types (Create's and add-ons'), applied to the items as a fan would. */
public final class FanRunner {
    private FanRunner() {}

    public static FanProcessingType type(ResourceLocation id) {
        return CreateBuiltInRegistries.FAN_PROCESSING_TYPE.get(id);
    }

    public static List<FanProcessingType> types(List<ResourceLocation> ids) {
        List<FanProcessingType> out = new ArrayList<>();
        for (ResourceLocation id : ids) {
            if (CreateBuiltInRegistries.FAN_PROCESSING_TYPE.containsKey(id)) {
                out.add(type(id));
            }
        }
        return out;
    }
}
