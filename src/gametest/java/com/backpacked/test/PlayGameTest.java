package com.backpacked.test;

import com.backpacked.common.backpack.Backpack;
import com.backpacked.common.backpack.BackpackManager;
import com.backpacked.core.ModItems;
import com.backpacked.data.unlock.UnlockManager;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Completes every challenge like a player: with the keys, the menus and the real rules of the game.
 * Only with gradlew runClientGameTest -Pplay, which lowers the goals to 2 pieces and 10 blocks.
 */
public final class PlayGameTest implements FabricClientGameTest
{
    static final boolean ENABLED = Boolean.getBoolean("ko_backpacked.test.play");
    private static final Logger LOG = LoggerFactory.getLogger("Backpacked Play Tests");
    private static final BlockPos FRONT = new BlockPos(0, -59, 2);

    private final Set<String> done = new HashSet<>();
    private ClientGameTestContext context;
    private TestSingleplayerContext world;

    @Override
    public void runTest(ClientGameTestContext context)
    {
        if(!ENABLED)
            return;

        this.context = context;
        try(TestSingleplayerContext world = context.worldBuilder().create())
        {
            this.world = world;
            try
            {
                this.play();
                Set<String> missing = world.getServer().computeOnServer(server -> {
                    Set<String> ids = new TreeSet<>();
                    BackpackManager.instance().getBackpacks().stream().filter(backpack -> backpack.getUnlockChallenge().isPresent()).map(Backpack::getId).forEach(id -> ids.add(id.getPath()));
                    return ids;
                });
                missing.removeAll(this.done);
                if(!missing.isEmpty())
                    throw new AssertionError("Not completed by playing: " + missing);
                LOG.info("PASS: {} challenges completed by playing", this.done.size());
            }
            catch(Throwable e)
            {
                LOG.error("Failed", e);
                context.takeScreenshot("play_failed");
                Runtime.getRuntime().halt(1);
            }
        }
    }

    private void play()
    {
        for(String rule : List.of("spawn_mobs", "fall_damage", "mob_griefing", "advance_time"))
            this.world.getServer().runCommand("gamerule minecraft:" + rule + " false");
        this.world.getServer().runCommand("time set noon");

        // Crafting
        this.step("frame_halloween", () -> this.craft(2, null, Items.CARVED_PUMPKIN, null, null, Items.TORCH));
        this.step("cogwheel", () -> this.craft(2, null, Items.GOLD_INGOT, null, Items.GOLD_INGOT, Items.REDSTONE, Items.GOLD_INGOT, null, Items.GOLD_INGOT));
        this.step("frame_chinese_new_year", () -> this.craft(1, Items.PAPER, Items.GUNPOWDER));
        this.craft(1, Items.LEATHER, Items.LEATHER, Items.LEATHER, Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT, Items.WOOL.red(), Items.WOOL.white(), Items.WOOL.blue());
        this.world.getServer().runOnServer(server -> check(player(server).getInventory().countItem(ModItems.BACKPACK) == 1, "crafting the backpack"));
        LOG.info("The backpack was crafted from leather, iron and three colours of wool");

        // Mining
        this.step("cardboard_box", () -> this.mine("birch_log", Items.DIAMOND_AXE));
        this.step("frame_new_year", () -> this.mine("snow_block", Items.DIAMOND_SHOVEL));
        this.step("frame_copper", () -> this.mine("copper_ore", Items.DIAMOND_PICKAXE));
        this.step("sculk_heart", () -> this.mine("sculk", Items.DIAMOND_HOE));

        // Fighting
        this.step("nether_forge", () -> this.kill(EntityTypes.BLAZE));
        this.step("frame_nether", () -> this.kill(EntityTypes.WITHER_SKELETON));
        this.step("end_crystal", () -> {
            this.reset(Items.NETHERITE_SWORD);
            EnderDragon dragon = this.world.getServer().computeOnServer(server -> {
                EnderDragon entity = EntityTypes.ENDER_DRAGON.create(player(server).level(), EntitySpawnReason.COMMAND);
                entity.snapTo(0.5, -58, 4, 0, 0);
                entity.setHealth(1);
                player(server).level().addFreshEntity(entity);
                return entity;
            });
            this.context.waitTicks(3);
            this.context.runOnClient(client -> client.gameMode.attack(client.player, ((EnderDragon) client.level.getEntity(dragon.getId())).getSubEntities()[2]));
            this.context.waitTicks(3);
            this.world.getServer().runOnServer(server -> dragon.discard());
        });

        // Blocks
        this.step("honey_jar", () -> this.use("beehive[honey_level=5]", Items.GLASS_BOTTLE, null));
        this.step("mini_chest", () -> this.use("chest{LootTable:\"minecraft:chests/buried_treasure\"}", null, ContainerScreen.class));
        this.step("trash_can", () -> {
            this.use("composter[level=8]", null, null);
            this.context.waitTicks(4);
            this.use("composter[level=8]", null, null);
        });

        // Animals, piglins and the trader
        this.step("sheep_plush", () -> {
            this.useOn(EntityTypes.SHEEP, Items.SHEARS, 30);
            this.useOn(EntityTypes.SHEEP, Items.SHEARS, 30);
        });
        this.step("piglin_pack", () -> {
            this.useOn(EntityTypes.PIGLIN, Items.GOLD_INGOT, 20);
            this.useOn(EntityTypes.PIGLIN, Items.GOLD_INGOT, 20);
        });
        this.useOn(EntityTypes.PANDA, Items.BAMBOO, 30);
        this.context.waitTicks(5);
        this.world.getServer().runOnServer(server -> check(!unlocked(server, "bamboo_basket"), "a panda outside of the bamboo jungle"));
        this.step("bamboo_basket", () -> {
            this.biome("bamboo_jungle");
            this.useOn(EntityTypes.PANDA, Items.BAMBOO, 30);
        });
        this.step("turtle_shell", () -> this.breed(EntityTypes.TURTLE, Items.SEAGRASS, false));
        this.step("aquarium", () -> this.breed(EntityTypes.AXOLOTL, Items.TROPICAL_FISH_BUCKET, true));
        this.step("wandering_bag", this::trade);

        // Biomes
        this.step("mushroom_house", () -> this.biome("mushroom_fields"));
        this.step("frame_deep_dark", () -> this.biome("deep_dark"));
        this.step("frame_end", () -> this.biome("end_highlands"));
        this.step("frame_sakura", () -> this.biome("cherry_grove"));
        this.context.waitTicks(15);
        this.context.takeScreenshot("toast_frame");

        // Travelling 10 blocks
        this.travel("verity", 0, () -> this.context.getInput().holdKey(options -> options.keyUp));
        this.context.waitTicks(15);
        this.context.takeScreenshot("toast_backpack");
        this.world.getServer().runCommand("fill -2 -60 -2 2 -57 30 minecraft:water");
        this.travel("frame_ocean", 0, () -> {
            this.context.getInput().lookAt(0F, 0F);
            this.context.getInput().holdKey(options -> options.keyUp);
            this.context.getInput().holdKey(options -> options.keySprint);
        });
        this.world.getServer().runCommand("fill -2 -60 -2 2 -57 30 minecraft:air");
        this.world.getServer().runOnServer(server -> player(server).setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA)));
        this.travel("rocket", 40, () -> {
            this.context.waitTicks(6);
            this.context.getInput().holdKeyFor(options -> options.keyJump, 3);
        });
    }

    /** The challenge must be open before the action and completed after it */
    private void step(String id, Runnable action)
    {
        this.world.getServer().runOnServer(server -> check(!unlocked(server, id), id + " was completed too early"));
        action.run();
        for(int i = 0; i < 200; i++)
        {
            if(this.world.getServer().computeOnServer(server -> unlocked(server, id)))
            {
                LOG.info("Completed {} after {} ticks", id, i);
                this.done.add(id);
                return;
            }
            this.context.waitTick();
        }
        LOG.error("{} was not completed", id);
        this.context.takeScreenshot("play_" + id);
    }

    /** Stands in front of an empty place with one item in the hand */
    private void reset(Item item)
    {
        this.context.setScreen(() -> null);
        this.world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);
            player.level().getEntities(player, player.getBoundingBox().inflate(40)).stream().filter(entity -> !(entity instanceof ServerPlayer)).forEach(Entity::discard);
            player.getInventory().clearContent();
            player.setHealth(20);
            if(item != null)
                player.getInventory().setItem(player.getInventory().getSelectedSlot(), new ItemStack(item, Math.min(16, item.getDefaultMaxStackSize())));
        });
        this.world.getServer().runCommand("fill -3 -60 -3 3 -55 6 minecraft:air");
        this.world.getServer().runCommand("tp @p 0.5 -60 0.5 0 0");
        this.context.waitTicks(4);
    }

    private void pressUse()
    {
        this.context.waitTicks(2);
        this.context.getInput().pressKey(options -> options.keyUse);
        this.context.waitTicks(3);
    }

    private void mine(String block, Item tool)
    {
        this.reset(tool);
        for(int i = 0; i < 2; i++)
        {
            this.setBlock(block);
            this.context.getInput().lookAt(FRONT);
            this.context.waitTicks(6);
            this.context.getInput().holdKey(options -> options.keyAttack);
            this.context.waitFor(client -> client.level.getBlockState(FRONT).isAir());
            this.context.getInput().releaseKey(options -> options.keyAttack);
            this.context.waitTicks(4);
        }
    }

    private void setBlock(String block)
    {
        this.world.getServer().runCommand("setblock %d %d %d %s".formatted(FRONT.getX(), FRONT.getY(), FRONT.getZ(), block));
        this.context.waitTicks(3);
    }

    private void use(String block, Item item, Class<? extends Screen> screen)
    {
        this.reset(item);
        this.setBlock(block);
        this.context.getInput().lookAt(FRONT);
        this.pressUse();
        if(screen != null)
            this.context.waitForScreen(screen);
    }

    private LivingEntity spawn(EntityType<? extends Mob> type, double x, double z, boolean ai)
    {
        return this.world.getServer().computeOnServer(server -> {
            Mob mob = type.create(player(server).level(), EntitySpawnReason.COMMAND);
            mob.setNoAi(!ai);
            mob.snapTo(x, -60, z, 180, 0);
            mob.setYHeadRot(180); // Seen from behind, a trader opens the backpack instead of the trades
            mob.setYBodyRot(180);
            player(server).level().addFreshEntity(mob);
            return mob;
        });
    }

    private void useOn(EntityType<? extends Mob> type, Item item, float pitch)
    {
        this.reset(item);
        this.spawn(type, 0.5, 2.5, false);
        this.context.getInput().lookAt(0F, pitch);
        this.context.waitTicks(3);
        this.pressUse();
    }

    private void kill(EntityType<? extends Mob> type)
    {
        for(int i = 0; i < 2; i++)
        {
            this.reset(Items.NETHERITE_SWORD);
            LivingEntity mob = this.spawn(type, 0.5, 2.5, false);
            this.world.getServer().runOnServer(server -> mob.setHealth(5));
            this.context.getInput().lookAt(0F, 15F);
            this.context.waitTicks(15);
            this.context.getInput().pressKey(options -> options.keyAttack);
            this.context.waitTicks(3);
            this.world.getServer().runOnServer(server -> check(mob.isDeadOrDying(), "killing " + type));
        }
    }

    private void breed(EntityType<? extends Mob> type, Item food, boolean water)
    {
        this.reset(food);
        this.world.getServer().runCommand("fill -1 -60 1 2 -59 4 minecraft:glass");
        this.world.getServer().runCommand("fill 0 -60 2 1 -59 3 minecraft:" + (water ? "water" : "air"));
        List<LivingEntity> pair = List.of(this.spawn(type, 0.5, 2.5, true), this.spawn(type, 1.5, 3.5, true));
        this.context.waitTicks(5);
        for(LivingEntity animal : pair)
        {
            // Buckets do not stack
            this.world.getServer().runOnServer(server -> player(server).setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(food)));
            this.context.waitTicks(3);
            this.context.runOnClient(client -> {
                Entity entity = client.level.getEntity(animal.getId());
                client.gameMode.interact(client.player, entity, new net.minecraft.world.phys.EntityHitResult(entity), net.minecraft.world.InteractionHand.MAIN_HAND);
            });
            this.context.waitTicks(3);
        }
    }

    private void trade()
    {
        this.reset(null);
        WanderingTrader trader = (WanderingTrader) this.spawn(EntityTypes.WANDERING_TRADER, 0.5, 2.5, false);
        List<ItemStack> cost = this.world.getServer().computeOnServer(server -> {
            var offer = trader.getOffers().getFirst();
            player(server).getInventory().setItem(9, offer.getCostA().copy());
            player(server).getInventory().setItem(10, offer.getCostB().copy());
            return List.of(offer.getCostA().copy(), offer.getCostB().copy());
        });
        this.context.getInput().lookAt(0F, 10F);
        this.pressUse();
        this.context.waitForScreen(MerchantScreen.class);
        this.context.waitTicks(3);
        this.put(cost.get(0).getItem(), 0, cost.get(0).getCount());
        if(!cost.get(1).isEmpty())
            this.put(cost.get(1).getItem(), 1, cost.get(1).getCount());
        this.context.waitTicks(3);
        this.click(2, 0, ContainerInput.QUICK_MOVE);
    }

    /** Puts pieces of an item from the inventory into a slot of the opened menu */
    private void put(Item item, int slot, int count)
    {
        int from = this.context.computeOnClient(client -> client.player.containerMenu.slots.stream()
                .filter(candidate -> candidate.container == client.player.getInventory() && candidate.getItem().is(item)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing " + item)).index);
        this.click(from, 0, ContainerInput.PICKUP);
        for(int i = 0; i < count; i++)
            this.click(slot, 1, ContainerInput.PICKUP);
        this.click(from, 0, ContainerInput.PICKUP);
    }

    private void click(int slot, int button, ContainerInput input)
    {
        this.context.runOnClient(client -> client.gameMode.handleContainerInput(client.player.containerMenu.containerId, slot, button, input, client.player));
    }

    private void craft(int count, Item... grid)
    {
        this.use("crafting_table", null, CraftingScreen.class);
        this.world.getServer().runOnServer(server -> {
            for(int i = 0; i < grid.length; i++)
                if(grid[i] != null)
                    player(server).getInventory().setItem(9 + i, new ItemStack(grid[i], count));
        });
        this.context.waitTicks(4);
        for(int i = 0; i < grid.length; i++)
            if(grid[i] != null)
                this.put(grid[i], i + 1, count);
        this.context.waitTicks(3);
        if(grid.length == 9)
            this.context.takeScreenshot("recipe");
        this.click(0, 0, ContainerInput.QUICK_MOVE);
        this.context.waitTicks(3);
    }

    private void biome(String biome)
    {
        this.reset(null);
        this.world.getServer().runCommand("fillbiome -12 -64 -12 12 -48 12 minecraft:" + biome);
        this.context.waitTicks(3);
        this.context.getInput().holdKeyFor(options -> options.keyUp, 10);
    }

    private void travel(String id, int height, Runnable start)
    {
        boolean[] finished = new boolean[1];
        this.world.getServer().runCommand("tp @p 0.5 %d 0.5 0 0".formatted(-60 + height));
        this.context.waitTicks(3);
        double[] distance = new double[1];
        Vec3[] last = {this.context.computeOnClient(client -> client.player.position())};
        this.world.getServer().runOnServer(server -> check(!unlocked(server, id), id + " was completed too early"));
        start.run();
        for(int i = 0; i < 400 && !finished[0]; i++)
        {
            this.context.waitTick();
            Vec3 now = this.context.computeOnClient(client -> client.player.position());
            distance[0] += now.distanceTo(last[0]);
            last[0] = now;
            finished[0] = this.world.getServer().computeOnServer(server -> unlocked(server, id));
        }
        this.context.getInput().releaseKey(options -> options.keyUp);
        this.context.getInput().releaseKey(options -> options.keySprint);
        LOG.info("{}: {} after {} blocks", id, finished[0] ? "Completed" : "not completed", String.format("%.1f", distance[0]));
        if(finished[0])
            this.done.add(id);
        else
            this.context.takeScreenshot("play_" + id);
    }

    private static boolean unlocked(MinecraftServer server, String id)
    {
        return UnlockManager.getTracker(player(server)).orElseThrow().isUnlocked(Utils.id(id));
    }

    private static ServerPlayer player(MinecraftServer server)
    {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static void check(boolean condition, String subject)
    {
        if(!condition)
            throw new AssertionError("Failed: " + subject);
    }
}
