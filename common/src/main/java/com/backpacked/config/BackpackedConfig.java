package com.backpacked.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.backpacked.Config;
import com.backpacked.Constants;
import com.backpacked.common.backpack.BackpackManager;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;
import java.util.Map;

public final class BackpackedConfig
{
    private static final ConfigFile CLIENT = new ConfigFile("client", Config.CLIENT, () -> {});
    private static final ConfigFile BACKPACK = new ConfigFile("backpack", Config.BACKPACK, () -> {
        Config.onBackpackConfigChanged();
        BackpackManager.updateDefaultCosmetic();
    });
    private static final ConfigFile PICKPOCKETING = new ConfigFile("pickpocketing", Config.PICKPOCKETING, () -> {});
    private static final ConfigFile WANDERING_TRADER = new ConfigFile("wandering_trader", Config.WANDERING_TRADER, () -> {});
    private static final ConfigFile AUGMENTS = new ConfigFile("augments", Config.AUGMENTS, Config::onAugmentsConfigChanged);
    /** In the order of the settings screen */
    public static final List<ConfigFile> FILES = List.of(BACKPACK, AUGMENTS, WANDERING_TRADER, PICKPOCKETING, CLIENT);
    private static final int RELOAD_INTERVAL_TICKS = 20;

    private static volatile ServerSettings serverSettings;

    private BackpackedConfig() {}

    public static void init()
    {
        PayloadTypeRegistry.clientboundConfiguration().register(ServerSettings.TYPE, ServerSettings.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerSettings.TYPE, ServerSettings.CODEC);

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            BACKPACK.loadIfChanged(true);
            PICKPOCKETING.loadIfChanged(true);
            WANDERING_TRADER.loadIfChanged(true);
            AUGMENTS.loadIfChanged(true);
            updateServerSettings();
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            resetSyncedSettings();
            WANDERING_TRADER.reset();
            serverSettings = null;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if(server.getTickCount() % RELOAD_INTERVAL_TICKS != 0)
                return;

            boolean changed = BACKPACK.loadIfChanged(false) | PICKPOCKETING.loadIfChanged(false) | AUGMENTS.loadIfChanged(false);
            WANDERING_TRADER.loadIfChanged(false);
            if(changed)
            {
                updateServerSettings();
                for(var player : server.getPlayerList().getPlayers())
                {
                    if(ServerPlayNetworking.canSend(player, ServerSettings.TYPE))
                        ServerPlayNetworking.send(player, serverSettings);
                }
            }
        });
        ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
            ServerSettings loaded = serverSettings;
            if(loaded != null && ServerConfigurationNetworking.canSend(handler, ServerSettings.TYPE))
                ServerConfigurationNetworking.send(handler, loaded);
        });
    }

    public static void loadClient(boolean initial)
    {
        CLIENT.loadIfChanged(initial);
    }

    public static <T> void saveClientSetting(ConfigValue<T> setting, T value)
    {
        ConfigFile.Entry entry = CLIENT.entries().stream().filter(candidate -> candidate.value() == setting).findFirst().orElseThrow();
        save(CLIENT, Map.of(entry, value));
    }

    public static boolean isClientFile(ConfigFile file)
    {
        return file == CLIENT;
    }

    /** The other files are loaded and sent to the players by the running server */
    public static boolean save(ConfigFile file, Map<ConfigFile.Entry, Object> changes)
    {
        if(!file.save(changes))
            return false;
        if(file == CLIENT)
            CLIENT.loadIfChanged(true);
        return true;
    }

    public static boolean applyServerSettings(ServerSettings settings)
    {
        try
        {
            CommentedConfig backpack = BACKPACK.decode(settings.backpack());
            CommentedConfig pickpocketing = PICKPOCKETING.decode(settings.pickpocketing());
            CommentedConfig augments = AUGMENTS.decode(settings.augments());
            BACKPACK.apply(backpack);
            PICKPOCKETING.apply(pickpocketing);
            AUGMENTS.apply(augments);
            return true;
        }
        catch(RuntimeException e)
        {
            Constants.LOG.warn("Server sent invalid Ko-Backpacked settings", e);
            return false;
        }
    }

    public static void resetSyncedSettings()
    {
        BACKPACK.reset();
        PICKPOCKETING.reset();
        AUGMENTS.reset();
    }

    private static void updateServerSettings()
    {
        serverSettings = new ServerSettings(BACKPACK.encode(), PICKPOCKETING.encode(), AUGMENTS.encode());
    }

    public record ServerSettings(String backpack, String pickpocketing, String augments) implements CustomPacketPayload
    {
        public static final Type<ServerSettings> TYPE = new Type<>(Utils.id("server_settings"));
        private static final int MAX_TOML_LENGTH = 65_536;
        public static final StreamCodec<io.netty.buffer.ByteBuf, ServerSettings> CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_TOML_LENGTH), ServerSettings::backpack,
                ByteBufCodecs.stringUtf8(MAX_TOML_LENGTH), ServerSettings::pickpocketing,
                ByteBufCodecs.stringUtf8(MAX_TOML_LENGTH), ServerSettings::augments,
                ServerSettings::new
        );

        @Override
        public Type<ServerSettings> type()
        {
            return TYPE;
        }
    }
}
