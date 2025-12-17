package com.example.diaryapp;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DiaryListActivity extends AppCompatActivity {

    private static final String BASE_SECRET = "MyStrongBaseSecret#2025";

    private RecyclerView recyclerView;
    private DiaryAdapter adapter;
    private final List<DiaryModel> diaryList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diary_list);

        recyclerView = findViewById(R.id.recyclerViewDiary);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        dbHelper = new DatabaseHelper(this);

        // 适配器，支持删除
        adapter = new DiaryAdapter(this, new ArrayList<>(), diary -> {
            dbHelper.deleteDiary(diary.getId());
            loadDiary();
        });
        recyclerView.setAdapter(adapter);

        // 搜索框
        etSearch = findViewById(R.id.etSearch);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void afterTextChanged(Editable s) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterDiary(s.toString());
                }
            });
        }

        loadDiary();
    }

    /**
     * 从数据库加载全部日记
     */
    private void loadDiary() {
        diaryList.clear();
        try (Cursor cursor = dbHelper.getAllDiary()) {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                    String ivColonCipher = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONTENT));
                    int sensitivity = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SENSITIVITY));
                    String label = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LABEL));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE));

                    // 生成解密口令
                    int bucket = sensitivity >= 67 ? 90 : (sensitivity >= 34 ? 50 : 0);
                    String passphrase = BASE_SECRET + ":" + label + ":" + bucket;

                    String plaintext;
                    try {
                        plaintext = AESUtil.decrypt(ivColonCipher, passphrase);
                    } catch (Exception e) {
                        plaintext = "解密失败";
                    }

                    diaryList.add(new DiaryModel(id, plaintext, sensitivity, label, date));
                } while (cursor.moveToNext());
            }
        }
        adapter.updateList(new ArrayList<>(diaryList));
    }

    /**
     * 搜索过滤
     */
    private void filterDiary(String keyword) {
        List<DiaryModel> filtered = new ArrayList<>();
        for (DiaryModel d : diaryList) {
            if (String.valueOf(d.getId()).contains(keyword)
                    || (d.getDate() != null && d.getDate().contains(keyword))
                    || (d.getLabel() != null && d.getLabel().contains(keyword))
                    || (d.getContent() != null && d.getContent().contains(keyword))) {
                filtered.add(d);
            }
        }
        adapter.updateList(filtered);
    }

}
