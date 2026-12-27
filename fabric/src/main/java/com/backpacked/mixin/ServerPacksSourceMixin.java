// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin;

import com.backpacked.packs.AddonRepositorySource;
import com.backpacked.packs.PackRepositoryHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.level.validation.DirectoryValidator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;

@Mixin(ServerPacksSource.class)
public class ServerPacksSourceMixin
{
    @Inject(method = "createPackRepository(Ljava/nio/file/Path;Lnet/minecraft/world/level/validation/DirectoryValidator;)Lnet/minecraft/server/packs/repository/PackRepository;", at = @At(value = "RETURN"))
    private static void ko_backpacked$injectBackpackedAddonSource(Path path, DirectoryValidator directoryValidator, CallbackInfoReturnable<PackRepository> cir)
    {
        if(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
        {
            Path gameDir = FabricLoader.getInstance().getGameDir();
            Path addonDir = gameDir.resolve("resourcepacks");
            PackRepositoryHelper.addSource(cir.getReturnValue(), new AddonRepositorySource(addonDir, PackType.SERVER_DATA, PackSource.FEATURE, directoryValidator));
        }
    }
}
