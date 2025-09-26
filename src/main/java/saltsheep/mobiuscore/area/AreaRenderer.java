package saltsheep.mobiuscore.area;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import saltsheep.mobiuscore.ItemRegistry;

public class AreaRenderer {

    public static AreaRenderer instance = new AreaRenderer();

    public void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS)
            return;
        var player = Minecraft.getInstance().player;
        if (player == null)
            return;
        ItemStack item = player.getMainHandItem();
        if (!item.is(ItemRegistry.SELECTOR.get())) {
            item = player.getOffhandItem();
            if (!item.is(ItemRegistry.SELECTOR.get()))
                return;
        }
        var first = AreaSelector.instance.getFirst(item);
        var second = AreaSelector.instance.getSecond(item);
        if (first == null || second == null)
            return;
        double[] middle = {
                (first[0] + second[0]) / 2.0D,
                (first[1] + second[1]) / 2.0D,
                (first[2] + second[2]) / 2.0D
        };
        double[] dlength = {
                (first[0] - second[0]),
                (first[1] - second[1]),
                (first[2] - second[2])
        };
        double lengthSqr = dlength[0] * dlength[0] + dlength[1] * dlength[1] + dlength[2] * dlength[2];
        var playerPos = player.position();
        var distanceSqr = playerPos.distanceToSqr(middle[0], middle[1], middle[2]);
        if (distanceSqr > 2 * lengthSqr + 4096 + 128)
            return;
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        Camera camera = event.getCamera();

        poseStack.pushPose();
        Vec3 cameraPos = camera.getPosition();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        double[] posMin = {Math.min(first[0], second[0]), Math.min(first[1], second[1]), Math.min(first[2], second[2])};
        double[] posMax = {Math.max(first[0], second[0]), Math.max(first[1], second[1]), Math.max(first[2], second[2])};

        for (int i=0;i<3;i++) {
            posMin[i] -= 0.05;
            posMax[i] += 1.05;
        }

        renderWireframeBox(poseStack, bufferSource, posMin, posMax, 0.1f, 0.1f, 1f, 1f);

        renderColoredBox(poseStack, bufferSource, posMin, posMax, 0.1f, 0.1f, 1f, 0.3f);

        poseStack.popPose();
    }

    private static void renderWireframeBox(PoseStack poseStack, MultiBufferSource bufferSource, double[] posMin, double[] posMax, float r, float g, float b, float a) {
        AABB box = new AABB(
                posMin[0], posMin[1], posMin[2],
                posMax[0], posMax[1], posMax[2]
        );

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());

        LevelRenderer.renderLineBox(poseStack, consumer, box, r, g, b, a);
    }

    private static void renderColoredBox(PoseStack poseStack, MultiBufferSource bufferSource, double[] posMin, double[] posMax, float r, float g, float b, float a) {
        double minX = posMin[0], minY = posMin[1], minZ = posMin[2];
        double maxX = posMax[0], maxY = posMax[1], maxZ = posMax[2];

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugQuads());

        poseStack.pushPose();

        consumer.vertex(poseStack.last().pose(), (float) minX, (float) minY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) minY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) minY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) minX, (float) minY, (float) maxZ).color(r, g, b, a).endVertex();

        consumer.vertex(poseStack.last().pose(), (float) minX, (float) maxY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) minX, (float) maxY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) maxY, (float) minZ).color(r, g, b, a).endVertex();

        consumer.vertex(poseStack.last().pose(), (float) minX, (float) minY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) minX, (float) maxY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) maxY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) minY, (float) minZ).color(r, g, b, a).endVertex();

        consumer.vertex(poseStack.last().pose(), (float) minX, (float) minY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) minY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) minX, (float) maxY, (float) maxZ).color(r, g, b, a).endVertex();

        consumer.vertex(poseStack.last().pose(), (float) minX, (float) minY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) minX, (float) minY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) minX, (float) maxY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) minX, (float) maxY, (float) minZ).color(r, g, b, a).endVertex();

        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) minY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) maxY, (float) minZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, a).endVertex();
        consumer.vertex(poseStack.last().pose(), (float) maxX, (float) minY, (float) maxZ).color(r, g, b, a).endVertex();

        poseStack.popPose();

    }

}
