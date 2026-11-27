package com.bandybus.infwhat.ars.client;

import com.bandybus.infwhat.ars.block.entity.AbstractSourceEndpointTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Draws the exact scan box of a beacon or anchor while "Show range" is enabled.
 *
 * <p>The link beams themselves are drawn by {@link SourceLinkRenderer} while the channel linker is
 * held, so this renderer stays independent of the network topology.
 */
public class SourceEndpointRenderer<T extends AbstractSourceEndpointTile>
        implements BlockEntityRenderer<T> {

    public SourceEndpointRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(T endpoint, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!endpoint.showRange()) {
            return;
        }
        double minX = endpoint.offsetX() - endpoint.reachX();
        double minY = endpoint.offsetY() - endpoint.reachY();
        double minZ = endpoint.offsetZ() - endpoint.reachZ();
        double maxX = endpoint.offsetX() + endpoint.reachX() + 1.0D;
        double maxY = endpoint.offsetY() + endpoint.reachY() + 1.0D;
        double maxZ = endpoint.offsetZ() + endpoint.reachZ() + 1.0D;
        VertexConsumer lines = bufferSource.getBuffer(RenderType.lines());
        LevelRenderer.renderLineBox(poseStack, lines, minX, minY, minZ, maxX, maxY, maxZ,
                1.0F, 0.35F, 0.90F, 0.75F);
    }
}
