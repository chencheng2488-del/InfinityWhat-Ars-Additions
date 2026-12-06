package com.bandybus.infwhat.ars.client;

import com.bandybus.infwhat.ars.block.entity.SourceWellTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Objects;

/**
 * Client renderer of the Source Well.
 *
 * <p>It re-renders the animated Ars source texture at full brightness and, while "Show range" is
 * enabled, draws the configured scan cube plus beams to every container that is currently being
 * filled. The box uses the same relative coordinates as the server-side scan, so what the player
 * sees is exactly what the block operates on.
 */
public class SourceWellRenderer implements BlockEntityRenderer<SourceWellTile> {

    private static final ResourceLocation SOURCE_TEXTURE = Objects.requireNonNull(
            ResourceLocation.tryBuild("ars_nouveau", "block/source_still"));

    @Override
    public void render(SourceWellTile well, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        renderGlow(well, poseStack, bufferSource, packedOverlay);
        if (!well.showRange()) {
            return;
        }

        double minX = well.offsetX() - well.reachX();
        double minY = well.offsetY() - well.reachY();
        double minZ = well.offsetZ() - well.reachZ();
        double maxX = well.offsetX() + well.reachX() + 1.0D;
        double maxY = well.offsetY() + well.reachY() + 1.0D;
        double maxZ = well.offsetZ() + well.reachZ() + 1.0D;
        VertexConsumer lines = bufferSource.getBuffer(RenderType.lines());
        LevelRenderer.renderLineBox(poseStack, lines, minX, minY, minZ, maxX, maxY, maxZ,
                1.0F, 0.12F, 0.72F, 0.75F);

        BlockPos origin = well.getBlockPos();
        for (BlockPos target : well.clientTargets()) {
            drawBeam(poseStack, lines, 0.5D, 0.5D, 0.5D,
                    target.getX() - origin.getX() + 0.5D,
                    target.getY() - origin.getY() + 0.5D,
                    target.getZ() - origin.getZ() + 0.5D);
        }
    }

    private static void renderGlow(SourceWellTile well, PoseStack poseStack,
                                   MultiBufferSource bufferSource, int packedOverlay) {
        BlockState state = well.getBlockState();
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.cutout());
        RandomSource random = RandomSource.create(42L);
        PoseStack.Pose pose = poseStack.last();
        for (Direction direction : Direction.values()) {
            for (BakedQuad quad : model.getQuads(state, direction, random)) {
                if (!quad.getSprite().contents().name().equals(SOURCE_TEXTURE)) {
                    continue;
                }
                consumer.putBulkData(pose, quad, 1.0F, 1.0F, 1.0F, 1.0F,
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
            }
        }
    }

    private static void drawBeam(PoseStack poseStack, VertexConsumer consumer,
                                 double x1, double y1, double z1,
                                 double x2, double y2, double z2) {
        consumer.vertex(poseStack.last().pose(), (float) x1, (float) y1, (float) z1)
                .color(1.0F, 0.12F, 0.72F, 0.65F)
                .normal(0.0F, 1.0F, 0.0F)
                .endVertex();
        consumer.vertex(poseStack.last().pose(), (float) x2, (float) y2, (float) z2)
                .color(1.0F, 0.12F, 0.72F, 0.65F)
                .normal(0.0F, 1.0F, 0.0F)
                .endVertex();
    }
}
