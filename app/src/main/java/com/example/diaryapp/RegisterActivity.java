package com.example.diaryapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etNewUser, etNewPass;
    Button btnDoRegister;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNewUser = findViewById(R.id.etNewUsername);
        etNewPass = findViewById(R.id.etNewPassword);
        btnDoRegister = findViewById(R.id.btnDoRegister);

        dbHelper = new DatabaseHelper(this);

        btnDoRegister.setOnClickListener(v -> {
            String username = etNewUser.getText().toString().trim();
            String password = etNewPass.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.registerUser(username, password, "user");
            if (success) {
                Toast.makeText(this, "注册成功，请返回登录", Toast.LENGTH_SHORT).show();
                finish(); // 回到登录页
            } else {
                Toast.makeText(this, "注册失败，用户名可能已存在", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
