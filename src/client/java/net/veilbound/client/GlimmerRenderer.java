package net.veilbound.client;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.veilbound.Veilbound;
import net.veilbound.entity.Glimmer;

public class GlimmerRenderer extends MobRenderer<Glimmer, ChickenModel<Glimmer>> {
    private static final ResourceLocation TEXTURE = Veilbound.id("textures/entity/glimmer.png");

    public GlimmerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChickenModel<>(ctx.bakeLayer(ModelLayers.CHICKEN)), 0.2f);
    }

    @Override
    public ResourceLocation getTextureLocation(Glimmer entity) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(Glimmer entity, BlockPos pos) {
        return 15;
    }

    @Override
    protected float getBob(Glimmer entity, float partialTick) {
        return 0.3f + Mth.sin((entity.tickCount + partialTick) * 0.15f) * 0.3f;
    }
}
