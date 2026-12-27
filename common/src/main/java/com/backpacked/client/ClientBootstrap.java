// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client;

import com.backpacked.client.augment.AugmentSettingsFactories;
import com.backpacked.client.augment.menu.*;
import com.backpacked.client.renderer.backpack.DefaultRenderer;
import com.backpacked.client.renderer.backpack.RendererTypes;
import com.backpacked.client.renderer.backpack.advanced.AdvancedRenderer;
import com.backpacked.client.renderer.backpack.advanced.condition.*;
import com.backpacked.client.renderer.backpack.advanced.function.*;
import com.backpacked.client.renderer.backpack.advanced.value.*;
import com.backpacked.common.augment.impl.*;

public class ClientBootstrap
{
    public static void earlyInit()
    {
        RendererTypes.register(DefaultRenderer.TYPE);
        RendererTypes.register(AdvancedRenderer.TYPE);
        FunctionTypes.register(PushMatrixFunction.TYPE);
        FunctionTypes.register(TranslateMatrixFunction.TYPE);
        FunctionTypes.register(RotateMatrixFunction.TYPE);
        FunctionTypes.register(ScaleMatrixFunction.TYPE);
        FunctionTypes.register(DrawModelFunction.TYPE);
        FunctionTypes.register(SpawnParticleFunction.TYPE);
        FunctionTypes.register(ConditionalFunction.TYPE);
        ValueTypes.register(ConstantValue.TYPE);
        ValueTypes.register(TickCountValue.TYPE);
        ValueTypes.register(WaveformValue.TYPE);
        ValueTypes.register(AndValue.TYPE);
        ValueTypes.register(ExpressionValue.TYPE);
        ValueTypes.register(EntityDataValue.TYPE);
        ValueTypes.register(LevelDataValue.TYPE);
        ConditionTypes.register(AndCondition.TYPE);
        ConditionTypes.register(ManyCondition.TYPE);
        ConditionTypes.register(InvertedCondition.TYPE);
        ConditionTypes.register(TestValueCondition.TYPE);
    }

    public static void init()
    {
        ClientEvents.init();
        AugmentSettingsFactories.registerFactory(FunnellingAugment.TYPE, FunnellingMenu::new);
        AugmentSettingsFactories.registerFactory(QuiverlinkAugment.TYPE, QuiverlinkMenu::new);
        AugmentSettingsFactories.registerFactory(LootboundAugment.TYPE, LootboundMenu::new);
        AugmentSettingsFactories.registerFactory(LightweaverAugment.TYPE, LightweaverMenu::new);
        AugmentSettingsFactories.registerFactory(SeedflowAugment.TYPE, SeedflowMenu::new);
        AugmentSettingsFactories.registerFactory(HopperBridgeAugment.TYPE, HopperBridgeMenu::new);
        AugmentSettingsFactories.registerFactory(RecallAugment.TYPE, RecallMenu::new);
        AugmentSettingsFactories.registerFactory(ImmortalAugment.TYPE, ImmortalMenu::new);
    }
}
