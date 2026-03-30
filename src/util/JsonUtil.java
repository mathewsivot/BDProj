package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;

import java.time.LocalDate;
import java.time.LocalTime;

public final class JsonUtil {
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
            context.serialize(src == null ? null : src.toString()))
        .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
            json == null || json.isJsonNull() ? null : LocalDate.parse(json.getAsString()))
        .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (src, typeOfSrc, context) ->
            context.serialize(src == null ? null : src.toString()))
        .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, typeOfT, context) ->
            json == null || json.isJsonNull() ? null : LocalTime.parse(json.getAsString()))
        .create();

    private JsonUtil() {
    }

    public static Gson gson() {
        return GSON;
    }
}
