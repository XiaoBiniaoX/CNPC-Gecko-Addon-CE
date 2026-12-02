package com.goodbird.cnpcgeckoaddon.compat.cnpcplus;

import com.goodbird.cnpcgeckoaddon.CNPCGeckoAddon;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;

/** Optional common-side display export. Loading this class needs no CNPCplus classes. */
public final class CnpcPlusPreviewCompat {
    public static final ResourceLocation ID = new ResourceLocation(CNPCGeckoAddon.MODID, "model");

    public static boolean isAvailable() {
        return Loader.isModLoaded("cnpcplus") && CnpcPlusPreviewCompat.class.getClassLoader()
                .getResource("bin/cnpcplus/api/preview/ClonePreviewApi.class") != null;
    }

    public static void register() {
        if (isAvailable()) Registration.register();
    }

    private static final class Registration {
        static void register() {
            bin.cnpcplus.api.preview.ClonePreviewApi.register(ID, (savedNpc, worldDirectory) -> {
                if (!"cnpcgeckoaddon:custommodelentity".equals(savedNpc.getCompoundTag("NpcModelData").getString("EntityName"))
                        || !savedNpc.hasKey("Model", 8)) return null;
                NBTTagCompound visual = new NBTTagCompound();
                for (String key : new String[]{"Model", "AnimFile", "IdleAnim"}) visual.setString(key, savedNpc.getString(key));
                return visual;
            });
        }
    }
}
