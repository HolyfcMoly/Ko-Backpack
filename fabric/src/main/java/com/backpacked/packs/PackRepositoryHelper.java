// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.packs;

import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;

public interface PackRepositoryHelper
{
    void ko_backpacked$AddSource(RepositorySource source);

    static void addSource(PackRepository repository, RepositorySource source)
    {
        ((PackRepositoryHelper) repository).ko_backpacked$AddSource(source);
    }
}
