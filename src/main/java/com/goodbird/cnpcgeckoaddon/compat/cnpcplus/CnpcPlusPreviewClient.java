package com.goodbird.cnpcgeckoaddon.compat.cnpcplus;

import com.goodbird.cnpcgeckoaddon.CNPCGeckoAddon;
import com.goodbird.cnpcgeckoaddon.client.gui.GeckoPreview;
import com.goodbird.cnpcgeckoaddon.utils.NpcTextureUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import top.cnpcplus.api.preview.ClientClonePreviewApi;

/** 仅物理客户端订阅，公共模块不引用此类。 */
@EventBusSubscriber(modid = CNPCGeckoAddon.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
                    // 仅缓存生成/失效时绘制；宿主管理离屏裁剪和贴图生命周期。
                    preview.render(view.graphics(), view.x(), view.y(), view.width(), view.height(),
                            model, animationFile, texture, overlay, animation, view.rotation() - 180, 1, false);
                    return true;
                };
            });
        }
    }
}
