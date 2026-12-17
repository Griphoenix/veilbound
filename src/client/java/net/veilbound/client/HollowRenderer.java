package net.veilbound.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.veilbound.Veilbound;
import net.veilbound.entity.Hollow;

public class HollowRenderer extends HumanoidMobRenderer<Hollow, HumanoidModel<Hollow>> {
    private final ResourceLocation texture;
    private final float scale;

    public HollowRenderer(EntityRendererProvider.Context ctx, String name, float scale) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5f * scale);
        this.texture = Veilbound.id("textures/entity/" + name + ".png");
        this.scale = scale;
    }

    @Override
    public ResourceLocation getTextureLocation(Hollow entity) {
        return texture;
    }

    @Override
    protected void scale(Hollow entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(scale, scale, scale);
    }
}
