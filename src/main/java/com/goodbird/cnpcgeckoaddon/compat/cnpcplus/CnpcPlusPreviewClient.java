package com.goodbird.cnpcgeckoaddon.compat.cnpcplus;

import com.goodbird.cnpcgeckoaddon.client.gui.GeckoPreview;
import com.goodbird.cnpcgeckoaddon.utils.NpcTextureUtils;
import net.minecraft.util.ResourceLocation;

/** Only called by ClientProxy; the API implementation is loaded after availability checks. */
public final class CnpcPlusPreviewClient {
    public static void register() {
        if (!CnpcPlusPreviewCompat.isAvailable()) return;
        try {
            ClassLoader loader = CnpcPlusPreviewClient.class.getClassLoader();
            Class<?> api = Class.forName("bin.cnpcplus.api.preview.ClientClonePreviewApi", false, loader);
            Class<?> factory = Class.forName("bin.cnpcplus.api.preview.ClientClonePreviewApi$Factory", false, loader);
            api.getMethod("registerStatic", ResourceLocation.class, factory);
        } catch (ClassNotFoundException | NoSuchMethodException unavailable) {
            return;
        }
        Registration.register();
    }

    private static final class Registration {
        static void register() {
            bin.cnpcplus.api.preview.ClientClonePreviewApi.registerStatic(CnpcPlusPreviewCompat.ID, (npc, visual) -> {
                GeckoPreview preview = new GeckoPreview(npc);
                String model = visual.getString("Model"), animationFile = visual.getString("AnimFile"), animation = visual.getString("IdleAnim");
                ResourceLocation texture = NpcTextureUtils.getNpcTexture(npc);
                ResourceLocation overlay = npc.display.getOverlayTexture().isEmpty() ? null : new ResourceLocation(npc.display.getOverlayTexture());
                return view -> {
                    // CNPCplus owns the cache and clipping, including local FBO coordinates.
                    preview.render(view.x(), view.y(), view.width(), view.height(), npc, model, animationFile,
                            texture, overlay, animation, view.rotation() - 180, 1, false);
                    return true;
                };
            });
        }
    }
}
