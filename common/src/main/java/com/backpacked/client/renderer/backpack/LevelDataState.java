// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack;

import net.minecraft.world.level.Level;

public record LevelDataState(double timeOfDay, double gameTime, double rainLevels, double thunderLevels, double seaLevel, double maxLightLevel)
{
    public static LevelDataState create(Level level, float tickFraction)
    {
        double timeOfDay = level.getOverworldClockTime();
        double gameTime = level.getLevelData().getGameTime();
        double rainLevels = level.getRainLevel(tickFraction);
        double thunderLevels = level.getThunderLevel(tickFraction);
        double seaLevel = level.getSeaLevel();
        double maxLightLevel = 15;
        return new LevelDataState(timeOfDay, gameTime, rainLevels, thunderLevels, seaLevel, maxLightLevel);
    }
}
