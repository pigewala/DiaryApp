package com.example.diaryapp;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PhotoDiaryActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private EditText etResult;
    private Button btnTake, btnPick, btnAnalyze, btnConfirm;

    private Uri currentPhotoUri;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // 拍照
    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(),
                    (Boolean success) -> {
                        if (success && currentPhotoUri != null) {
                            ivPreview.setImageBitmap(
                                    BitmapFactory.decodeFile(new File(currentPhotoUri.getPath()).getPath())
                            );
                            etResult.setText("");
                        } else {
                            Toast.makeText(this, "拍照取消或失败", Toast.LENGTH_SHORT).show();
                        }
                    });

    // 选图（系统文件选择器）
    private final ActivityResultLauncher<String[]> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                    (ActivityResultCallback<Uri>) uri -> {
                        if (uri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception ignore) {}
                            currentPhotoUri = uri;
                            ivPreview.setImageURI(uri);
                            etResult.setText("");
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_diary);

        ivPreview = findViewById(R.id.ivPreview);
        etResult  = findViewById(R.id.etResult);
        btnTake   = findViewById(R.id.btnTakePhoto);
        btnPick   = findViewById(R.id.btnPickImage);
        btnAnalyze= findViewById(R.id.btnAnalyze);
        btnConfirm= findViewById(R.id.btnConfirmDiary);

        btnTake.setOnClickListener(v -> takePhoto());
        btnPick.setOnClickListener(v -> pickImage());
        btnAnalyze.setOnClickListener(v -> analyzeImageAndGenerateDiary());
        btnConfirm.setOnClickListener(v -> confirmAndAddDiary());
    }

    private void takePhoto() {
        try {
            File cacheDir = new File(getCacheDir(), "images");
            if (!cacheDir.exists()) cacheDir.mkdirs();
            String time = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File photo = new File(cacheDir, "IMG_" + time + ".jpg");
            currentPhotoUri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", photo);
            takePictureLauncher.launch(currentPhotoUri);
        } catch (Exception e) {
            Toast.makeText(this, "创建照片文件失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void pickImage() {
        pickImageLauncher.launch(new String[]{"image/*"});
    }

    private void analyzeImageAndGenerateDiary() {
        if (currentPhotoUri == null) {
            Toast.makeText(this, "请先拍照或选择一张图片", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "正在调用AI生成日记...", Toast.LENGTH_SHORT).show();

        executor.submit(() -> {
            String diary = AiDiaryGenerator.generateDiaryFromImage(this, currentPhotoUri);

            runOnUiThread(() -> {
                etResult.setText(diary);
                copyToClipboard(diary);
                Toast.makeText(this, "AI生成完成，已复制到剪贴板", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void confirmAndAddDiary() {
        String diaryText = etResult.getText().toString().trim();
        if (diaryText.isEmpty()) {
            Toast.makeText(this, "请先生成日记", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(PhotoDiaryActivity.this, MainActivity.class);
        intent.putExtra("generated_diary", diaryText);
        startActivity(intent);
    }

    private void copyToClipboard(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("diary", text));
    }
}
