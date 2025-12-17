package com.example.diaryapp;

import android.util.Log;
import com.google.gson.Gson;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.Callable;

/**
 * 语义分析：返回敏感度分数(0-100)与标签(label)，用于动态加密强度/口令。
 * 说明：
 * 1) 使用 Qwen (通义千问 DashScope，中国大陆版)。
 * 2) 如果 API 调用失败，则回退到本地关键词打分。
 */
public class AiAnalyzer {

    public static class Result {
        public int score;     // 0-100
        public String label;  // e.g., "LOW" / "MEDIUM" / "HIGH"
    }

    private static final Gson GSON = new Gson();
    private static final OkHttpClient CLIENT = new OkHttpClient();

    // ======== 使用 Qwen ========
    private static final String QWEN_URL =
            "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

    // 你的真实 API Key（注意，正式开发别硬编码，可以放 local.properties）
    private static final String QWEN_API_KEY =
            "sk-c7ac9d7eb80c422bb26bc4ef0d1bb86d";

    private static final String QWEN_MODEL = "qwen-plus";

    // 统一提示词：强制返回严格JSON
    private static final String SYSTEM_PROMPT =
            "You are a classifier. Given a diary text, output a STRICT JSON with fields: " +
                    "{\"score\": <0-100 integer>, \"label\": \"LOW|MEDIUM|HIGH\"}. " +
                    "Score 0-33 as LOW, 34-66 as MEDIUM, 67-100 as HIGH. " +
                    "Do not output anything except the JSON.";

    public static Callable<Result> analyzeAsync(String diaryText) {
        return () -> {
            try {
                return callQwen(diaryText);
            } catch (Exception e) {
                Log.e("AiAnalyzer", "API error, fallback offline. " + e.getMessage());
                return offlineFallback(diaryText);
            }
        };
    }

    // ============ Qwen (DashScope) ==============
    private static Result callQwen(String diaryText) throws IOException {
        String bodyJson = "{\n" +
                "  \"model\": \"" + QWEN_MODEL + "\",\n" +
                "  \"messages\": [\n" +
                "    {\"role\": \"system\", \"content\": " + GSON.toJson(SYSTEM_PROMPT) + "},\n" +
                "    {\"role\": \"user\", \"content\": " + GSON.toJson(diaryText) + "}\n" +
                "  ]\n" +
                "}";

        Request req = new Request.Builder()
                .url(QWEN_URL)
                .addHeader("Authorization", "Bearer " + QWEN_API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(bodyJson, MediaType.parse("application/json")))
                .build();

        try (Response resp = CLIENT.newCall(req).execute()) {
            if (!resp.isSuccessful()) {
                throw new IOException("HTTP " + resp.code() + ": " +
                        (resp.body() != null ? resp.body().string() : ""));
            }
            String respStr = resp.body() != null ? resp.body().string() : "";

            // 兼容 openai 风格的响应
            DeepseekResp parsed = GSON.fromJson(respStr, DeepseekResp.class);
            String content = parsed.choices.get(0).message.content;

            return GSON.fromJson(content, Result.class);
        }
    }

    // 通用响应结构
    private static class DeepseekResp {
        java.util.List<Choice> choices;
        static class Choice {
            Message message;
        }
        static class Message {
            String role;
            String content;
        }
    }

    // ============ 离线回退 ==============
    private static Result offlineFallback(String text) {
        String t = text == null ? "" : text.toLowerCase();
        int score = 10;
        if (t.contains("密码") || t.contains("银行卡") || t.contains("隐私") || t.contains("地址") ||
                t.contains("secret") || t.contains("id") || t.contains("phone")) {
            score = 80;
        } else if (t.contains("难过") || t.contains("沮丧") || t.contains("压力") || t.contains("争吵")) {
            score = 55;
        }
        Result r = new Result();
        r.score = score;
        r.label = score >= 67 ? "HIGH" : (score >= 34 ? "MEDIUM" : "LOW");
        return r;
    }
}
