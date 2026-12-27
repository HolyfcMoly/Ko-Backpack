// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.AugmentType;
import com.backpacked.common.augment.impl.*;
import com.backpacked.util.Utils;
import net.minecraft.core.Registry;

public class ModAugmentTypes
{
    public static final AugmentType<EmptyAugment> EMPTY = register("empty", EmptyAugment.TYPE);
    public static final AugmentType<FunnellingAugment> FUNNELLING = register("funnelling", FunnellingAugment.TYPE);
    public static final AugmentType<QuiverlinkAugment> QUIVERLINK = register("quiverlink", QuiverlinkAugment.TYPE);
    public static final AugmentType<ImbuedHideAugment> IMBUED_HIDE = register("imbued_hide", ImbuedHideAugment.TYPE);
    public static final AugmentType<LootboundAugment> LOOTBOUND = register("lootbound", LootboundAugment.TYPE);
    public static final AugmentType<ReforgeAugment> REFORGE = register("reforge", ReforgeAugment.TYPE);
    public static final AugmentType<ImmortalAugment> IMMORTAL = register("immortal", ImmortalAugment.TYPE);
    public static final AugmentType<LightweaverAugment> LIGHTWEAVER = register("lightweaver", LightweaverAugment.TYPE);
    public static final AugmentType<FarmhandAugment> FARMHAND = register("farmhand", FarmhandAugment.TYPE);
    public static final AugmentType<SeedflowAugment> SEEDFLOW = register("seedflow", SeedflowAugment.TYPE);
    public static final AugmentType<HopperBridgeAugment> HOPPER_BRIDGE = register("hopper_bridge", HopperBridgeAugment.TYPE);
    public static final AugmentType<RecallAugment> RECALL = register("recall", RecallAugment.TYPE);
    public static final AugmentType<GiantAugment> GIANT = register("giant", GiantAugment.TYPE);

    public static void init() {}

    private static <T extends Augment<T>> AugmentType<T> register(String name, AugmentType<T> type)
    {
        return Registry.register(ModRegistries.AUGMENT_TYPES, Utils.id(name), type);
    }
}
