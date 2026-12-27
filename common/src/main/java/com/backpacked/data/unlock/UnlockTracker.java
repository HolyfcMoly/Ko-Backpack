// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.data.unlock;

import io.netty.buffer.ByteBuf;
import com.mojang.serialization.Codec;
import net.minecraft.core.RegistryAccess;
import com.google.common.collect.ImmutableMap;
import com.backpacked.Config;
import com.backpacked.common.backpack.BackpackManager;
import com.backpacked.common.tracker.IProgressTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

public class UnlockTracker
{
    public static final StreamCodec<RegistryFriendlyByteBuf, UnlockTracker> STREAM_CODEC = StreamCodec.of(UnlockTracker::encode, UnlockTracker::decode);
    public static final Codec<UnlockTracker> CODEC = CompoundTag.CODEC.xmap(
        tag -> read(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, tag)),
        UnlockTracker::write
    );

    private static final StreamCodec<ByteBuf, HashSet<Identifier>> UNLOCKED_CODEC = Identifier.STREAM_CODEC.apply(ByteBufCodecs.collection(HashSet::new));

    // Fabric encodes synced data on the network thread, while the server may be changing it
    private final Set<Identifier> unlockedBackpacks = ConcurrentHashMap.newKeySet();
    private final Map<Identifier, IProgressTracker> backpackToProgressTracker;
    private final Map<Class<?>, List<IProgressTracker>> classToIncompleteProgressTrackers;

    public UnlockTracker()
    {
        Map<Identifier, IProgressTracker> backpackMap = new HashMap<>();
        Map<Class<?>, List<IProgressTracker>> classMap = new HashMap<>();
        BackpackManager.instance().getBackpacks().forEach(backpack -> {
            IProgressTracker tracker = backpack.createProgressTracker(backpack.getId());
            if(tracker != null) {
                classMap.computeIfAbsent(tracker.getClass(), c -> new ArrayList<>()).add(tracker);
                backpackMap.put(backpack.getId(), tracker);
            }
        });
        this.backpackToProgressTracker = ImmutableMap.copyOf(backpackMap);
        this.classToIncompleteProgressTrackers = ImmutableMap.copyOf(classMap);
    }

    public Set<Identifier> getUnlockedBackpacks()
    {
        return Collections.unmodifiableSet(this.unlockedBackpacks);
    }

    public Map<Identifier, IProgressTracker> getProgressTrackerMap()
    {
        return this.backpackToProgressTracker;
    }

    public boolean isUnlocked(Identifier id)
    {
        return this.unlockedBackpacks.contains(id);
    }

    public Optional<IProgressTracker> getProgressTracker(Identifier backpackId)
    {
        if(!Config.BACKPACK.cosmetics.unlockAllCosmetics.get() && !this.unlockedBackpacks.contains(backpackId))
        {
            return Optional.ofNullable(this.backpackToProgressTracker.get(backpackId));
        }
        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getIncompleteProgressTrackers(Class<T> trackerClass)
    {
        if(this.classToIncompleteProgressTrackers.containsKey(trackerClass))
        {
            return Collections.unmodifiableList((List<T>) this.classToIncompleteProgressTrackers.get(trackerClass));
        }
        return Collections.emptyList();
    }

    private void removeCompletedProgressTracker(Identifier id)
    {
        IProgressTracker tracker = this.backpackToProgressTracker.get(id);
        if(tracker != null && tracker.isComplete())
        {
            this.classToIncompleteProgressTrackers.get(tracker.getClass()).remove(tracker);
        }
    }

    private void removeCompletedProgressTrackers()
    {
        for(Identifier id : this.unlockedBackpacks)
        {
            this.removeCompletedProgressTracker(id);
        }
    }

    public boolean unlockBackpack(Identifier id)
    {
        if(BackpackManager.instance().getBackpack(id) != null)
        {
            this.removeCompletedProgressTracker(id);
            return this.unlockedBackpacks.add(id);
        }
        return false;
    }

    public static UnlockTracker read(ValueInput input)
    {
        UnlockTracker unlockTracker = new UnlockTracker();
        input.list("UnlockedBackpacks", Identifier.CODEC).ifPresent(ids -> {
            ids.forEach(unlockTracker.unlockedBackpacks::add);
        });
        input.childrenList("ProgressTrackers").ifPresent(trackers -> {
            trackers.forEach(subInput -> {
                subInput.read("Id", Identifier.CODEC).ifPresent(id -> {
                    IProgressTracker progressTracker = unlockTracker.backpackToProgressTracker.get(id);
                    if(progressTracker != null) {
                        progressTracker.read(subInput.childOrEmpty("Data"));
                    }
                });
            });
        });
        unlockTracker.removeCompletedProgressTrackers();
        return unlockTracker;
    }

    private CompoundTag write()
    {
        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        ValueOutput.TypedOutputList<Identifier> ids = output.list("UnlockedBackpacks", Identifier.CODEC);
        this.unlockedBackpacks.forEach(ids::add);
        ValueOutput.ValueOutputList trackers = output.childrenList("ProgressTrackers");
        this.backpackToProgressTracker.forEach((id, progressTracker) -> {
            ValueOutput subOutput = trackers.addChild();
            subOutput.store("Id", Identifier.CODEC, id);
            progressTracker.write(subOutput.child("Data"));
        });
        return output.buildResult();
    }

    private static void encode(RegistryFriendlyByteBuf buf, UnlockTracker tracker)
    {
        UNLOCKED_CODEC.encode(buf, new HashSet<>(tracker.unlockedBackpacks));
        buf.writeVarInt(tracker.backpackToProgressTracker.size());
        tracker.backpackToProgressTracker.forEach((id, progressTracker) -> {
            buf.writeIdentifier(id);
            ProblemReporter.Collector collector = new ProblemReporter.Collector();
            TagValueOutput output = TagValueOutput.createWithContext(collector, buf.registryAccess());
            progressTracker.write(output);
            buf.writeNbt(output.buildResult());
        });
    }

    private static UnlockTracker decode(RegistryFriendlyByteBuf buf)
    {
        UnlockTracker unlockTracker = new UnlockTracker();
        unlockTracker.unlockedBackpacks.addAll(UNLOCKED_CODEC.decode(buf));
        IntStream.range(0, buf.readVarInt()).forEach(value -> {
            Identifier id = buf.readIdentifier();
            CompoundTag tag = buf.readNbt();
            IProgressTracker progressTracker = unlockTracker.backpackToProgressTracker.get(id);
            if(progressTracker != null && tag != null) {
                ProblemReporter.Collector collector = new ProblemReporter.Collector();
                ValueInput input = TagValueInput.create(collector, buf.registryAccess(), tag);
                progressTracker.read(input);
            }
        });
        unlockTracker.removeCompletedProgressTrackers();
        return unlockTracker;
    }
}
