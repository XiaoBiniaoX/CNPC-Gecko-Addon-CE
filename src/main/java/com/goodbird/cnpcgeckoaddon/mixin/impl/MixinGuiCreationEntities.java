package com.goodbird.cnpcgeckoaddon.mixin.impl;

import com.goodbird.cnpcgeckoaddon.client.gui.GeckoPreview;
import com.goodbird.cnpcgeckoaddon.client.gui.GuiGeckoEditor;
import com.goodbird.cnpcgeckoaddon.client.gui.PreviewSizeComparison;
import com.goodbird.cnpcgeckoaddon.compat.npcpathfinding.NpcPathfindingCompat;
import com.goodbird.cnpcgeckoaddon.data.CustomModelData;
import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import com.goodbird.cnpcgeckoaddon.mixin.IDataDisplay;
import com.goodbird.cnpcgeckoaddon.utils.NpcTextureUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.client.gui.model.GuiCreationEntities;
import noppes.npcs.client.gui.model.GuiCreationScreenInterface;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiCreationEntities.class)
public class MixinGuiCreationEntities extends GuiCreationScreenInterface {

    @Unique
    private GeckoPreview gecko$preview;
    @Unique
    private final PreviewSizeComparison gecko$sizes = new PreviewSizeComparison();

    public MixinGuiCreationEntities() {
        super(null);
    }

    @Inject(method = "init",at = @At("TAIL"))
    public void init(CallbackInfo ci){
        if(npc instanceof EntityCustomNpc customNpc && customNpc.modelData.getEntity(npc) instanceof EntityCustomModel) {
            this.addButton(new GuiButtonNop(this, 202, guiLeft + 126, guiTop + 25, imageWidth - 150, 20,
                    GuiGeckoEditor.text("editor"), b -> setSubGui(new GuiGeckoEditor(npc, 0))));
        }
    }

    @Override
    public void drawNpc(GuiGraphics graphics, LivingEntity entity, int x, int y, float zoomed, int rotation) {
        if(wrapper.subgui != null) return;
        if (!(playerdata.getEntity(npc) instanceof EntityCustomModel)) {
            super.drawNpc(graphics, entity, x, y, zoomed, rotation);
            return;
        }
        if (gecko$preview == null) gecko$preview = new GeckoPreview(npc);
        CustomModelData data = ((IDataDisplay)npc.display).getCustomModelData();
        int px = guiLeft + 126, py = guiTop + 51, pw = imageWidth - 134, ph = 152;
        graphics.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, 0xff777777);
        graphics.fill(px, py, px + pw, py + ph, 0xff252525);
        int viewH = ph - PreviewSizeComparison.heightFor(pw);
        gecko$preview.render(graphics, px, py, pw, viewH, data.getModel(), data.getAnimFile(),
                NpcTextureUtils.getNpcTexture(npc), npc.display.getOverlayTexture().isEmpty() ? null : ResourceLocation.tryParse(npc.display.getOverlayTexture()),
                data.getIdleAnim(), rotation, 1);
        NpcPathfindingCompat.CollisionSize attachedSize = NpcPathfindingCompat.getAttachedCollisionSize(npc);
        gecko$sizes.render(graphics, font, px, py + viewH, pw, gecko$preview.modelWidth(),
                gecko$preview.modelHeight(), attachedSize == null ? data.getWidth() : attachedSize.width(),
                attachedSize == null ? data.getHeight() : attachedSize.height(), attachedSize != null);
        String help = gecko$sizes.tooltip(wrapper.mouseX - px, wrapper.mouseY - py - viewH);
        if (!help.isEmpty()) {
            graphics.renderTooltip(font, font.split(net.minecraft.network.chat.Component.literal(help), 240), wrapper.mouseX, wrapper.mouseY);
        }
    }

    @Override
    public void removed() {
        gecko$sizes.close();
        super.removed();
    }
}
