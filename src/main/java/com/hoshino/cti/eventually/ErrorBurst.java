package com.hoshino.cti.eventually;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import net.minecraft.util.Mth;

final class ErrorBurst {
    private static final int BLUE = 0x268aff, CYAN = 0x85eaff, WHITE = 0xedfaff;
    private static final String[] ERROR = {
            "111 110 110 111 110",
            "100 101 101 101 101",
            "111 110 110 101 110",
            "100 101 101 101 101",
            "111 101 101 111 101"
    };

    static void draw(Matrix4f matrix, VertexConsumer out, DeletionPacket target, float age) {
        Pixels p = new Pixels(matrix, out);
        float h = Mth.clamp(target.height(), 0.7F, 5F);
        float w = Math.max(Mth.clamp(target.width(), 0.55F, 5F), h * 0.46F);
        float fade = Mth.clamp((20 - age) / 8, 0, 1);
        float scan = Math.min(1, age / 9);
        float collapse = Mth.clamp((age - 10) / 7, 0, 1);
        float y = h * (0.5F - scan);
        float unit = Math.min(0.048F, w * 0.032F);
        float jitter = Mth.sin((int)age * 17 + target.id()) * unit;
        float edge = w * (0.64F - collapse * 0.5F) + Math.max(0, 2 - age) * 0.12F;
        float top = h * 0.56F * (1 - collapse);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                float bx = sx * edge + sy * jitter, by = sy * top;
                p.box(bx - sx * unit * 3, by, unit * 7, unit, BLUE, fade);
                p.box(bx, by - sy * unit * 3, unit, unit * 7, BLUE, fade);
                p.box(bx + 2 * unit * sx, by, unit, unit, CYAN, fade);
            }
        }
        if (age < 12) {
            float labelY = top + 5 * unit;
            p.box(0, labelY, 23 * unit, 7 * unit, 0x031332, 0.88F);
            for (int row = 0; row < ERROR.length; row++) {
                String line = ERROR[row];
                for (int i = 0; i < line.length(); i++) {
                    if (line.charAt(i) == '1') {
                        p.box((i - 9) * unit + (row == 2 ? jitter : 0), labelY + (2 - row) * unit,
                                unit, unit, age < 3 ? WHITE : BLUE, 1);
                    }
                }
            }
        }
        // 扫描线下方保留像素剪影，上方条带先错位再向两侧散开。
        for (int i = 0; i < 28; i++) {
            float v = (i + 0.5F) / 28;
            float rowY = (0.5F - v) * h;
            float seed = Mth.sin(i * 78.31F + target.id() * 0.77F);
            float drift = Mth.clamp((age - v * 9) / 10, 0, 1);
            float x = seed * w * (0.06F + drift * 1.35F) + jitter * (i % 4);
            float width = w * (v < 0.23F ? 0.55F : v < 0.64F ? 0.94F : 0.63F);
            width *= (1 - drift) * (0.82F + seed * 0.16F);
            float alpha = (1 - drift) * fade;
            p.box(x - unit, rowY, width, h / 30, CYAN, 0.8F * alpha);
            p.box(x + unit, rowY, width, h / 30, BLUE, alpha);
            p.box(x, rowY, width, h / 30, i % 5 == 0 ? 0x165cc4 : 0x071943, alpha);
            if (drift > 0) p.box(-x, rowY + seed * drift, unit * 2, unit * 2, i % 3 == 0 ? CYAN : WHITE, alpha);
        }
        if (scan < 1) {
            p.box(0, y, w * 1.6F, unit * 5, BLUE, 0.27F);
            p.box(0, y, w * 1.56F, unit, WHITE, 1);
        }
        if (age >= 8) {
            float size = (target.strike() ? 0.85F : 0.5F) * w * fade;
            for (int i = -10; i <= 10; i++) {
                float offset = i * size / 10;
                p.box(offset, offset, size / 6, size / 6, BLUE, fade);
                p.box(offset, -offset, size / 6, size / 6, BLUE, fade);
            }
            p.box(jitter, 0, size * 3, unit, WHITE, fade);
            p.star(0, 0, size * 0.68F, WHITE, fade);
        }
    }
}
