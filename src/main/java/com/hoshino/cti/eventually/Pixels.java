package com.hoshino.cti.eventually;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;

record Pixels(Matrix4f matrix, VertexConsumer out) {
    void box(float x, float y, float w, float h, int color, float opacity) {
        if (opacity <= 0 || w <= 0 || h <= 0) return;
        int rgba = (color & 0xffffff) | (int)(255 * Math.min(1, opacity)) << 24;
        float l = x - w / 2, r = x + w / 2, b = y - h / 2, t = y + h / 2;
        out.vertex(matrix, l, b, 0).color(rgba).endVertex();
        out.vertex(matrix, r, b, 0).color(rgba).endVertex();
        out.vertex(matrix, r, t, 0).color(rgba).endVertex();
        out.vertex(matrix, l, t, 0).color(rgba).endVertex();
    }

    void star(float x, float y, float size, int color, float alpha) {
        box(x, y, size, size * 0.13F, color, alpha);
        box(x, y, size * 0.13F, size, color, alpha);
        box(x, y, size * 0.28F, size * 0.28F, 0xffffff, alpha);
    }
}
