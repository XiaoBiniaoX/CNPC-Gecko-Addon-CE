package com.goodbird.cnpcgeckoaddon.mixin.impl;

import net.minecraft.world.entity.Entity;
import noppes.npcs.ai.EntityAIAttackTarget;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityAIAttackTarget.class, remap = false)
public abstract class MixinNpcMeleeAttackRange {
    @Shadow private EntityNPCInterface npc;

    /** CNPC 的近战最小距离用攻击者宽度作下限；用基础宽度避免自定义碰撞箱放大攻击距离。 */
    @Redirect(method = "m_8037_", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;m_20205_()F"), remap = false)
    private float cnpcgeckoaddon$useBaseNpcWidth(Entity entity) {
        if (entity != npc || npc.display == null) return entity.getBbWidth();
        return npc.baseSize.width * npc.display.getSize() * 0.2F;
    }
}
