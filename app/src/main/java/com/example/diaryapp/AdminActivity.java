package com.example.diaryapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserAdapter adapter;
    private DatabaseHelper dbHelper;
    private final List<UserModel> userList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        recyclerView = findViewById(R.id.recyclerViewUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);

        // 初始化适配器，并设置删除用户回调
        adapter = new UserAdapter(this, userList, userId -> {
            dbHelper.deleteUser(userId);
            Toast.makeText(this, "用户已删除", Toast.LENGTH_SHORT).show();
            loadUsers(); // 刷新列表
        });

        recyclerView.setAdapter(adapter);

        // 加载用户数据
        loadUsers();
    }

    private void loadUsers() {
        userList.clear();
        try (Cursor cursor = dbHelper.getAllUsers()) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID));
                    String username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USERNAME));
                    String role = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ROLE));

                    userList.add(new UserModel(id, username, role));
                } while (cursor.moveToNext());
            }
        }
        adapter.updateList(new ArrayList<>(userList)); // 更新列表
    }
}
