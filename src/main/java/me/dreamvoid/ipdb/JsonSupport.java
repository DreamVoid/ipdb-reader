package me.dreamvoid.ipdb;

import com.google.gson.*;

import java.lang.reflect.Type;

/**
 * 提供 JSON 序列化支持
 */
final class JsonSupport {

    private static final Gson GSON = new GsonBuilder().registerTypeAdapter(Network.class, new JsonSerializer<Network>() {
        @Override
        public JsonElement serialize(Network src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }
    }).create();

    /**
     * 工具类不允许实例化
     */
    private JsonSupport() {
    }

    /**
     * 将对象序列化为 JSON 字符串
     *
     * @param value 要序列化的对象
     * @return JSON 字符串
     */
    static String toJson(Object value) {
        return GSON.toJson(value);
    }
}
