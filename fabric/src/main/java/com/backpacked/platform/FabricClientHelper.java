// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.platform;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.backpacked.client.ClientHandler;
import com.backpacked.client.gui.screen.BackpackedConfigScreen;
import com.backpacked.client.renderer.entity.state.BackpackRenderState;
import com.backpacked.platform.services.IClientHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

public class FabricClientHelper implements IClientHelper
{
    private static final Method SETUP_ROTATIONS = findMethod(AvatarRenderer.class, "setupRotations", AvatarRenderState.class, PoseStack.class, float.class, float.class);

    @Override
    public void openConfigScreen()
    {
        Minecraft client = Minecraft.getInstance();
        client.gui.setScreen(new BackpackedConfigScreen(client.gui.screen()));
    }

    @Override
    public void invokeRotationSetup(AvatarRenderer<AbstractClientPlayer> renderer, AvatarRenderState state, PoseStack stack, float bodyRot, float scale)
    {
        try
        {
            SETUP_ROTATIONS.invoke(renderer, state, stack, bodyRot, scale);
        }
        catch(InvocationTargetException | IllegalAccessException e)
        {
            throw new RuntimeException(e);
        }
    }

    private static Method findMethod(Class<?> targetClass, String methodName, Class<?>... types)
    {
        try
        {
            Method method = targetClass.getDeclaredMethod(methodName, types);
            method.setAccessible(true);
            return method;
        }
        catch(NoSuchMethodException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void drawTooltip(GuiGraphicsExtractor extractor, Font font, List<ClientTooltipComponent> list, int mouseX, int mouseY, ClientTooltipPositioner positioner)
    {
        // TODO 26.1 test
        extractor.tooltip(font, list, mouseX, mouseY, positioner, null, true);
    }

    @Override
    public void setMousePos(double x, double y)
    {
        Window window = Minecraft.getInstance().getWindow();
        InputConstants.releaseMouse(window, x, y);
        MouseHandler handler = Minecraft.getInstance().mouseHandler;
        handler.xpos = x;
        handler.ypos = y;
    }

    @Override
    public void submitGuiElementRenderState(GuiGraphicsExtractor extractor, net.minecraft.client.renderer.state.gui.GuiElementRenderState state)
    {
        extractor.guiRenderState.addGuiElement(state);
    }

    @Override
    public void submitGuiPipRenderState(GuiGraphicsExtractor extractor, net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState state)
    {
        extractor.guiRenderState.addPicturesInPictureState(state);
    }

    @Override
    public @Nullable BackpackRenderState getBackpackRenderState(EntityRenderState state)
    {
        return state.getData(ClientHandler.BACKPACK_RENDER_STATE_KEY);
    }
}
