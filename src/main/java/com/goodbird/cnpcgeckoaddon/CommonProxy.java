package com.goodbird.cnpcgeckoaddon;


import com.goodbird.cnpcgeckoaddon.data.CapabilityHandler;
import com.goodbird.cnpcgeckoaddon.data.CustomModelData;
import com.goodbird.cnpcgeckoaddon.data.CustomModelDataStorage;
import com.goodbird.cnpcgeckoaddon.data.ICustomModelData;
import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import com.goodbird.cnpcgeckoaddon.event.HurtSoundEvents;
import com.goodbird.cnpcgeckoaddon.network.NetworkWrapper;
import com.goodbird.cnpcgeckoaddon.tile.TileEntityCustomModel;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent ev){
        EntityRegistry.registerModEntity(new ResourceLocation(CNPCGeckoAddon.MODID,"CustomModelEntity"), EntityCustomModel.class, "Geckolib Model", 0, CNPCGeckoAddon.instance, 64, 10, false);
    }

    public void init(FMLInitializationEvent ev){
        NetworkWrapper.init();
        GameRegistry.registerTileEntity(TileEntityCustomModel.class, "custommodeltile");
        CapabilityManager.INSTANCE.register(ICustomModelData.class, new CustomModelDataStorage(), CustomModelData.class);
        MinecraftForge.EVENT_BUS.register(new CapabilityHandler());
        MinecraftForge.EVENT_BUS.register(new HurtSoundEvents());
        com.goodbird.cnpcgeckoaddon.compat.cnpcplus.CnpcPlusPreviewCompat.register();
    }

    public World getWorldById(int id){
        return FMLCommonHandler.instance().getMinecraftServerInstance().worlds[id];
    }

    public void handleAnimation(com.goodbird.cnpcgeckoaddon.network.PacketSyncAnimation message) {}
    public void handleTileAnimation(com.goodbird.cnpcgeckoaddon.network.CPacketSyncTileManualAnim message) {}
}
