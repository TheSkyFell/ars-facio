package com.mintmachine.facio.client;

import com.mintmachine.facio.ArsFacio;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The arcane process is invisible; it only shows particles from the server. */
public final class ArcaneClient {
    private ArcaneClient() {}

    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ArsFacio.PROCESS.get(), NoopRenderer::new);
    }
}
