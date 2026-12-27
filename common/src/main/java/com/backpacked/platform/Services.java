// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.platform;

import com.backpacked.Constants;
import com.backpacked.platform.services.IBackpackHelper;
import com.backpacked.platform.services.IEntityHelper;
import com.backpacked.platform.services.IPlatformHelper;

import java.util.ServiceLoader;

public class Services
{
    public static final IBackpackHelper BACKPACK = load(IBackpackHelper.class);
    public static final IEntityHelper ENTITY = load(IEntityHelper.class);
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static <T> T load(Class<T> serviceClass)
    {
        final T loadedService = ServiceLoader.load(serviceClass).findFirst().orElseThrow(() -> new NullPointerException("Failed to load service for " + serviceClass.getName()));
        Constants.LOG.debug("Loaded {} for service {}", loadedService, serviceClass);
        return loadedService;
    }
}