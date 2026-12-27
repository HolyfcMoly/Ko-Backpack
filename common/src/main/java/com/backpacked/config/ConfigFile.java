package com.backpacked.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import com.backpacked.Constants;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A settings file, which can also be edited by {@link com.backpacked.client.gui.screen.BackpackedConfigScreen} */
public final class ConfigFile
{
    private static final long MAX_FILE_SIZE = 1024 * 1024;

    private final String name;
    private final Path path;
    private final List<Entry> entries = new ArrayList<>();
    private final Runnable onChange;
    private FileStamp lastSeen;

    ConfigFile(String name, Object settings, Runnable onChange)
    {
        this.name = name;
        this.path = FabricLoader.getInstance().getConfigDir().resolve("ko_backpacked." + name + ".toml");
        this.onChange = onChange;
        this.findEntries(settings, "");
    }

    boolean loadIfChanged(boolean initial)
    {
        try
        {
            if(initial && Files.notExists(this.path))
                this.write(this.snapshot(true));

            BasicFileAttributes attributes = Files.readAttributes(this.path, BasicFileAttributes.class);
            FileStamp stamp = new FileStamp(attributes.lastModifiedTime(), attributes.size());
            if(!initial && stamp.equals(this.lastSeen))
                return false;

            this.lastSeen = stamp;
            this.apply(this.read());
            return true;
        }
        catch(IOException | RuntimeException e)
        {
            if(initial || !(e instanceof java.nio.file.NoSuchFileException))
                Constants.LOG.warn("Could not load {}; keeping the current settings", this.path.getFileName(), e);
            return false;
        }
    }

    void reset()
    {
        this.lastSeen = null;
        this.apply(CommentedConfig.inMemory());
    }

    String encode()
    {
        return new TomlWriter().writeToString(this.snapshot(false));
    }

    CommentedConfig decode(String toml)
    {
        return new TomlParser().parse(toml);
    }

    void apply(com.electronwill.nightconfig.core.UnmodifiableConfig values)
    {
        for(Entry entry : this.entries)
            entry.value.load(values.get(entry.path));
        this.onChange.run();
    }

    public String name()
    {
        return this.name;
    }

    public List<Entry> entries()
    {
        return this.entries;
    }

    /** @return the saved values, which differ from the active ones when connected to a server or outside of a world */
    public Map<Entry, Object> readValues()
    {
        CommentedConfig data = CommentedConfig.inMemory();
        try
        {
            if(Files.exists(this.path))
                data = this.read();
        }
        catch(IOException | RuntimeException e)
        {
            Constants.LOG.warn("Could not read {}", this.path.getFileName(), e);
        }
        Map<Entry, Object> values = new HashMap<>();
        for(Entry entry : this.entries)
            values.put(entry, entry.value.decodeOrDefault(data.get(entry.path)));
        return values;
    }

    boolean save(Map<Entry, Object> changes)
    {
        try
        {
            CommentedConfig data = Files.exists(this.path) ? this.read() : this.snapshot(true);
            changes.forEach((entry, value) -> data.set(entry.path, value instanceof Enum<?> enumeration ? enumeration.name() : value));
            this.write(data);
            return true;
        }
        catch(IOException | RuntimeException e)
        {
            Constants.LOG.warn("Could not save {}", this.path.getFileName(), e);
            return false;
        }
    }

    private CommentedConfig snapshot(boolean comments)
    {
        CommentedConfig data = CommentedConfig.inMemory();
        for(Entry entry : this.entries)
        {
            data.set(entry.path, entry.value.serialize());
            if(comments && !entry.comment.isBlank())
                data.setComment(entry.path, entry.comment);
        }
        return data;
    }

    private CommentedConfig read() throws IOException
    {
        if(Files.size(this.path) > MAX_FILE_SIZE)
            throw new IOException("Config exceeds the maximum size of " + MAX_FILE_SIZE + " bytes");
        return this.decode(Files.readString(this.path));
    }

    private void write(CommentedConfig data) throws IOException
    {
        Files.createDirectories(this.path.getParent());
        Path temp = Files.createTempFile(this.path.getParent(), this.path.getFileName().toString(), ".tmp");
        try
        {
            Files.writeString(temp, new TomlWriter().writeToString(data));
            try
            {
                Files.move(temp, this.path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch(AtomicMoveNotSupportedException e)
            {
                Files.move(temp, this.path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally
        {
            Files.deleteIfExists(temp);
        }
    }

    private void findEntries(Object settings, String prefix)
    {
        for(var field : settings.getClass().getFields())
        {
            ConfigProperty property = field.getAnnotation(ConfigProperty.class);
            if(property == null)
                continue;

            String name = prefix + property.name();
            try
            {
                Object fieldValue = field.get(settings);
                if(fieldValue instanceof ConfigValue<?> value)
                    this.entries.add(new Entry(name, property.comment(), value));
                else
                    this.findEntries(fieldValue, name + ".");
            }
            catch(IllegalAccessException e)
            {
                throw new IllegalStateException("Config property is not accessible: " + name, e);
            }
        }
    }

    public record Entry(String path, String comment, ConfigValue<?> value) {}
    private record FileStamp(FileTime modified, long size) {}
}
