package com.mintmachine.facio;

import com.mintmachine.facio.client.ArcaneClient;
import com.mintmachine.facio.entity.ArcaneProcessEntity;
import com.mintmachine.facio.glyph.ArcaneGlyphs;
import com.mintmachine.facio.machine.JobCatalog;
import com.mintmachine.facio.machine.WhirlCatalysts;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Ars Facio (made for Create: Mint &amp; Machine): Ars Nouveau glyphs that do the jobs of Create's machines
 * and its add-ons' machines with those machines' own recipes.
 */
@Mod(ArsFacio.MOD_ID)
public final class ArsFacio {
    public static final String MOD_ID = "ars_facio";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<ArcaneProcessEntity>> PROCESS =
            ENTITIES.register("arcane_process", () -> EntityType.Builder.<ArcaneProcessEntity>of(
                            ArcaneProcessEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .noSummon()
                    .build("arcane_process"));

    public ArsFacio(IEventBus modBus) {
        ENTITIES.register(modBus);
        if (FMLEnvironment.dist.isClient()) {
            modBus.addListener(ArcaneClient::renderers);
        }
        ArcaneGlyphs.register();
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> {
            e.addListener(JobCatalog.INSTANCE);
            e.addListener(WhirlCatalysts.INSTANCE);
        });
    }
}
