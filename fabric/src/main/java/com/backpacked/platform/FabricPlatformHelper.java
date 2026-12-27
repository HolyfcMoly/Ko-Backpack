// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.platform;

import com.backpacked.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.fabricmc.fabric.impl.resource.pack.BuiltinModPackSource;
import net.fabricmc.fabric.impl.resource.pack.ModResourcePackCreator;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class FabricPlatformHelper implements IPlatformHelper
{
    @Override
    @SuppressWarnings("UnstableApiUsage")
    public boolean isBuiltinOrModResourcePack(PackLocationInfo info)
    {
        if(info.source() == PackSource.BUILT_IN) return true;
        if(info.id().equals("fabric")) return true;
        if(info.source() == ModResourcePackCreator.RESOURCE_PACK_SOURCE) return true;
        if(info.source() instanceof BuiltinModPackSource) return true;
        if(info.knownPackInfo().stream().anyMatch(pack -> pack.namespace().equals("minecraft"))) return true;
        return false;
    }

    @Override
    public Predicate<ItemStack> getValidProjectiles(ItemStack weapon)
    {
        if(weapon.getItem() instanceof ProjectileWeaponItem item)
        {
            return item.getAllSupportedProjectiles();
        }
        return stack -> false;
    }

    @Override
    public boolean isRepairable(ItemStack stack)
    {
        return true;
    }

    @Override
    public void generateCreativeTabOutput(CreativeModeTab.DisplayItemsGenerator generator, CreativeModeTab.ItemDisplayParameters parameters, Consumer<ItemStack> consumer)
    {
        generator.accept(parameters, (stack, visibility) -> consumer.accept(stack));
    }

    @Override
    public TagKey<Item> getLeatherItemTag()
    {
        return ConventionalItemTags.LEATHERS;
    }

    @Override
    public TagKey<Item> getIronIngotItemTag()
    {
        return ConventionalItemTags.IRON_INGOTS;
    }

    @Override
    public TagKey<Item> getWoodenRodsTag()
    {
        return ConventionalItemTags.WOODEN_RODS;
    }

    @Override
    public TagKey<Item> getCopperIngotItemTag()
    {
        return ConventionalItemTags.COPPER_INGOTS;
    }
}
