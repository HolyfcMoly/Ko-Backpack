// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.blockentity.state;

import com.backpacked.client.renderer.backpack.BackpackRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

/** Render data for a dock, including the optional backpack and its shelf offset. */
public class BackpackDockRenderState extends BlockEntityRenderState
{
    public boolean hasBackpack;
    public Direction direction;
    public Vector3fc shelfOffset;
    public Identifier baseModel;
    public Identifier strapsModel;
    public @Nullable BackpackRenderer renderer;
    public int itemLight;
    public float partialTick;
    public int tickCount;
}
