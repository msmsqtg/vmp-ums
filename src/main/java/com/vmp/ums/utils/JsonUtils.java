package com.vmp.ums.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.List;

public class JsonUtils {
    /**
     * 将 POJO 类实例转换为 Fastjson JSONObject
     *
     * @param object POJO 类实例
     * @return Fastjson JSONObject
     */
    public static JSONObject toJsonObject(Object object) {
        if (object == null) {
            return null;
        }
        return (JSONObject) JSON.toJSON(object);
    }
    public static JSONArray listToJsonArray(List<?> list) {
        if (list == null || list.isEmpty()) {
            return new JSONArray(); // 返回空 JSONArray
        }

        JSONArray jsonArray = new JSONArray();
        for (Object obj : list) {
            //Fastjson可以自动将java对象转换为jsonobject，如果list里面的对象是基本类型，那么也可以正确的处理。
            JSONObject jsonObject = (JSONObject) JSONObject.toJSON(obj);
            jsonArray.add(jsonObject);
        }

        return jsonArray;
    }
    /**
     * Overloaded method to get the last JSONObject from a Fastjson JSONArray.
     * Returns null if the array is null or empty.
     *
     * @param jsonArray The JSONArray to process.
     * @return The last JSONObject, or null if not found/empty.
     */
    public static JSONObject getLastJSONObject(JSONArray jsonArray) {
        if (jsonArray == null || jsonArray.isEmpty()) {
            return null;
        }
        return jsonArray.getJSONObject(jsonArray.size() - 1);
    }

}
