// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.entity.state;

import com.backpacked.client.renderer.backpack.BackpackRenderer;
import com.backpacked.client.renderer.backpack.LevelDataState;
import com.backpacked.client.renderer.backpack.LivingEntityDataState;
import com.backpacked.common.backpack.CosmeticProperties;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/** Backpack models, movement and level context for the current entity render. */
public class BackpackRenderState
{
    public CosmeticProperties cosmeticProperties;
    public @Nullable BackpackRenderer renderer;
    public boolean bobbing;
    public boolean visible;
    public Identifier baseModel;
    public Identifier strapsModel;
    public double horizontalDelta;
    public @Nullable LivingEntityDataState entityData;
    public @Nullable LevelDataState levelData;
    public int backpackScale;
    public @Nullable ItemTransforms transforms;
}
