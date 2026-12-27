// Modified by HolyfcMoly, 2026-12-27. Based on Framework by MrCrayfish (LGPL 2.1).
package com.backpacked.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.util.GsonHelper;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads models whose elements ("components") may exceed the size limits of vanilla.
 */
public class OpenModelDeserializer extends CuboidModel.Deserializer implements UnbakedModelDeserializer
{
    public static void register()
    {
        OpenModelDeserializer deserializer = new OpenModelDeserializer();
        UnbakedModelDeserializer.register(Utils.id("open_model"), deserializer);
    }

    @Override
    public UnbakedModel deserialize(JsonObject object, JsonDeserializationContext context)
    {
        return this.deserialize(object, CuboidModel.class, context);
    }

    @Override
    protected UnbakedGeometry getElements(JsonDeserializationContext context, JsonObject object)
    {
        List<CuboidModelElement> elements = new ArrayList<>();
        for(JsonElement element : GsonHelper.getAsJsonArray(object, "components", new JsonArray()))
        {
            elements.add(readElement(element.getAsJsonObject(), context));
        }
        return new UnbakedCuboidGeometry(elements);
    }

    private static CuboidModelElement readElement(JsonObject object, JsonDeserializationContext context)
    {
        Vector3f from = readVector(object, "from");
        Vector3f to = readVector(object, "to");
        // Vanilla rejects positions outside its limits, so let it read a zero sized element instead
        JsonArray zero = new JsonArray();
        for(int i = 0; i < 3; i++) zero.add(0F);
        object.add("from", zero);
        object.add("to", zero);
        CuboidModelElement e = context.deserialize(object, CuboidModelElement.class);
        return new CuboidModelElement(from, to, e.faces(), e.rotation(), e.shadeDirectionOverride(), e.lightEmission());
    }

    private static Vector3f readVector(JsonObject object, String name)
    {
        JsonArray array = GsonHelper.getAsJsonArray(object, name);
        if(array.size() != 3)
            throw new JsonParseException("Expected 3 " + name + " values, found: " + array.size());
        return new Vector3f(
            GsonHelper.convertToFloat(array.get(0), name + "[0]"),
            GsonHelper.convertToFloat(array.get(1), name + "[1]"),
            GsonHelper.convertToFloat(array.get(2), name + "[2]")
        );
    }
}
