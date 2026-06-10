package com.studentmgmt.util;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class JsonUtil {
    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Date.class, new TypeAdapter<Date>() {
                private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
                @Override
                public void write(JsonWriter out, Date value) throws IOException {
                    if (value == null) { out.nullValue(); } else { out.value(fmt.format(value)); }
                }
                @Override
                public Date read(JsonReader in) throws IOException {
                    if (in.peek() == JsonToken.NULL) { in.nextNull(); return null; }
                    String s = in.nextString();
                    if (s == null || s.isEmpty()) return null;
                    try { return new Date(fmt.parse(s).getTime()); } catch (Exception e) { return null; }
                }
            })
            .registerTypeAdapter(Timestamp.class, new TypeAdapter<Timestamp>() {
                private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                @Override
                public void write(JsonWriter out, Timestamp value) throws IOException {
                    if (value == null) { out.nullValue(); } else { out.value(fmt.format(value)); }
                }
                @Override
                public Timestamp read(JsonReader in) throws IOException {
                    if (in.peek() == JsonToken.NULL) { in.nextNull(); return null; }
                    String s = in.nextString();
                    if (s == null || s.isEmpty()) return null;
                    try { return new Timestamp(fmt.parse(s).getTime()); } catch (Exception e) { return null; }
                }
            })
            .create();

    public static void writeJson(HttpServletResponse response, Object obj) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter writer = response.getWriter();
        writer.write(gson.toJson(obj));
        writer.flush();
    }

    public static <T> T readJson(HttpServletRequest request, Class<T> clazz) {
        try {
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return gson.fromJson(sb.toString(), clazz);
        } catch (IOException | JsonSyntaxException e) {
            logger.warn("解析请求JSON失败: {}", e.getMessage());
            return null;
        }
    }

    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }
}
