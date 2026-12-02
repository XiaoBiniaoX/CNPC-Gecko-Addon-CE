package com.goodbird.cnpcgeckoaddon.compat.cnpcplus;

import com.goodbird.cnpcgeckoaddon.CNPCGeckoAddon;
import java.nio.file.Files;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import top.cnpcplus.api.preview.ClonePreviewApi;

/** 可选公共模块：只从存档导出显示字段，不加载客户端或创建实体。 */
@EventBusSubscriber(modid = CNPCGeckoAddon.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class CnpcPlusPreviewCompat {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(CNPCGeckoAddon.MODID, "model");

    private CnpcPlusPreviewCompat() {}

    /** 同号旧版 CNPCplus 可能没有此 API，不能仅凭版本号接入。 */
    public static boolean isAvailable() {
        var mod = ModList.get().getModFileById("cnpcplus");
        return mod != null && Files.isRegularFile(mod.getFile().findResource(
                "top", "cnpcplus", "api", "preview", "ClonePreviewApi.class"));
    }

    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        if (isAvailable()) event.enqueueWork(Registration::register);
    }

    private static final class Registration {
        private static void register() {
            ClonePreviewApi.register(ID, (savedNpc, worldDirectory) -> snapshot(savedNpc));
        }
    }

    private static CompoundTag snapshot(CompoundTag savedNpc) {
        if (!"cnpcgeckoaddon:custommodelentity".equals(savedNpc.getCompound("NpcModelData").getString("EntityName"))
                || !savedNpc.contains("Model", Tag.TAG_STRING)) return null;
        CompoundTag visual = new CompoundTag();
        for (String key : new String[]{"Model", "AnimFile", "IdleAnim"}) {
            visual.putString(key, savedNpc.getString(key));
        }
        return visual;
    }
}
