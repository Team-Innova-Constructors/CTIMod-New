package com.hoshino.cti.eventually;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;

final class MoonHalo {
    // 暗面、月海、亮面、高光。三套色板分别对应恒月、虹月、霜月。
    private static final int[][] COLORS = {
            {0x142969, 0x225aca, 0x439fff, 0xbbeaff},
            {0x53091e, 0x9f142d, 0xf54853, 0xffe2dc},
            {0x659add, 0xa0d5f8, 0xe2f6ff, 0xffffff}
    };
    private static final String[] FACE = {
            "   33322   ",
            "  3333221  ",
            " 333223221 ",
            "33221222211",
            "32211222110",
            "32222211110",
            "22221210100",
            "12221111000",
            " 112110000 ",
            "  1110000  ",
            "   00000   "
    };

    static void draw(PoseStack pose, VertexConsumer out, Camera camera, float yaw, float time, float flash) {
        float sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        float phase = time * Mth.TWO_PI / 240;
        for (int i = 0; i < 3; i++) {
            int[] colors = COLORS[i];
            float angle = phase + i * Mth.TWO_PI / 3;
            for (int j = 18; j >= 0; j--) {
                float a = angle - j * 0.054F;
                float x = Mth.cos(a) * 0.78F;
                float y = Mth.sin(a) * 0.66F;
                float depth = 0.46F + 0.13F * Mth.sin(2 * a + phase);
                pose.pushPose();
                pose.translate(x * cos + depth * sin, y, x * sin - depth * cos);
                pose.mulPose(camera.rotation());
                Pixels p = new Pixels(pose.last().pose(), out);
                if (j == 0) {
                    drawMoon(p, colors);
                    if (flash > 0) {
                        p.star(0, 0, 0.55F + flash * 0.6F, colors[2], flash);
                        p.star(0, 0, 0.32F + flash * 0.52F, 0xffffff, flash);
                    }
                } else {
                    float fade = 1 - j / 19F;
                    p.box(0, 0, 0.035F * fade, 0.035F * fade, colors[2], fade);
                    if (j % 5 == 0) p.star(0.03F * Mth.sin(j), 0.06F * Mth.cos(j), 0.07F * fade, colors[3], fade);
                }
                pose.popPose();
            }
        }
    }

    private static void drawMoon(Pixels p, int[] colors) {
        for (int i = 1; i <= 5; i++) {
            float size = 0.24F + i * 0.04F;
            p.box(0, 0, size, size, colors[2], 0.046F);
        }
        for (int row = 0; row < FACE.length; row++) {
            String line = FACE[row];
            for (int col = 0; col < line.length(); ) {
                char tone = line.charAt(col);
                int end = col + 1;
                while (end < line.length() && line.charAt(end) == tone) end++;
                if (tone != ' ') p.box((col + end - 11) * 0.011F, (5 - row) * 0.022F,
                        (end - col) * 0.022F, 0.022F, colors[tone - '0'], 1);
                col = end;
            }
        }
        p.star(-0.09F, 0.095F, 0.095F, colors[3], 1);
    }
}
