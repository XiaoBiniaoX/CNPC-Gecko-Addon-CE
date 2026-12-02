package com.goodbird.cnpcgeckoaddon.compat.npcpathfinding;

import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraftforge.fml.ModList;
import noppes.npcs.entity.EntityNPCInterface;

import java.lang.reflect.Method;

/** CNPCpathfinding 可选客户端桥接；宿主渲染已应用的姿态不会重复应用。 */
public final class NpcPathfindingCompat {
    private static final String MOD_ID = "npcpathfindinglegacy";
    private static final boolean AVAILABLE = ModList.get().isLoaded(MOD_ID);
    private static final ThreadLocal<Integer> DELEGATED_RENDER_DEPTH = ThreadLocal.withInitial(() -> 0);

    private NpcPathfindingCompat() {}

    public static void beginDelegatedRender() {
        if (!AVAILABLE) return;
        DELEGATED_RENDER_DEPTH.set(DELEGATED_RENDER_DEPTH.get() + 1);
    }

    public static void endDelegatedRender() {
        if (!AVAILABLE) return;
        int depth = DELEGATED_RENDER_DEPTH.get() - 1;
        if (depth == 0) DELEGATED_RENDER_DEPTH.remove();
        else DELEGATED_RENDER_DEPTH.set(depth);
    }

    /** 独立绘制 Gecko 实体时补用攀附姿态；NPC 委托绘制时由宿主 renderer 负责。 */
    public static void applyStandaloneRotation(EntityCustomModel model, PoseStack pose, float partialTick) {
        if (!AVAILABLE || DELEGATED_RENDER_DEPTH.get() != 0 || model.owner == null) return;
        Registration.applyRotation(model.owner, pose, partialTick);
    }

    /** 读取当前实际旋转碰撞箱的世界投影尺寸；未攀附时返回 null，保留原配置显示。 */
    public static CollisionSize getAttachedCollisionSize(EntityNPCInterface npc) {
        if (!AVAILABLE) return null;
        return Registration.getAttachedCollisionSize(npc);
    }

    public record CollisionSize(float width, float height) {}

    /** 反射桥仅在检测到可选模组后初始化，不加入编译依赖，也不在缺少前置时解析其类。 */
    private static final class Registration {
        private static final Class<?> API = loadApi();
        private static final Method IS_ATTACHED = apiMethod("isAttached", EntityNPCInterface.class);
        private static final Method GET_ROTATION = apiMethod("getRenderRotation", EntityNPCInterface.class, float.class);

        private static void applyRotation(EntityNPCInterface npc, PoseStack pose, float partialTick) {
            pose.mulPose((org.joml.Quaternionf) invoke(GET_ROTATION, null, npc, partialTick));
        }

        private static CollisionSize getAttachedCollisionSize(EntityNPCInterface npc) {
            if (!(boolean) invoke(IS_ATTACHED, null, npc)) return null;
            var box = npc.getBoundingBox();
            return new CollisionSize((float) Math.max(box.getXsize(), box.getZsize()), (float) box.getYsize());
        }

        private static Object invoke(Method method, Object target, Object... arguments) {
            try {
                return method.invoke(target, arguments);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("CNPCpathfinding public API invocation failed: " + method.getName(), exception);
            }
        }

        private static Method apiMethod(String name, Class<?>... parameterTypes) {
            return apiMethod(API, name, parameterTypes);
        }

        private static Method apiMethod(Class<?> owner, String name, Class<?>... parameterTypes) {
            try {
                return owner.getMethod(name, parameterTypes);
            } catch (NoSuchMethodException exception) {
                throw new IllegalStateException("CNPCpathfinding public API method is unavailable: " + name, exception);
            }
        }

        private static Class<?> loadApi() {
            try {
                return Class.forName("top.npcpathfindinglegacy.api.AttachmentApi");
            } catch (ClassNotFoundException exception) {
                throw new IllegalStateException("CNPCpathfinding API is unavailable", exception);
            }
        }
    }
}
