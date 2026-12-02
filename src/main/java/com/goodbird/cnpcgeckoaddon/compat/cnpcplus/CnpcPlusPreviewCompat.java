package com.goodbird.cnpcgeckoaddon.compat.cnpcplus;

import com.goodbird.cnpcgeckoaddon.CNPCGeckoAddon;
import java.nio.file.Files;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import top.cnpcplus.api.preview.ClonePreviewApi;

/** 可选公共模块：只从存档导出显示字段，不加载客户端或创建实体。 */
@Mod.EventBusSubscriber(modid = CNPCGeckoAddon.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CnpcPlusPreviewCompat {
    public static final ResourceLocation ID = new ResourceLocation(CNPCGeckoAddon.MODID, "model");

    private CnpcPlusPreviewCompat() {}

    /** 兼容未安装 CNPCplus 或尚无公开预览 API 的旧包。 */
    public static boolean isAvailable() {
        var mod = ModList.get().getModFileById("cnpcplus");
        return mod != null && Files.isRegularFile(mod.getFile().findResource(
                "top", "cnpcplus", "api", "preview", "ClonePreviewApi.class"));
    }

    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        if (isAvailable()) event.enqueueWork(() -> ClonePreviewApi.register(ID, (savedNpc, worldDirectory) -> snapshot(savedNpc)));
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
