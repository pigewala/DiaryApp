package com.example.diaryapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditDiaryActivity extends AppCompatActivity {

    EditText editText;
    Button btnUpdate;
    DatabaseHelper dbHelper;
    int diaryId;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final String BASE_SECRET = "MyStrongBaseSecret#2025";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_diary);

        editText = findViewById(R.id.editTextUpdate);
        btnUpdate = findViewById(R.id.btnUpdate);
        dbHelper = new DatabaseHelper(this);

        // 获取传过来的数据
        diaryId = getIntent().getIntExtra("id", -1);
        String content = getIntent().getStringExtra("content");

        if (content != null) {
            editText.setText(content);
        }

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String newText = editText.getText().toString().trim();
                if (newText.isEmpty()) {
                    Toast.makeText(EditDiaryActivity.this, "内容不能为空！", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(EditDiaryActivity.this, "正在语义分析…", Toast.LENGTH_SHORT).show();

                // 后台线程调用大模型
                executor.submit(() -> {
                    try {
                        AiAnalyzer.Result r = AiAnalyzer.analyzeAsync(newText).call();
                        int bucket = r.score >= 67 ? 90 : (r.score >= 34 ? 50 : 0);
                        String passphrase = BASE_SECRET + ":" + r.label + ":" + bucket;

                        String ivColonCipher = AESUtil.encrypt(newText, passphrase);
                        boolean ok = ivColonCipher != null &&
                                dbHelper.updateDiaryEncrypted(diaryId, ivColonCipher, r.score, r.label);

                        mainHandler.post(() -> {
                            if (ok) {
                                Toast.makeText(EditDiaryActivity.this,
                                        "更新成功（敏感度 " + r.score + "/" + r.label + "）",
                                        Toast.LENGTH_SHORT).show();
                                finish(); // 返回列表
                            } else {
                                Toast.makeText(EditDiaryActivity.this, "更新失败！", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        mainHandler.post(() ->
                                Toast.makeText(EditDiaryActivity.this, "语义分析失败，请稍后重试", Toast.LENGTH_SHORT).show());
                    }
                });
            }
        });
    }
}
