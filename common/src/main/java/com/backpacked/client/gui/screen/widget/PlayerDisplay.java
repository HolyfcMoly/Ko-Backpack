// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

import com.mojang.math.Axis;
import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.core.ModAttachments;
import com.backpacked.util.ScreenUtil;
import com.backpacked.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.function.Supplier;

public class PlayerDisplay extends AbstractWidget
{
    private static final Identifier FRAME = Utils.id("backpack/frame");
    private static final int FRAME_OFFSET = 4;

    private final Player player;
    private final Supplier<CosmeticProperties> propertiesSupplier;

    private float rotationX = 35;
    private float rotationY = 10;
    private boolean grabbed;
    private int grabbedX;
    private int grabbedY;

    private float origBodyRot;
    private float origBodyRotOld;
    private float origYaw;
    private float origYawOld;
    private float origPitch;
    private float origPitchOld;
    private float origHeadYaw;
    private float origHeadYawOld;
    private CosmeticProperties origProperties;

    public PlayerDisplay(Player player, int x, int y, int width, int height, Supplier<CosmeticProperties> propertiesSupplier)
    {
        super(x, y, width, height, CommonComponents.EMPTY);
        this.player = player;
        this.propertiesSupplier = propertiesSupplier;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output)
    {
        this.defaultButtonNarrationText(output);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor extractor)
    {
        int mouseX = extractor.mouseX();
        int mouseY = extractor.mouseY();
        int widgetX = this.getX();
        int widgetY = this.getY();
        int widgetWidth = this.getWidth();
        int widgetHeight = this.getHeight();
        extractor.blitSprite(GuiPipeline.TEXTURED, FRAME, widgetX, widgetY, widgetWidth, widgetHeight);
        Matrix3x2fStack pose = extractor.pose();
        pose.pushMatrix();
        extractor.enableScissor(widgetX + FRAME_OFFSET, widgetY + FRAME_OFFSET, widgetX + widgetWidth - FRAME_OFFSET, widgetY + widgetHeight - FRAME_OFFSET);
        this.renderPlayerModel(extractor, widgetX, widgetY, widgetWidth, widgetHeight, mouseX, mouseY);
        extractor.disableScissor();
        pose.popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if(!this.active || !this.visible || !this.isValidClickButton(event.buttonInfo()))
            return false;

        if(ScreenUtil.isPointInArea((int) event.x(), (int) event.y(), this.getX() + FRAME_OFFSET, this.getY() + FRAME_OFFSET, this.getWidth() - FRAME_OFFSET * 2, this.getHeight() - FRAME_OFFSET * 2))
        {
            if(!this.grabbed)
            {
                this.grabbed = true;
                this.grabbedX = (int) event.x();
                this.grabbedY = (int) event.y();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        if(this.grabbed)
        {
            if(this.isValidClickButton(event.buttonInfo()))
            {
                this.rotationX += (float) (event.x() - this.grabbedX);
                this.rotationY += (float) (event.y() - this.grabbedY);
                this.grabbed = false;
                return true;
            }
        }
        return false;
    }

    private void renderPlayerModel(GuiGraphicsExtractor extractor, int x, int y, int width, int height, int mouseX, int mouseY)
    {
        if(this.player == null)
            return;

        this.captureValues();
        this.overrideValues();
        Quaternionf playerRotation = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf cameraRotation = new Quaternionf();
        cameraRotation.mul(Axis.XN.rotationDegrees(this.rotationY + (this.grabbed ? mouseY - this.grabbedY : 0)));
        cameraRotation.mul(Axis.YP.rotationDegrees(this.rotationX + (this.grabbed ? mouseX - this.grabbedX : 0)));
        playerRotation.mul(cameraRotation);
        EntityRenderState state = createPlayerRenderState(this.player);
        Vector3f box = new Vector3f(0, state.boundingBoxHeight / 2.0F + 0.0625F, 0);
        extractor.entity(state, (float) 70, box, playerRotation, cameraRotation, x, y, x + width, y + height);
        this.restoreValues();
    }

    private static EntityRenderState createPlayerRenderState(LivingEntity entity)
    {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super LivingEntity, ?> renderer = dispatcher.getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, 1.0F);
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        return state;
    }

    private void captureValues()
    {
        this.origBodyRot = this.player.yBodyRot;
        this.origBodyRotOld = this.player.yBodyRotO;
        this.origYaw = this.player.getYRot();
        this.origYawOld = this.player.yRotO;
        this.origPitch = this.player.getXRot();
        this.origPitchOld = this.player.xRotO;
        this.origHeadYaw = this.player.yHeadRot;
        this.origHeadYawOld = this.player.yHeadRotO;
        this.origProperties = this.player.getAttachedOrCreate(ModAttachments.COSMETIC_PROPERTIES).orElse(CosmeticProperties.DEFAULT);
    }

    private void overrideValues()
    {
        this.player.yBodyRot = 0;
        this.player.yBodyRotO = 0;
        this.player.setYRot(0);
        this.player.yRotO = 0;
        this.player.setXRot(15);
        this.player.xRotO = 15;
        this.player.yHeadRot = player.getYRot();
        this.player.yHeadRotO = player.getYRot();
        this.player.setAttached(ModAttachments.COSMETIC_PROPERTIES, Optional.ofNullable(this.propertiesSupplier.get()));
    }

    private void restoreValues()
    {
        this.player.yBodyRot = this.origBodyRot;
        this.player.yBodyRotO = this.origBodyRotOld;
        this.player.setYRot(this.origYaw);
        this.player.yRotO = this.origYawOld;
        this.player.setXRot(this.origPitch);
        this.player.xRotO = this.origPitchOld;
        this.player.yHeadRot = this.origHeadYaw;
        this.player.yHeadRotO = this.origHeadYawOld;
        this.player.setAttached(ModAttachments.COSMETIC_PROPERTIES, Optional.ofNullable(this.origProperties));
    }
}
