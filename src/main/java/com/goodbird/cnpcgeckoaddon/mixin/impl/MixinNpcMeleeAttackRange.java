package com.goodbird.cnpcgeckoaddon.mixin.impl;

import noppes.npcs.ai.EntityAIAttackTarget;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = EntityAIAttackTarget.class, remap = false)
public abstract class MixinNpcMeleeAttackRange {
    @Shadow private EntityNPCInterface npc;
    @Shadow private LivingEntity entityTarget;

    /** AI 的距离变量统一表示双方最终碰撞箱的边界间距平方。 */
    @ModifyVariable(method = "m_8037_", at = @At("STORE"), ordinal = 3,
            remap = false, require = 1)
    private double cnpcgeckoaddon$meleeMinimumRange(double minRange) {
        // 仅保留数值容差：失去视线时，只能在双方碰撞箱接触处继续攻击。
        return 1.0E-6;
    }

    @ModifyVariable(method = "m_8037_", at = @At("STORE"), ordinal = 2,
            remap = false, require = 1)
    private double cnpcgeckoaddon$configuredMeleeRange(double range) {
        double reach = npc.stats.melee.getRange();
        return reach * reach;
    }

    @ModifyVariable(method = "m_8037_", at = @At("STORE"), ordinal = 1,
            remap = false, require = 1)
    private double cnpcgeckoaddon$collisionEdgeDistance(double distance) {
        if (entityTarget == null) return distance;
        AABB npcBox = npc.getBoundingBox();
        AABB targetBox = entityTarget.getBoundingBox();
        double x = Math.max(0, Math.max(npcBox.minX - targetBox.maxX, targetBox.minX - npcBox.maxX));
        double y = Math.max(0, Math.max(npcBox.minY - targetBox.maxY, targetBox.minY - npcBox.maxY));
        double z = Math.max(0, Math.max(npcBox.minZ - targetBox.maxZ, targetBox.minZ - npcBox.maxZ));
        return x * x + y * y + z * z;
    }

}
