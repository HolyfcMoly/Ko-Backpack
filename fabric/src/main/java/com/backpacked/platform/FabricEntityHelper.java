// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.platform;

import com.backpacked.platform.services.IEntityHelper;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;

public class FabricEntityHelper implements IEntityHelper
{
    @Override
    public GoalSelector getGoalSelector(Mob mob)
    {
        return mob.goalSelector;
    }
}
