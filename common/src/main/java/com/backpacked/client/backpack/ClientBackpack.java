// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.backpack;

import com.backpacked.client.ClientRegistry;
import com.backpacked.common.backpack.Backpack;
import net.minecraft.resources.Identifier;

public final class ClientBackpack extends Backpack
{
    private final Identifier baseModel;
    private final Identifier strapsModel;

    public ClientBackpack(Backpack backpack)
    {
        super(backpack.getUnlockChallenge());
        this.setup(backpack.getId());
        if(backpack.isErrored())
            this.markErrored();
        Identifier id = backpack.getId();
        String name = "ko_backpacked/" + id.getPath();
        this.baseModel = Identifier.fromNamespaceAndPath(id.getNamespace(), name);
        this.strapsModel = Identifier.fromNamespaceAndPath(id.getNamespace(), name + "_straps");
    }

    public Identifier getBaseModel()
    {
        this.checkSetup();
        return this.baseModel;
    }

    public Identifier getStrapsModel()
    {
        this.checkSetup();
        return this.strapsModel;
    }

    public ModelMeta getModelMeta()
    {
        return ClientRegistry.instance().getModelMeta(this);
    }
}
