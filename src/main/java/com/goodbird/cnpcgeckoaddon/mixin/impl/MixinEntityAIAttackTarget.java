package com.goodbird.cnpcgeckoaddon.mixin.impl;

import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import com.goodbird.cnpcgeckoaddon.utils.MeleeAttackRange;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.ai.EntityAIAttackTarget;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityAIAttackTarget.class)
public class MixinEntityAIAttackTarget {
    @Shadow(remap = false)
    private EntityNPCInterface npc;

    @Shadow(remap = false)
    private LivingEntity entityTarget;

    @ModifyVariable(method = "tick", at = @At("STORE"), index = 3, name = "distance", require = 1, remap = false)
    private double cnpcgeckoaddon$useHitboxDistance(double distance) {
        return isGeckoModel() ? MeleeAttackRange.distanceSquared(npc.getBoundingBox(), entityTarget.getBoundingBox()) : distance;
    }

    @ModifyVariable(method = "tick", at = @At("STORE"), index = 5, name = "range", require = 1, remap = false)
    private double cnpcgeckoaddon$useConfiguredRange(double range) {
        if (!isGeckoModel()) return range;
        int meleeRange = npc.stats.melee.getRange();
        return (float)(meleeRange * meleeRange);
    }

    @ModifyVariable(method = "tick", at = @At("STORE"), index = 7, name = "minRange", require = 1, remap = false)
    private double cnpcgeckoaddon$capSightBypassRange(double minRange) {
        if (!isGeckoModel()) return minRange;
        int meleeRange = npc.stats.melee.getRange();
        return Math.min(minRange, (float)(meleeRange * meleeRange));
    }

    @Unique
    private boolean isGeckoModel() {
        return npc instanceof EntityCustomNpc customNpc
                && customNpc.modelData.getEntity(npc) instanceof EntityCustomModel;
    }
}
