package com.backpacked.config;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public final class ConfigValue<T>
{
    private final T defaultValue;
    private final Function<Object, T> decode;
    private final String range;
    private volatile T value;

    private ConfigValue(T defaultValue, Function<Object, T> decode)
    {
        this(defaultValue, decode, "");
    }

    private ConfigValue(T defaultValue, Function<Object, T> decode, String range)
    {
        this.range = range;
        this.defaultValue = defaultValue;
        this.decode = decode;
        this.value = defaultValue;
    }

    public T get()
    {
        return this.value;
    }

    public T getDefault()
    {
        return this.defaultValue;
    }

    /** The accepted numbers, empty for everything else */
    public String getRange()
    {
        return this.range;
    }

    /** @return the value of the text typed by a player or null if it is not valid */
    public @Nullable T parse(String text)
    {
        text = text.trim();
        try
        {
            if(this.defaultValue instanceof Integer)
                return this.decode.apply(Integer.valueOf(text));
            if(this.defaultValue instanceof Double)
                return this.decode.apply(Double.valueOf(text.replace(',', '.')));
            if(this.defaultValue instanceof List<?>)
            {
                List<String> parts = text.isEmpty() ? List.of() : Arrays.stream(text.split(",")).map(String::trim).toList();
                T strings = this.decode.apply(parts);
                return strings != null ? strings : this.decode.apply(parts.stream().map(Integer::valueOf).toList());
            }
            return this.decode.apply(text);
        }
        catch(NumberFormatException e)
        {
            return null;
        }
    }

    T decodeOrDefault(Object raw)
    {
        T decoded = this.decode.apply(raw);
        return decoded == null ? this.defaultValue : decoded;
    }

    void load(Object raw)
    {
        this.value = this.decodeOrDefault(raw);
    }

    Object serialize()
    {
        T current = this.get();
        return current instanceof Enum<?> enumeration ? enumeration.name() : current;
    }

    public static ConfigValue<Boolean> bool(boolean defaultValue)
    {
        return new ConfigValue<>(defaultValue, raw -> raw instanceof Boolean value ? value : null);
    }

    public static ConfigValue<Integer> integer(int defaultValue, int min, int max)
    {
        return new ConfigValue<>(defaultValue, raw -> raw instanceof Integer value && value >= min && value <= max ? value : null, min + " – " + (max == Integer.MAX_VALUE ? "∞" : max));
    }

    public static ConfigValue<Double> decimal(double defaultValue, double min, double max)
    {
        return new ConfigValue<>(defaultValue, raw -> {
            if(raw instanceof Number number)
            {
                double value = number.doubleValue();
                if(value >= min && value <= max)
                    return value;
            }
            return null;
        }, min + " – " + max);
    }

    public static ConfigValue<String> string(String defaultValue, Predicate<String> validate)
    {
        return new ConfigValue<>(defaultValue, raw -> raw instanceof String value && validate.test(value) ? value : null);
    }

    public static <E extends Enum<E>> ConfigValue<E> enumeration(E defaultValue)
    {
        E[] values = defaultValue.getDeclaringClass().getEnumConstants();
        return new ConfigValue<>(defaultValue, raw -> {
            if(raw instanceof String text)
            {
                for(E value : values)
                {
                    if(value.name().equalsIgnoreCase(text))
                        return value;
                }
            }
            return null;
        });
    }

    public static <E> ConfigValue<List<E>> list(Class<E> elementType, Predicate<E> validate, List<E> defaultValue)
    {
        return new ConfigValue<>(List.copyOf(defaultValue), raw -> {
            if(!(raw instanceof List<?> entries))
                return null;

            List<E> values = new ArrayList<>(entries.size());
            for(Object entry : entries)
            {
                if(!elementType.isInstance(entry))
                    return null;
                E element = elementType.cast(entry);
                if(!validate.test(element))
                    return null;
                values.add(element);
            }
            return List.copyOf(values);
        });
    }
}
