package com.example.diaryapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TestAiActivity extends AppCompatActivity {

    EditText inputText;
    Button btnAnalyze;
    TextView tvResult;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_ai);

        inputText = findViewById(R.id.editTextInput);
        btnAnalyze = findViewById(R.id.btnAnalyze);
        tvResult = findViewById(R.id.tvResult);

        btnAnalyze.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String text = inputText.getText().toString().trim();
                if (text.isEmpty()) {
                    Toast.makeText(TestAiActivity.this, "请输入内容", Toast.LENGTH_SHORT).show();
                    return;
                }

                tvResult.setText("正在调用 AI 分析…");

                executor.submit(() -> {
                    try {
                        AiAnalyzer.Result r = AiAnalyzer.analyzeAsync(text).call();
                        mainHandler.post(() -> {
                            tvResult.setText("敏感度：" + r.score + " / " + r.label);
                        });
                    } catch (Exception e) {
                        mainHandler.post(() ->
                                tvResult.setText("调用失败: " + e.getMessage()));
                    }
                });
            }
        });
    }
}
