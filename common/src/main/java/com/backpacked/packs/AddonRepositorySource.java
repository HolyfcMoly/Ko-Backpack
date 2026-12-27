// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.packs;

import com.backpacked.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.util.FileUtil;
import net.minecraft.world.level.validation.DirectoryValidator;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;

public record AddonRepositorySource(Path path, PackType type, PackSource source, DirectoryValidator validator) implements RepositorySource
{
    @Override
    public void loadPacks(Consumer<Pack> consumer)
    {
        try
        {
            Constants.LOG.info("Looking for Ko-Backpacked addons in '{}'", this.path.getFileName().toString());
            int[] addonCount = {0};
            FileUtil.createDirectoriesSafe(this.path);
            FolderRepositorySource.discoverPacks(this.path, this.validator, (packPath, resourcesSupplier) -> {
                String name = packPath.getFileName().toString();
                PackLocationInfo info = new PackLocationInfo("file/" + name, Component.literal(name), this.source, Optional.empty());
                Optional<AddonPack> result = AddonPack.tryAndReadAddonPack(info, resourcesSupplier, this.type);
                result.ifPresent(pack -> {
                    consumer.accept(pack);
                    addonCount[0] = addonCount[0] + 1;
                });
            });
            Constants.LOG.info("Found {} Ko-Backpacked addons", addonCount[0]);
        }
        catch(IOException e)
        {
            Constants.LOG.warn("Failed to list Ko-Backpacked addons in {}", this.path, e);
        }
    }
}
