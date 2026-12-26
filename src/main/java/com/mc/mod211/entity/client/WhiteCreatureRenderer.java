package com.mc.mod211.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mc.mod211.Mod211;
import com.mc.mod211.entity.WhiteCreature;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.ResourceLocation;

/**
 * 使用玩家模型渲染，贴图为全白无面 64x64 皮肤，整体放大到约 2.2 格高。
 */
public class WhiteCreatureRenderer extends HumanoidMobRenderer<WhiteCreature, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Mod211.MODID, "textures/entity/white_creature.png");

    /** 玩家模型约 1.95 格高，乘以该系数后约 2.2 格高。 */
    private static final float SCALE = 1.13F;

    public WhiteCreatureRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public ResourceLocation getTextureLocation(HumanoidRenderState state) {
        return TEXTURE;
    }

    /** 以实体脚底为中心放大模型。 */
    @Override
    public void submit(HumanoidRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.scale(SCALE, SCALE, SCALE);
        super.submit(state, poseStack, collector, cameraState);
    }
}
