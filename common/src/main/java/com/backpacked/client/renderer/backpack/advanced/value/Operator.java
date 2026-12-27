// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.value;

import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

import java.util.function.BiFunction;

public enum Operator implements StringRepresentable
{
    FIRST("first", (leftOperand, rightOperand) -> leftOperand),
    LAST("last", (leftOperand, rightOperand) -> rightOperand),
    ADD("add", Double::sum),
    SUBTRACT("subtract", (leftOperand, rightOperand) -> leftOperand - rightOperand),
    MULTIPLY("multiply", (leftOperand, rightOperand) -> leftOperand * rightOperand),
    DIVIDE("divide", (leftOperand, rightOperand) -> leftOperand / rightOperand),
    MODULO("modulo", (leftOperand, rightOperand) -> leftOperand % rightOperand),
    POSITIVE_MODULO("positive_modulo", Mth::positiveModulo),
    MIN("min", Math::min),
    MAX("max", Math::max),
    POWER("power", Math::pow);

    public static final Codec<Operator> CODEC = StringRepresentable.fromEnum(Operator::values);

    private final String name;
    private final BiFunction<Double, Double, Double> function;

    Operator(String name, BiFunction<Double, Double, Double> function)
    {
        this.name = name;
        this.function = function;
    }

    public BiFunction<Double, Double, Double> function()
    {
        return this.function;
    }

    @Override
    public String getSerializedName()
    {
        return this.name;
    }
}
