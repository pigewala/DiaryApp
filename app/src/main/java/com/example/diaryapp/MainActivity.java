package com.example.diaryapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    EditText diaryInput;
    Button saveButton, viewButton, testAiButton, photoDiaryButton;
    DatabaseHelper dbHelper;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // 基础口令
    private static final String BASE_SECRET = "MyStrongBaseSecret#2025";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        diaryInput = findViewById(R.id.editTextDiary);
        saveButton = findViewById(R.id.btnSave);
        viewButton = findViewById(R.id.btnViewDiary);
        testAiButton = findViewById(R.id.btnTestAi);
        photoDiaryButton = findViewById(R.id.btnPhotoDiary);

        dbHelper = new DatabaseHelper(this);

        // ✅ 如果 PhotoDiaryActivity 返回了生成的内容，就填充到输入框
        String generatedDiary = getIntent().getStringExtra("generated_diary");
        if (generatedDiary != null && !generatedDiary.isEmpty()) {
            diaryInput.setText(generatedDiary);
        }

        // 保存日记
        saveButton.setOnClickListener(v -> {
            final String text = diaryInput.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(MainActivity.this, "请输入内容！", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "正在语义分析…", Toast.LENGTH_SHORT).show();

            executor.submit(() -> {
                try {
                    AiAnalyzer.Result r = AiAnalyzer.analyzeAsync(text).call();
                    int bucket = r.score >= 67 ? 90 : (r.score >= 34 ? 50 : 0);
                    String passphrase = BASE_SECRET + ":" + r.label + ":" + bucket;

                    String ivColonCipher = AESUtil.encrypt(text, passphrase);
                    boolean ok = ivColonCipher != null &&
                            dbHelper.insertDiaryEncrypted(ivColonCipher, r.score, r.label);

                    mainHandler.post(() -> {
                        if (ok) {
                            Toast.makeText(MainActivity.this,
                                    "已保存（敏感度 " + r.score + "/" + r.label + "）", Toast.LENGTH_SHORT).show();
                            diaryInput.setText("");
                        } else {
                            Toast.makeText(MainActivity.this, "保存失败！", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    mainHandler.post(() ->
                            Toast.makeText(MainActivity.this, "分析失败，请稍后重试", Toast.LENGTH_SHORT).show());
                }
            });
        });

        // 查看日记
        viewButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, DiaryListActivity.class));
        });

        // 测试 AI 分析
        testAiButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, TestAiActivity.class));
        });

        // 拍照生成日记
        photoDiaryButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, PhotoDiaryActivity.class));
        });
    }
}
