package com.example.diaryapp;

import android.content.Context;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;

import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AiDiaryGenerator {

    // 通义千问 Chat Completions API
    private static final String QWEN_URL =
            "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

    // ⚠️ 替换成你的 API Key
    private static final String API_KEY = "sk-c7ac9d7eb80c422bb26bc4ef0d1bb86d";

    private static final OkHttpClient CLIENT = new OkHttpClient();
    private static final Gson GSON = new Gson();

    public static String generateDiaryFromImage(Context context, Uri imageUri) {
        try {
            // 1. 图片转 Base64
            String base64Img = uriToBase64(context, imageUri);
            String imageUrl = "data:image/jpeg;base64," + base64Img;

            // 2. 构造请求 JSON (OpenAI 格式)
            String bodyJson = "{\n" +
                    "  \"model\": \"qwen-vl-plus\",\n" +
                    "  \"messages\": [\n" +
                    "    {\n" +
                    "      \"role\": \"user\",\n" +
                    "      \"content\": [\n" +
                    "        { \"type\": \"image_url\", \"image_url\": { \"url\": \"" + imageUrl + "\" } },\n" +
                    "        { \"type\": \"text\", \"text\": \"请根据图片内容帮我生成一段中文日记。\" }\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";

            // 3. 发送请求
            Request req = new Request.Builder()
                    .url(QWEN_URL)
                    .addHeader("Authorization", "Bearer " + API_KEY.trim())
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(bodyJson, MediaType.parse("application/json")))
                    .build();

            try (Response resp = CLIENT.newCall(req).execute()) {
                String respStr = resp.body() != null ? resp.body().string() : "";
                Log.d("AiDiaryGenerator", "resp=" + respStr);

                // 4. 解析
                QwenResp parsed = GSON.fromJson(respStr, QwenResp.class);
                if (parsed != null &&
                        parsed.choices != null &&
                        !parsed.choices.isEmpty()) {
                    return parsed.choices.get(0).message.content;
                } else {
                    return "日记生成失败：未获取到有效内容\n" + respStr;
                }
            }

        } catch (Exception e) {
            Log.e("AiDiaryGenerator", "调用失败", e);
            return "日记生成失败：" + e.getMessage();
        }
    }

    // ======== 工具：Uri 转 Base64 ========
    private static String uriToBase64(Context context, Uri uri) throws Exception {
        InputStream is = context.getContentResolver().openInputStream(uri);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int len;
        while ((len = is.read(buf)) != -1) {
            baos.write(buf, 0, len);
        }
        is.close();
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
    }

    // ======== 解析 JSON ========
    private static class QwenResp {
        List<Choice> choices;
        static class Choice {
            Message message;
        }
        static class Message {
            String role;
            String content;
        }
    }
}
