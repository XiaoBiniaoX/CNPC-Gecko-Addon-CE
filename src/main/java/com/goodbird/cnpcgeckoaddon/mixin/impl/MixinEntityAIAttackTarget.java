package com.goodbird.cnpcgeckoaddon.mixin.impl;

import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import com.goodbird.cnpcgeckoaddon.utils.MeleeAttackRange;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.ai.EntityAIAttackTarget;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAIAttackTarget.class)
public class MixinEntityAIAttackTarget {
    @Shadow(remap = false)
    private EntityNPCInterface npc;

    @Shadow(remap = false)
    private LivingEntity entityTarget;

    @Inject(method = "tick", at = @At(value = "INVOKE",
            target = "Lnoppes/npcs/entity/EntityNPCInterface;canNpcSee(Lnet/minecraft/world/entity/Entity;)Z",
            remap = false), cancellable = true, remap = false, require = 1)
    private void cnpcgeckoaddon$checkMeleeRange(CallbackInfo ci) {
        if (!(npc instanceof EntityCustomNpc customNpc)) return;
        if (!(customNpc.modelData.getEntity(npc) instanceof EntityCustomModel)) return;
        if (!MeleeAttackRange.isWithinRange(npc.getBoundingBox(), entityTarget.getBoundingBox(), npc.stats.melee.getRange())) {
            ci.cancel();
        }
    }
}
