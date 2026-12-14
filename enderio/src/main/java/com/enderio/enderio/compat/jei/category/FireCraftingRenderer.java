package com.enderio.enderio.compat.jei.category;

import com.enderio.enderio.init.EIOFluids;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.SectionBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import net.neoforged.neoforge.client.model.quad.MutableQuad;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public class FireCraftingRenderer extends PictureInPictureRenderer<FireCraftingRenderer.State> {
    private static final RenderType CUTOUT_BLOCK_SHEET = RenderTypes.entityCutoutCull(TextureAtlas.LOCATION_BLOCKS);
    private static final RenderType TRANSLUCENT_BLOCK_SHEET = RenderTypes.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);

    @Override
    public Class<State> getRenderStateClass() {
        return State.class;
    }

    @Override
    protected void renderToTexture(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        var minecraft = Minecraft.getInstance();
        var modelResolver = minecraft.getBlockModelResolver();
        poseStack.pushPose();
        minecraft.gameRenderer.lighting().setupFor(Lighting.Entry.LEVEL);

        poseStack.rotate(Axis.ZP.rotationDegrees(180.0F));
        poseStack.rotate(Axis.XP.rotationDegrees(-30.0F));
        poseStack.rotate(Axis.YP.rotationDegrees(45.0F));
        poseStack.translate(-20F, -30F, 0);
        poseStack.scale(20F, 20F, 20F);

        var blockRenderState = new BlockModelRenderState();
        modelResolver.update(blockRenderState, state.blockState, BlockDisplayContext.create());
        blockRenderState.submit(poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);

        // render the fire/fluid block one block above
        poseStack.translate(0F, 1F, 0);
        if (!state.showAltFire) {
            var fireState = Blocks.FIRE.defaultBlockState();
            modelResolver.update(blockRenderState, fireState, BlockDisplayContext.create());
            blockRenderState.submit(poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        } else {
            var fluidState = EIOFluids.FIRE_WATER.fluid().get().defaultFluidState();
            var fluidModelSet = minecraft.getModelManager().getFluidStateModelSet();
            var renderState = new MovingBlockRenderState();
            var renderType = fluidModelSet.get(fluidState).layer().translucent() ? TRANSLUCENT_BLOCK_SHEET : CUTOUT_BLOCK_SHEET;
            renderState.blockState = fluidState.createLegacyBlock();

            submitNodeCollector.submitCustomGeometry(poseStack, renderType, ((pose, buffer) -> {
                LiquidVertexConsumer consumer =  new LiquidVertexConsumer(buffer);
                QuadInstance quadInstance = new QuadInstance();
                FluidRenderer.Output output = (_, _, _, _, quad, tintColor, brightness, lightCoords) -> {
                    quadInstance.setColor(tintColor);
                    quadInstance.setBrightness((short) brightness);
                    quadInstance.setLightCoords(lightCoords);
                    consumer.putBakedQuad(pose, quad, quadInstance);
                };

                var fluidRenderer = new FluidRenderer(fluidModelSet);
                fluidRenderer.tesselate(renderState,
                    BlockPos.ZERO,
                    output,
                    fluidState.createLegacyBlock(),
                    fluidState);
            }));
        }

        poseStack.popPose();
    }

    @Override
    protected String getTextureLabel() {
        return "EnderIO JEI Fire Crafting";
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    public record State(int x0, int y0, int x1, int y1, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds, BlockState blockState,
                        boolean showAltFire) implements PictureInPictureRenderState {

        public static PictureInPictureRenderState create(ScreenRectangle rect, @Nullable ScreenRectangle scissorArea, BlockState blockState,
            boolean showAltFire) {
            return new State(rect.left(), rect.top(), rect.right(), rect.bottom(), scissorArea, rect, blockState, showAltFire);
        }

        @Override
        public float scale() {
            return 1;
        }
    }

    // custom wrapp to ignore material info being invalid
    private static class LiquidVertexConsumer extends VertexConsumerWrapper {

        public LiquidVertexConsumer(VertexConsumer delegate) {
            super(delegate);
        }

        @Override
        public void putBakedQuad(PoseStack.Pose pose, BakedQuad quad, QuadInstance instance) {
            Vector3fc normalVec = quad.direction().getUnitVec3f();
            Matrix4f matrix = pose.pose();
            Vector3f normal = pose.transformNormal(normalVec, new Vector3f());

            for (int vertex = 0; vertex < 4; vertex++) {
                Vector3fc position = quad.position(vertex);
                long packedUv = quad.packedUV(vertex);
                short brightness = instance.getBrightness(vertex);
                int tint = instance.getColor();
                // Neo: apply baked color from the quad
                int vertexColor = ARGB.scaleRGB(ARGB.multiply(tint, quad.bakedColors().color(vertex)), brightness);
                int light = instance.getLightCoordsWithEmission(vertex, 0);
                Vector3f pos = matrix.transformPosition(position, new Vector3f());
                float u = UVPair.unpackU(packedUv);
                float v = UVPair.unpackV(packedUv);
                // Neo: apply baked normals from the quad
                applyBakedNormals(normal, quad.bakedNormals(), vertex, pose.normal());
                this.addVertex(pos.x(), pos.y(), pos.z(), vertexColor, u, v, instance.overlayCoords(), light, normal.x(), normal.y(), normal.z());
            }
        }
    }

}
