package com.goodbird.cnpcgeckoaddon.compat.cnpcplus;

import com.goodbird.cnpcgeckoaddon.CNPCGeckoAddon;
import com.goodbird.cnpcgeckoaddon.client.gui.GeckoPreview;
import com.goodbird.cnpcgeckoaddon.utils.NpcTextureUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import top.cnpcplus.api.preview.ClientClonePreviewApi;

/** 仅物理客户端订阅，公共模块不引用此类。 */
@Mod.EventBusSubscriber(modid = CNPCGeckoAddon.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CnpcPlusPreviewClient {
    private CnpcPlusPreviewClient() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        if (CnpcPlusPreviewCompat.isAvailable()) event.enqueueWork(Registration::register);
    }

    /** 安装可选依赖后才加载，避免事件订阅扫描解析缺失的 API 类型。 */
    private static final class Registration {
        private static void register() {
            ClientClonePreviewApi.registerStatic(CnpcPlusPreviewCompat.ID, (npc, visual) -> {
                GeckoPreview preview = new GeckoPreview(npc);
                String model = visual.getString("Model");
                String animationFile = visual.getString("AnimFile");
                String animation = visual.getString("IdleAnim");
                ResourceLocation texture = NpcTextureUtils.getNpcTexture(npc);
                ResourceLocation overlay = npc.display.getOverlayTexture().isEmpty() ? null
                        : ResourceLocation.tryParse(npc.display.getOverlayTexture());
                return view -> {
                    // 只在 CNPCplus 生成或更新缓存时绘制，角度对齐原 Gecko 预览的正面。
                    preview.render(view.graphics(), view.x(), view.y(), view.width(), view.height(),
                            model, animationFile, texture, overlay, animation, view.rotation() - 180, 1, false);
                    return true;
                };
            });
        }
    }
}
