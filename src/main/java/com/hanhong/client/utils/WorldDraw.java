package com.hanhong.client.utils;

import com.hanhong.client.HanHongClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * World-space line drawing used by ESP / tracers.
 *
 * <p>1.21.9+ renders world geometry through the world renderer's own
 * {@code VertexConsumerProvider}, and every coordinate must be camera-relative
 * because the camera translation is already baked into the view transform.
 */
public final class WorldDraw {

    private static final float NORMAL_X = 0.0F;
    private static final float NORMAL_Y = 1.0F;
    private static final float NORMAL_Z = 0.0F;

    private static VertexConsumer consumer;
    private static Vec3d camera = Vec3d.ZERO;

    private WorldDraw() {
    }

    public static void begin(net.minecraft.client.render.VertexConsumerProvider provider) {
        consumer = provider.getBuffer(RenderLayers.linesTranslucent());
        var shoot = HanHongClient.mc().gameRenderer.getCamera();
        camera = shoot == null ? Vec3d.ZERO : shoot.getCameraPos();
    }

    public static void end() {
        consumer = null;
    }

    private static void vertex(double x, double y, double z, int argb) {
        if (consumer == null) {
            return;
        }
        consumer.vertex((float) (x - camera.x), (float) (y - camera.y), (float) (z - camera.z))
                .color(argb)
                .normal(NORMAL_X, NORMAL_Y, NORMAL_Z)
                .lineWidth(1.5F);
    }

    public static void line(Vec3d from, Vec3d to, int argb) {
        line(from.x, from.y, from.z, to.x, to.y, to.z, argb);
    }

    public static void line(double x1, double y1, double z1, double x2, double y2, double z2, int argb) {
        vertex(x1, y1, z1, argb);
        vertex(x2, y2, z2, argb);
    }

    public static void box(Box box, int argb) {
        double minX = box.minX, minY = box.minY, minZ = box.minZ;
        double maxX = box.maxX, maxY = box.maxY, maxZ = box.maxZ;

        // bottom
        line(minX, minY, minZ, maxX, minY, minZ, argb);
        line(maxX, minY, minZ, maxX, minY, maxZ, argb);
        line(maxX, minY, maxZ, minX, minY, maxZ, argb);
        line(minX, minY, maxZ, minX, minY, minZ, argb);
        // top
        line(minX, maxY, minZ, maxX, maxY, minZ, argb);
        line(maxX, maxY, minZ, maxX, maxY, maxZ, argb);
        line(maxX, maxY, maxZ, minX, maxY, maxZ, argb);
        line(minX, maxY, maxZ, minX, maxY, minZ, argb);
        // pillars
        line(minX, minY, minZ, minX, maxY, minZ, argb);
        line(maxX, minY, minZ, maxX, maxY, minZ, argb);
        line(maxX, minY, maxZ, maxX, maxY, maxZ, argb);
        line(minX, minY, maxZ, minX, maxY, maxZ, argb);
    }

    /** Vertical pillars plus a short segment along each edge at both ends. */
    public static void cornerBox(Box box, double length, int argb) {
        double minX = box.minX, minY = box.minY, minZ = box.minZ;
        double maxX = box.maxX, maxY = box.maxY, maxZ = box.maxZ;

        // bottom corners
        line(minX, minY, minZ, minX + length, minY, minZ, argb);
        line(minX, minY, minZ, minX, minY, minZ + length, argb);
        line(maxX, minY, minZ, maxX - length, minY, minZ, argb);
        line(maxX, minY, minZ, maxX, minY, minZ + length, argb);
        line(minX, minY, maxZ, minX + length, minY, maxZ, argb);
        line(minX, minY, maxZ, minX, minY, maxZ - length, argb);
        line(maxX, minY, maxZ, maxX - length, minY, maxZ, argb);
        line(maxX, minY, maxZ, maxX, minY, maxZ - length, argb);

        // top corners
        line(minX, maxY, minZ, minX + length, maxY, minZ, argb);
        line(minX, maxY, minZ, minX, maxY, minZ + length, argb);
        line(maxX, maxY, minZ, maxX - length, maxY, minZ, argb);
        line(maxX, maxY, minZ, maxX, maxY, minZ + length, argb);
        line(minX, maxY, maxZ, minX + length, maxY, maxZ, argb);
        line(minX, maxY, maxZ, minX, maxY, maxZ - length, argb);
        line(maxX, maxY, maxZ, maxX - length, maxY, maxZ, argb);
        line(maxX, maxY, maxZ, maxX, maxY, maxZ - length, argb);

        // pillars
        line(minX, minY, minZ, minX, maxY, minZ, argb);
        line(maxX, minY, minZ, maxX, maxY, minZ, argb);
        line(maxX, minY, maxZ, maxX, maxY, maxZ, argb);
        line(minX, minY, maxZ, minX, maxY, maxZ, argb);
    }

    /** Filled translucent box faces, emitted as line-pairs because the layer is a LINES layer. */
    public static void outlineEntity(Entity entity, int argb) {
        box(entity.getBoundingBox(), argb);
    }
}
