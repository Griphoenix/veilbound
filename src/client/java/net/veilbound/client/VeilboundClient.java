package net.veilbound.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.veilbound.entity.ModEntities;

public class VeilboundClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.HOLLOW, ctx -> new HollowRenderer(ctx, "hollow", 1.0f));
        EntityRendererRegistry.register(ModEntities.VEILER, ctx -> new HollowRenderer(ctx, "veiler", 1.5f));
        EntityRendererRegistry.register(ModEntities.GLIMMER, GlimmerRenderer::new);
    }
}
