package com.goodbird.cnpcgeckoaddon.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/** 两个配置界面共用的尺寸对比；尺寸变化时生成示意图，平常只贴缓存。 */
public final class PreviewSizeComparison implements AutoCloseable {
    private ResourceLocation texture;
    private Language language;
    private int width, height;
    private float modelW, modelH, boxW, boxH;
    private boolean effectiveHitbox;
    private final String[] titles = new String[2];
    private final String[] values = new String[2];

    public static int heightFor(int width) {
        return width < 176 ? 88 : 46;
    }

    public void render(GuiGraphics graphics, Font font, int x, int y, int width,
                       float modelW, float modelH, float boxW, float boxH, boolean effectiveHitbox) {
        modelW = Math.max(0.01f, modelW);
        modelH = Math.max(0.01f, modelH);
        boxW = Math.max(0.01f, boxW);
        boxH = Math.max(0.01f, boxH);
        if (texture == null || this.width != width || this.modelW != modelW || this.modelH != modelH
                || this.boxW != boxW || this.boxH != boxH || this.effectiveHitbox != effectiveHitbox
                || language != Language.getInstance()) {
            close();
            this.width = width;
            this.height = heightFor(width);
            this.modelW = modelW;
            this.modelH = modelH;
            this.boxW = boxW;
            this.boxH = boxH;
            this.effectiveHitbox = effectiveHitbox;
            language = Language.getInstance();
            boolean stacked = width < 176;
            int cellW = stacked ? width : width / 2;
            int cellH = stacked ? height / 2 : height;
            float maxDim = Math.max(Math.max(modelW, modelH), Math.max(boxW, boxH));
            float scale = Math.min((cellH - 27) / maxDim, (cellW - 12) / maxDim);
            NativeImage image = new NativeImage(width, height, true);
            for (int i = 0; i < 2; i++) {
                int left = (stacked ? 0 : cellW * i) + 6;
                int top = stacked ? cellH * i : 0;
                int w = Math.max(2, Math.round((i == 0 ? modelW : boxW) * scale));
                int h = Math.max(2, Math.round((i == 0 ? modelH : boxH) * scale));
                int bottom = top + cellH - 4;
                int color = i == 0 ? 0xffffffff : 0xff55ff55;
                image.fillRect(left, bottom - h, w, h, i == 0 ? 0x66ffffff : 0x6655ff55);
                image.fillRect(left, bottom - h, w, 1, color);
                image.fillRect(left, bottom - 1, w, 1, color);
                image.fillRect(left, bottom - h, 1, h, color);
                image.fillRect(left + w - 1, bottom - h, 1, h, color);
                titles[i] = font.plainSubstrByWidth((i == 0 ? "A " : "B ")
                        + GuiGeckoEditor.text(i == 0 ? "model_bounds" : effectiveHitbox ? "effective_hitbox" : "configured_hitbox"), cellW - 12);
                values[i] = font.plainSubstrByWidth(String.format(Locale.ROOT, "%.2f×%.2f ",
                        i == 0 ? modelW : boxW, i == 0 ? modelH : boxH) + GuiGeckoEditor.text("blocks"), cellW - 12);
            }
            texture = Minecraft.getInstance().getTextureManager().register("gecko_size_comparison", new DynamicTexture(image));
        }
        graphics.blit(texture, x, y, 0, 0, width, height, width, height);
        boolean stacked = width < 176;
        for (int i = 0; i < 2; i++) {
            int left = x + (stacked ? 0 : width / 2 * i) + 6;
            int top = y + (stacked ? height / 2 * i : 0);
            int color = i == 0 ? 0xffffff : 0xaaffaa;
            graphics.drawString(font, titles[i], left, top + 2, color, false);
            graphics.drawString(font, values[i], left, top + 13, color, false);
        }
    }

    public String tooltip(int relativeX, int relativeY) {
        if (texture == null || relativeX < 0 || relativeX >= width || relativeY < 0 || relativeY >= height) return "";
        boolean first = width < 176 ? relativeY < height / 2 : relativeX < width / 2;
        return GuiGeckoEditor.text(first ? "model_bounds_help" : effectiveHitbox ? "effective_hitbox_help" : "hitbox_size_help");
    }

    @Override
    public void close() {
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(texture);
            texture = null;
        }
    }
}
