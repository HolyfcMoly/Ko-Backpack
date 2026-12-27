// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.integrations.jei;

import com.backpacked.client.gui.screen.inventory.BackpackManagementScreen;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.Rect2i;

import java.util.Collections;
import java.util.List;

public class BackpackManagementScreenHandler implements IGuiContainerHandler<BackpackManagementScreen>
{
    @Override
    public List<Rect2i> getGuiExtraAreas(BackpackManagementScreen screen)
    {
        ScreenRectangle backButtonBounds = screen.getBackButtonArea();
        if(backButtonBounds != null)
        {
            return List.of(new Rect2i(backButtonBounds.left(), backButtonBounds.top(), backButtonBounds.width(), backButtonBounds.height()));
        }
        return Collections.emptyList();
    }
}
