package com.goodbird.cnpcgeckoaddon.entity;

import com.goodbird.cnpcgeckoaddon.CNPCGeckoAddon;
import com.goodbird.cnpcgeckoaddon.mixin.IDataDisplay;
import com.goodbird.cnpcgeckoaddon.network.NetworkWrapper;
import com.goodbird.cnpcgeckoaddon.network.PacketInstructionKeyframe;
import com.goodbird.cnpcgeckoaddon.network.PacketSyncAnimation;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import noppes.npcs.entity.EntityNPCInterface;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.keyframe.event.CustomInstructionKeyframeEvent;
import software.bernie.geckolib.util.GeckoLibUtil;

public class EntityCustomModel extends Animal implements GeoEntity {
    private AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public ResourceLocation modelResLoc = ResourceLocation.fromNamespaceAndPath(CNPCGeckoAddon.MODID, "geo/geo_npc.geo.json");
    public ResourceLocation animResLoc = ResourceLocation.fromNamespaceAndPath(CNPCGeckoAddon.MODID, "animations/geo_npc.animation.json");
    public ResourceLocation textureResLoc = ResourceLocation.fromNamespaceAndPath("customnpcs","textures/entity/humanmale/steve.png");
    public String idleAnim = "";
    public String walkAnim = "";
    public String manualAnimName = null;
    public String dialogAnimName = null;
    public boolean manualAnimInstant = false;
    private RawAnimation manualAnimRaw = null;
    private RawAnimation dialogAnimRaw = null;
    private RawAnimation deathAnimRaw = null;
    private boolean manualAnimationIsScript = true;
    private boolean deathStateObserved;
    private boolean resetAfterDeath;
    public ItemStack leftHeldItem;
    public String headBoneName = "head";
    private EntityDimensions dims;
    public float size = 5.0f;
    public EntityNPCInterface owner;
    public static final int MAX_ATTACKS = 20;
    public String[] attackAnimNames = new String[MAX_ATTACKS];
    public int[] attackWeights = new int[MAX_ATTACKS];
    public float[] attackFrames = new float[MAX_ATTACKS];
    public String[] attackSoundNames = new String[MAX_ATTACKS];
    public int attackCount = 0;
    public Entity attackingTarget = null;
    public String currentAttackAnim = null;
    public float currentAttackFrame = 0;
    public int attackAnimStartTick = 0;
    public boolean attackDamageDealt = false;
    public boolean frameAttackInProgress = false;
    public boolean hurtAnimationPlaying = false;
    public String currentAttackSound = null;

    public static final int MAX_HURTS = 20;
    public String[] hurtAnimNames = new String[MAX_HURTS];
    public int[] hurtWeights = new int[MAX_HURTS];
    public String[] hurtSoundNames = new String[MAX_HURTS];
    public int hurtAnimCount = 0;
    public static final int MAX_DEATHS = 20;
    public String[] deathAnimNames = new String[MAX_DEATHS];
    public int[] deathWeights = new int[MAX_DEATHS];
    public float[] deathHealthThresholds = new float[MAX_DEATHS];
    public float[] deathAnimDurations = new float[MAX_DEATHS];
    public String[] deathSoundNames = new String[MAX_DEATHS];
    public String currentDeathSound;
    public int deathAnimCount = 0;
    public boolean deathAnimationPlaying = false;

    public String deathAnimToPlay = null;
    public boolean deathPoseFrozen = false;
    public boolean deadWithoutAnim = false;

    private String currentBaseAnimName = "";
    private int stableTicks = 0;
    private boolean wasMoving = false;
    private static final int STABLE_THRESHOLD = 3;

    private PlayState predicateMovement(AnimationState<EntityCustomModel> event) {
        AnimationController<?> controller = event.getController();
        updateDeathState();
        boolean justRevived = resetAfterDeath;
        if (resetAfterDeath) {
            resetAfterDeath = false;
            if (manualAnimName == null) {
                controller.stop();
                controller.forceAnimationReset();
            }
        }

        if (manualAnimName != null) {
            if (manualAnimRaw != null
                    && controller.getCurrentRawAnimation() == manualAnimRaw
                    && controller.getAnimationState() == AnimationController.State.STOPPED) {
                manualAnimName = null;
                manualAnimRaw = null;
                currentBaseAnimName = "";
            } else {
                if (manualAnimRaw == null || controller.getCurrentRawAnimation() != manualAnimRaw) {
                    manualAnimRaw = RawAnimation.begin().thenPlay(manualAnimName);
                    controller.forceAnimationReset();
                }
                controller.transitionLength(0);
                controller.setAnimation(manualAnimRaw);
                return PlayState.CONTINUE;
            }
        }

        if (deathAnimationPlaying && deathAnimToPlay != null) {
            if (deathAnimRaw == null) deathAnimRaw = RawAnimation.begin().thenPlayAndHold(deathAnimToPlay);
            controller.transitionLength(0);
            if (controller.getCurrentRawAnimation() != deathAnimRaw) {
                controller.forceAnimationReset();
                controller.setAnimation(deathAnimRaw);
            }
            return PlayState.CONTINUE;
        }

        if (dialogAnimName != null) {
            if (dialogAnimRaw != null
                    && controller.getCurrentRawAnimation() == dialogAnimRaw
                    && controller.getAnimationState() == AnimationController.State.STOPPED) {
                dialogAnimName = null;
            } else {
                if (dialogAnimRaw == null || controller.getCurrentRawAnimation() != dialogAnimRaw) {
                    dialogAnimRaw = RawAnimation.begin().thenPlay(dialogAnimName);
                    controller.forceAnimationReset();
                }
                controller.transitionLength(0);
                controller.setAnimation(dialogAnimRaw);
                return PlayState.CONTINUE;
            }
        }

        boolean isMoving = !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F) && !walkAnim.isEmpty();
        if (isMoving == wasMoving) {
            if (stableTicks < 20) stableTicks++;
        } else {
            stableTicks = 0;
            wasMoving = isMoving;
        }

        String targetAnim;
        if (stableTicks >= STABLE_THRESHOLD || currentBaseAnimName.isEmpty()) {
            targetAnim = isMoving ? walkAnim : idleAnim;
        } else {
            targetAnim = currentBaseAnimName;
        }

        if (targetAnim == null || targetAnim.isEmpty()) {
            return PlayState.STOP;
        }

        boolean animChanged = !targetAnim.equals(currentBaseAnimName);
        boolean stopped = controller.getAnimationState() == AnimationController.State.STOPPED;

        if (animChanged || stopped) {
            currentBaseAnimName = targetAnim;
            if (stopped) {
                controller.forceAnimationReset();
            }
            int configuredTransition = 10;
            if (owner != null) {
                configuredTransition = ((IDataDisplay) owner.display).getCustomModelData().getTransitionLengthTicks();
            }
            controller.transitionLength(0);
            controller.setAnimation(RawAnimation.begin().thenLoop(targetAnim));
            controller.transitionLength(justRevived ? 0 : configuredTransition);
        }

        return PlayState.CONTINUE;
    }

    public EntityCustomModel(EntityType<? extends Animal> type, Level worldIn) {
        super(type, worldIn);
        this.noCulling = true;
    }

    public void setSize(float width, float height) {
        dims = EntityDimensions.scalable(width, height);
    }

    public ResourceLocation getOverlayTexture() {
        if (owner == null || owner.display.getOverlayTexture().isEmpty()) return null;
        return ResourceLocation.tryParse(owner.display.getOverlayTexture());
    }

    public boolean isOverlayGlowing() {
        return owner != null && owner.display.isOverlayGlowing();
    }

    @Override
    public EntityDimensions getDimensions(Pose p_213305_1_) {
        if(dims==null){
            dims = EntityDimensions.scalable(0.7F, 2F);
        }
        return dims;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 10, this::predicateMovement).setCustomInstructionKeyframeHandler(this::handleCustomInstruction));
    }

    public void handleCustomInstruction(CustomInstructionKeyframeEvent<EntityCustomModel> event) {
        NetworkWrapper.sendToServer(new PacketInstructionKeyframe(owner.getId(), event.getKeyframeData().getInstructions()));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }

    @Override
    public double getTick(Object entity) {
        if (owner != null) return owner.tickCount;
        return tickCount;
    }

    public void startAttackAnimation(String animName, float frameThreshold, Entity target) {
        if (isOwnerDead()) return;
        this.currentAttackAnim = animName;
        this.currentAttackFrame = frameThreshold;
        this.attackingTarget = target;
        this.attackDamageDealt = false;
        this.currentAttackSound = null;
        for (int i = 0; i < attackCount; i++) {
            if (animName.equals(attackAnimNames[i])) {
                this.currentAttackSound = attackSoundNames[i];
                break;
            }
        }
        setManualAnimation(animName, false, false);
        if (!level().isClientSide && owner != null) {
            NetworkWrapper.sendAll(new PacketSyncAnimation(owner.getId(), animName, false, PacketSyncAnimation.TYPE_ATTACK));
        }
    }

    public void resetAttackState() {
        currentAttackAnim = null;
        attackingTarget = null;
        currentAttackFrame = 0;
        attackAnimStartTick = 0;
        attackDamageDealt = false;
        frameAttackInProgress = false;
        currentAttackSound = null;
    }

    public boolean isOwnerDead() {
        return owner != null && (owner.isKilled() || owner.isDeadOrDying());
    }

    /** 死亡跟随宿主状态，普通躺下和旧 duration 配置不参与判定。 */
    public void updateDeathState() {
        if (isOwnerDead()) {
            if (!deathStateObserved) {
                deathStateObserved = true;
                resetAttackState();
                dialogAnimName = null;
                dialogAnimRaw = null;
                if (!manualAnimationIsScript) {
                    manualAnimName = null;
                    manualAnimRaw = null;
                }
            }
        } else if (deathStateObserved || deathAnimationPlaying || deadWithoutAnim) {
            deathStateObserved = false;
            deathAnimationPlaying = false;
            deathAnimToPlay = null;
            deathAnimRaw = null;
            deathPoseFrozen = false;
            deadWithoutAnim = false;
            currentDeathSound = null;
            currentBaseAnimName = "";
            stableTicks = STABLE_THRESHOLD;
            resetAfterDeath = true;
        }
    }

    public void setManualAnimation(String animName, boolean instant, boolean scripted) {
        updateDeathState();
        if (!scripted && isOwnerDead()) return;
        manualAnimName = animName;
        manualAnimInstant = instant;
        manualAnimationIsScript = scripted;
        manualAnimRaw = null;
    }

    public void playDeathAnimation(String deathAnimName) {
        updateDeathState();
        // 复活后才收到的旧请求不能重新挂上死亡姿势。
        if (!isOwnerDead() || deathAnimName == null || deathAnimName.isEmpty() || deathAnimationPlaying) return;
        deathAnimToPlay = deathAnimName;
        deathAnimRaw = null;
        deathAnimationPlaying = true;
        if (!level().isClientSide && owner != null) {
            NetworkWrapper.sendAll(new PacketSyncAnimation(owner.getId(), deathAnimName, false, PacketSyncAnimation.TYPE_DEATH));
        }
    }

    public String pickWeightedDeathAnim() {
        currentDeathSound = null;
        int totalWeight = 0;
        int validCount = 0;
        for (int i = 0; i < deathAnimCount; i++) {
            if (deathAnimNames[i] != null && !deathAnimNames[i].isEmpty()) {
                totalWeight += Math.max(deathWeights[i], 0);
                validCount++;
            }
        }
        if (validCount == 0 || owner == null) return null;
        if (totalWeight <= 0) {
            int idx = owner.getRandom().nextInt(validCount);
            int n = 0;
            for (int i = 0; i < deathAnimCount; i++) {
                if (deathAnimNames[i] != null && !deathAnimNames[i].isEmpty()) {
                    if (n++ == idx) {
                        currentDeathSound = deathSoundNames[i];
                        return deathAnimNames[i];
                    }
                }
            }
        }
        int rand = owner.getRandom().nextInt(totalWeight);
        int cumulative = 0;
        for (int i = 0; i < deathAnimCount; i++) {
            if (deathAnimNames[i] != null && !deathAnimNames[i].isEmpty()) {
                cumulative += Math.max(deathWeights[i], 0);
                if (rand < cumulative) {
                    currentDeathSound = deathSoundNames[i];
                    return deathAnimNames[i];
                }
            }
        }
        return null;
    }

    public void playHurtAnimation(String hurtAnimName) {
        if (isOwnerDead()) return;
        if (hurtAnimName == null || hurtAnimName.isEmpty()) return;
        if (this.currentAttackAnim != null) return;
        setManualAnimation(hurtAnimName, true, false);
        if (!level().isClientSide && owner != null) {
            NetworkWrapper.sendAll(new PacketSyncAnimation(owner.getId(), hurtAnimName, true, PacketSyncAnimation.TYPE_HURT));
        }
    }

    public String pickWeightedHurtAnim() {
        int totalWeight = 0;
        int validCount = 0;
        for (int i = 0; i < hurtAnimCount; i++) {
            if (hurtAnimNames[i] != null && !hurtAnimNames[i].isEmpty()) {
                totalWeight += Math.max(hurtWeights[i], 0);
                validCount++;
            }
        }
        if (validCount == 0 || owner == null) return null;
        if (totalWeight <= 0) {
            int idx = owner.getRandom().nextInt(validCount);
            int n = 0;
            for (int i = 0; i < hurtAnimCount; i++) {
                if (hurtAnimNames[i] != null && !hurtAnimNames[i].isEmpty()) {
                    if (n++ == idx) return hurtAnimNames[i];
                }
            }
        }
        int rand = owner.getRandom().nextInt(totalWeight);
        int cumulative = 0;
        for (int i = 0; i < hurtAnimCount; i++) {
            if (hurtAnimNames[i] != null && !hurtAnimNames[i].isEmpty()) {
                cumulative += Math.max(hurtWeights[i], 0);
                if (rand < cumulative) return hurtAnimNames[i];
            }
        }
        return null;
    }

    @Override
    public void tick() {
        this.tickCount++;
        // Don't call super.tick() — model entity is purely visual.
        // super.tick() would process entity AI, hurt/death timers etc which can cause
        // the NPC to get stuck in a limbo state (HP=0, no collision, still rendered)
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return null;
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return false;
    }

    public double getAttributeValue(Holder<Attribute> p_233637_1_) {
        try {
            return this.getAttributes().getValue(p_233637_1_);
        }catch (Exception e){
            return 1.0;
        }
    }
}
