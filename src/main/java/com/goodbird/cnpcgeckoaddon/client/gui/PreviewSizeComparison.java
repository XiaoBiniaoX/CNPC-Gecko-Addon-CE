package com.goodbird.cnpcgeckoaddon.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import java.awt.image.BufferedImage;
import java.util.Locale;

/** Rebuild the diagram and labels only when dimensions, layout or language change. */
public final class PreviewSizeComparison implements AutoCloseable {
    private ResourceLocation texture;
    private String language;
    private int width, height;
    private float modelW, modelH, boxW, boxH;
    private final String[] titles = new String[2], values = new String[2];

    public static int heightFor(int width) { return width < 176 ? 88 : 46; }

    public void render(int x, int y, int width, float modelW, float modelH, float boxW, float boxH) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        String language = mc.getLanguageManager().getCurrentLanguage().getLanguageCode();
        if (texture == null || this.width != width || this.modelW != modelW || this.modelH != modelH
                || this.boxW != boxW || this.boxH != boxH || !language.equals(this.language)) {
            close();
            this.width = width; this.height = heightFor(width);
            this.modelW = modelW; this.modelH = modelH; this.boxW = boxW; this.boxH = boxH;
            this.language = language;
            boolean stacked = width < 176;
            int cellW = stacked ? width : width / 2, cellH = stacked ? height / 2 : height;
            float maxDim = Math.max(0.01F, Math.max(Math.max(modelW, modelH), Math.max(boxW, boxH)));
            float scale = Math.min((cellH - 27) / maxDim, (cellW - 12) / maxDim);
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            for (int i = 0; i < 2; i++) {
                int left = (stacked ? 0 : cellW * i) + 6, top = stacked ? cellH * i : 0;
                int w = Math.max(2, Math.round((i == 0 ? modelW : boxW) * scale));
                int h = Math.max(2, Math.round((i == 0 ? modelH : boxH) * scale));
                int bottom = top + cellH - 4, color = i == 0 ? 0xffffffff : 0xff55ff55;
                for (int py = 0; py < h; py++) for (int px = 0; px < w; px++)
                    image.setRGB(left + px, bottom - h + py, px == 0 || px == w - 1 || py == 0 || py == h - 1
                            ? color : i == 0 ? 0x66ffffff : 0x6655ff55);
                titles[i] = font.trimStringToWidth((i == 0 ? "A " : "B ")
                        + GuiGeckoEditor.text(i == 0 ? "model_bounds" : "configured_hitbox"), cellW - 12);
                values[i] = font.trimStringToWidth(String.format(Locale.ROOT, "%.2f×%.2f ",
                        i == 0 ? modelW : boxW, i == 0 ? modelH : boxH) + GuiGeckoEditor.text("blocks"), cellW - 12);
            }
            texture = mc.getTextureManager().getDynamicTextureLocation("gecko_size_comparison", new DynamicTexture(image));
        }
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        mc.getTextureManager().bindTexture(texture);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, width, height, width, height);
        GlStateManager.disableBlend();
        for (int i = 0; i < 2; i++) {
            int left = x + (width < 176 ? 0 : width / 2 * i) + 6;
            int top = y + (width < 176 ? height / 2 * i : 0), color = i == 0 ? 0xffffff : 0xaaffaa;
            font.drawString(titles[i], left, top + 2, color);
            font.drawString(values[i], left, top + 13, color);
        }
    }

    public String tooltip(int x, int y) {
        if (texture == null || x < 0 || x >= width || y < 0 || y >= height) return "";
        return GuiGeckoEditor.text((width < 176 ? y < height / 2 : x < width / 2) ? "model_bounds_help" : "hitbox_size_help");
    }

    @Override public void close() {
        if (texture != null) Minecraft.getMinecraft().getTextureManager().deleteTexture(texture);
        texture = null;
    }
}
