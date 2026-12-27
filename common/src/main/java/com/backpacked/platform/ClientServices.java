// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.platform;

import com.backpacked.platform.services.IClientHelper;

public class ClientServices
{
    public static final IClientHelper CLIENT = Services.load(IClientHelper.class);
}
