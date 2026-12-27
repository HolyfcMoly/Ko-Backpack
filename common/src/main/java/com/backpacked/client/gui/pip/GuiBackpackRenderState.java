// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.pip;

import com.backpacked.client.renderer.backpack.BackpackRenderer;
import com.backpacked.client.renderer.backpack.LevelDataState;
import com.backpacked.client.renderer.backpack.LivingEntityDataState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

/** Screen-space backpack preview with separate clipping and drawing bounds. */
public record GuiBackpackRenderState(
        @Nullable ItemTransform transform,
        @Nullable BackpackRenderer renderer,
        @Nullable LivingEntityDataState entityData,
        @Nullable LevelDataState levelData,
        Identifier baseModel,
        Identifier strapsModel,
        int entityId,
        int tickCount,
        float partialTick,
        Matrix3x2f pose,
        int x0,
        int x1,
        int y0,
        int y1,
        float scale,
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState
{
    public GuiBackpackRenderState(
            @Nullable ItemTransform transform,
            @Nullable BackpackRenderer renderer,
            @Nullable LivingEntityDataState entityData,
            @Nullable LevelDataState levelData,
            Identifier baseModel, Identifier strapsModel,
            int entityId, int tickCount, float tickFraction,
            Matrix3x2f pose, int x0, int x1, int y0, int y1, float scale,
            @Nullable ScreenRectangle scissorArea)
    {
        this(transform, renderer, entityData, levelData, baseModel, strapsModel, entityId, tickCount, tickFraction, pose, x0, x1, y0, y1, scale, scissorArea,
            PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
    }
}