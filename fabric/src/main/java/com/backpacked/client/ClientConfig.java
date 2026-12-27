package com.backpacked.client;

import com.backpacked.config.BackpackedConfig;
import com.backpacked.config.BackpackedConfig.ServerSettings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

final class ClientConfig
{
    private static int ticks;
    private static boolean remoteSettings;

    private ClientConfig() {}

    static void init()
    {
        BackpackedConfig.loadClient(true);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(++ticks == 20)
            {
                ticks = 0;
                BackpackedConfig.loadClient(false);
            }
        });
        ClientConfigurationNetworking.registerGlobalReceiver(ServerSettings.TYPE, (settings, context) ->
                apply(context.client(), settings, context.responseSender()::disconnect));
        ClientPlayNetworking.registerGlobalReceiver(ServerSettings.TYPE, (settings, context) ->
                apply(context.client(), settings, context.responseSender()::disconnect));
        ClientConfigurationConnectionEvents.DISCONNECT.register((handler, client) -> clear());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
    }

    private static void apply(Minecraft client, ServerSettings settings, java.util.function.Consumer<Component> disconnect)
    {
        if(client.getSingleplayerServer() != null)
            return;

        if(BackpackedConfig.applyServerSettings(settings))
            remoteSettings = true;
        else
            disconnect.accept(Component.translatable("ko_backpacked.disconnect.invalid_settings"));
    }

    private static void clear()
    {
        if(remoteSettings)
        {
            remoteSettings = false;
            BackpackedConfig.resetSyncedSettings();
        }
    }
}
