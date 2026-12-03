package com.goodbird.cnpcgeckoaddon.mixin.impl;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PathNavigation.class)
public abstract class MixinNpcNavigationReach {
    /** 原版路点到达判定使用 CNPC 原生宽度，避免被放大的碰撞箱提前结束导航。 */
    @Redirect(method = "followThePath", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;getBbWidth()F"), require = 3)
    private float cnpcgeckoaddon$nativeNpcWidth(Mob mob) {
        if (mob instanceof EntityNPCInterface npc && npc.display != null) {
            return npc.baseSize.width * npc.display.getSize() * 0.2F;
        }
        return mob.getBbWidth();
    }
}
