package com.example.diaryapp;

public class DiaryModel {
    private final int id;
    private final String content;   // ✅ 已解密后的文本
    private final int sensitivity;
    private final String label;
    private final String date;      // 日期（新增）

    // 带日期的构造函数（推荐用这个）
    public DiaryModel(int id, String content, int sensitivity, String label, String date) {
        this.id = id;
        this.content = content;
        this.sensitivity = sensitivity;
        this.label = label;
        this.date = date;
    }

    // Getter 方法
    public int getId() { return id; }
    public String getContent() { return content; }
    public int getSensitivity() { return sensitivity; }
    public String getLabel() { return label; }
    public String getDate() { return date; }
}
