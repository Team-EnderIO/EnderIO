package com.enderio.enderio.client.content.travel;

import com.enderio.core.client.AlwaysOnTopSubmitNodeCollector;
import com.enderio.core.client.TravelRendererUtil;
import com.enderio.enderio.api.travel.TravelRenderer;
import com.enderio.enderio.client.EnderIOClient;
import com.enderio.enderio.config.base.BaseConfig;
import com.enderio.enderio.content.travel.travel_anchor.AnchorTravelTarget;
import com.enderio.enderio.content.travel.travel_anchor.PaintedTravelAnchorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.Lazy;
import org.joml.Math;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Objects;
import java.util.Optional;

public class TravelAnchorRenderer implements TravelRenderer<AnchorTravelTarget> {

    //TODO, this doesn't survive a resource reload change, look to update the cache
    private static final Lazy<BlockModel> BACKDROP = Lazy.of(() -> {
        Minecraft minecraft = Minecraft.getInstance();

        return minecraft.getModelManager().getStandaloneModel(EnderIOClient.TRAVEL_ANCHOR_BACKDROP);
    });

    @Override
    public void submit(AnchorTravelTarget travelData, PoseStack poseStack, AlwaysOnTopSubmitNodeCollector collector, double distanceSquared, boolean active,
        float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (Objects.isNull(minecraft.level) || !travelData.isVisible()) {
            return;
        }

        poseStack.pushPose();

        Camera camera = minecraft.gameRenderer.mainCamera();
        Vec3 cameraPos = camera.position();
        Vec3 offsetToCamera = Vec3.atCenterOf(travelData.pos()).vectorTo(cameraPos);
        Vec3 towardsCamera = offsetToCamera.normalize();
        double distanceToCamera = offsetToCamera.length();

        double anchorScale = (float) Math.sqrt(distanceToCamera);
        if (active) {
            anchorScale = anchorScale * 1.3;
        }
        anchorScale = anchorScale * (Math.sin(Math.toRadians(minecraft.options.fov().get() / 4d)));
        anchorScale = Math.max(anchorScale, 1.0F);

        {
            poseStack.translate(0.5, 0.5, 0.5);
            float s = (float) anchorScale;
            poseStack.scale(s, s, s);
            poseStack.translate(-0.5, -0.5, -0.5);
        }

        int outlineColor = ARGB.opaque(
            Integer.parseInt(active ? BaseConfig.CLIENT.ANCHORS_ACTIVE_COLOR.get() : BaseConfig.CLIENT.ANCHORS_BACKGROUND_COLOR.get(), 16));
        int textColor = ARGB.opaque(
            Integer.parseInt(active ? BaseConfig.CLIENT.ANCHORS_ACTIVE_COLOR.get() : "FFFFFF", 16));
        float outlineR = ((outlineColor >> 16) & 0xFF) / 255F;
        float outlineG = ((outlineColor >> 8) & 0xFF) / 255F;
        float outlineB = (outlineColor & 0xFF) / 255F;

        int packedLight = LightCoordsUtil.pack(15, 15);

        Block iconBlock = Block.byItem(travelData.icon());
        BlockState blockState;
        boolean iconIsFullBlock = false;

        if (iconBlock != Blocks.AIR && BaseConfig.CLIENT.ANCHORS_USE_ICON_AS_BLOCK.get()) {
            blockState = iconBlock.defaultBlockState();
            iconIsFullBlock = Block.isShapeFullBlock(blockState.getOcclusionShape());
        } else {
            blockState = minecraft.level.getBlockState(travelData.pos());

            if (minecraft.level.getBlockEntity(travelData.pos()) instanceof PaintedTravelAnchorBlockEntity paintedTravelAnchorBlock) {
                Optional<Block> paint = paintedTravelAnchorBlock.getPrimaryPaint();

                if (paint.isPresent()) {
                    blockState = paint.get().defaultBlockState();
                }
            }
        }

        boolean hasIcon = !(travelData.icon() == Items.AIR || iconIsFullBlock);

        if (!hasIcon) {
            // Render outline block
            {
                poseStack.pushPose();

                float outlineSize = active ? 0.2F : 0.15F;
                float scale = 1F + 2 * outlineSize;
                Vec3 offset = towardsCamera.scale(-scale).subtract(outlineSize, outlineSize, outlineSize);

                poseStack.translate(offset.x, offset.y, offset.z);
                poseStack.scale(scale, scale, scale);

                TravelRendererUtil.renderBackdrop(poseStack, collector.order(TravelRendererUtil.ORDER_BACKDROP), packedLight,
                    ARGB.colorFromFloat(1, outlineR, outlineG, outlineB), BACKDROP);

                poseStack.popPose();
            }

            // Render Model
            TravelRendererUtil.renderBlockModel(poseStack, collector.order(TravelRendererUtil.ORDER_MODEL), blockState, packedLight);

        } else {
            // Render Icon
            poseStack.pushPose();

            {
                Vector3f upDir = new Vec3(0, 1, 0).xRot(-camera.xRot() * ((float) Math.PI / 180F)).yRot(-camera.yRot() * ((float) Math.PI / 180F)).toVector3f();
                Vector3f direction = towardsCamera.toVector3f();
                Quaternionf iconRotation = new Quaternionf().lookAlong(direction.x(), direction.y(), direction.z(), upDir.x(), upDir.y(), upDir.z());

                Vec3 offset = towardsCamera.scale(0.9);

                poseStack.translate(offset.x() + 0.5, offset.y() + 0.5, offset.z() + 0.5);
                poseStack.rotate(iconRotation.invert());
                float s = active ? 1.3F : 1.0F;
                poseStack.scale(-s, s, -s);
            }

            // Submits keep hold of the state's quads until the frame is rendered, so this can't be shared between anchors.
            ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
            ItemStack stack = new ItemStack(travelData.icon());
            minecraft.getItemModelResolver().updateForTopItem(itemStackRenderState, stack, ItemDisplayContext.GUI, minecraft.level, null, 0);

            poseStack.pushPose();
            {
                float s = 1.5F;
                poseStack.scale(s, s, s);
                // -Z faces the camera here, so keep the backdrop on the far side of the icon.
                poseStack.translate(-0.5, -0.5, 0.05);
                poseStack.rotateAround(Axis.ZN.rotationDegrees(45), 0.5F, 0.5F, 0.5F);

                TravelRendererUtil.renderBackdrop(poseStack, collector.order(TravelRendererUtil.ORDER_BACKDROP), packedLight,
                    ARGB.colorFromFloat(1, outlineR, outlineG, outlineB), BACKDROP);
            }
            poseStack.popPose();

            itemStackRenderState.submit(poseStack, collector.order(TravelRendererUtil.ORDER_MODEL), packedLight, OverlayTexture.NO_OVERLAY, 0);

            poseStack.popPose();
        }

        if (!travelData.name().trim().isEmpty()) {
            // Render Text
            poseStack.pushPose();

            {
                Quaternionf textRotation = Axis.YN.rotationDegrees(camera.yRot()).mul(Axis.XP.rotationDegrees(camera.xRot()));
                int lineHeight = minecraft.font.lineHeight;
                double scale = 0.1;
                double textOffsetY = scale * lineHeight + 1.25;
                if (hasIcon && active) {
                    textOffsetY += 0.15;
                }

                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.rotate(textRotation);
                poseStack.translate(0, textOffsetY, 0);
                float s = (float) scale;
                poseStack.scale(-s, -s, s);
            }

            Component textComponent = Component.literal(travelData.name().trim());

            float textOpacitySetting = minecraft.options.getBackgroundOpacity(0.5f);
            int textBg = (int) (textOpacitySetting * 255) << 24;
            float halfWidth = (float) (-minecraft.font.width(textComponent) / 2);

            collector
                .order(TravelRendererUtil.ORDER_TEXT)
                .submitText(poseStack, halfWidth, 0, textComponent.getVisualOrderText(), false, Font.DisplayMode.SEE_THROUGH, packedLight, textColor, textBg,
                    0);

            poseStack.popPose();
        }

        poseStack.popPose();
    }
}
