package com.example.diaryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "DiaryDB.db";
    private static final int VERSION = 6; // 🚀 每次修改表结构要递增

    // ========== 日记表 ==========
    public static final String TABLE_DIARY = "Diary";
    public static final String COL_ID = "id";
    public static final String COL_CONTENT = "content";   // 加密后的日记
    public static final String COL_SENSITIVITY = "sensitivity";
    public static final String COL_LABEL = "label";
    public static final String COL_DATE = "date"; // 保存时间戳

    // ========== 用户表 ==========
    public static final String TABLE_USERS = "Users";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_ROLE = "role"; // "user" 或 "admin"

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建日记表
        String createDiary = "CREATE TABLE " + TABLE_DIARY + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CONTENT + " TEXT, " +
                COL_SENSITIVITY + " INTEGER, " +
                COL_LABEL + " TEXT, " +
                COL_DATE + " TEXT DEFAULT (datetime('now','localtime')))";
        db.execSQL(createDiary);

        // 创建用户表
        String createUser = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT, " +
                COL_ROLE + " TEXT)";
        db.execSQL(createUser);

        // 默认插入一个管理员账号
        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME, "admin");
        cv.put(COL_PASSWORD, "admin123"); // ⚠️ 示例用明文，最好以后改成加密存储
        cv.put(COL_ROLE, "admin");
        db.insert(TABLE_USERS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 开发阶段：直接删表重建
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DIARY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 防止 "Can't downgrade database" 报错
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DIARY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ================= 日记相关 =================

    // 插入加密后的日记（自动带日期）
    public boolean insertDiaryEncrypted(String ivColonCipher, int sensitivity, String label) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CONTENT, ivColonCipher);
        cv.put(COL_SENSITIVITY, sensitivity);
        cv.put(COL_LABEL, label);
        cv.put(COL_DATE, String.valueOf(System.currentTimeMillis())); // 存时间戳
        long result = db.insert(TABLE_DIARY, null, cv);
        return result != -1;
    }

    // 查询所有日记（按时间倒序）
    public Cursor getAllDiary() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_DIARY + " ORDER BY " + COL_DATE + " DESC", null);
    }

    // 删除日记
    public void deleteDiary(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_DIARY, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // 更新一条日记
    public boolean updateDiaryEncrypted(int id, String ivColonCipher, int sensitivity, String label) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CONTENT, ivColonCipher);
        values.put(COL_SENSITIVITY, sensitivity);
        values.put(COL_LABEL, label);
        values.put(COL_DATE, String.valueOf(System.currentTimeMillis())); // 更新时间戳
        int rows = db.update(TABLE_DIARY, values, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // ================= 用户相关 =================

    // 注册用户
    public boolean registerUser(String username, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME, username);
        cv.put(COL_PASSWORD, password);
        cv.put(COL_ROLE, role);
        long result = db.insert(TABLE_USERS, null, cv);
        return result != -1;
    }

    // 检查登录（返回角色）
    public String checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_ROLE + " FROM " + TABLE_USERS +
                        " WHERE " + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?",
                new String[]{username, password});
        if (cursor.moveToFirst()) {
            String role = cursor.getString(0);
            cursor.close();
            return role;
        }
        cursor.close();
        return null;
    }

    // 查询所有用户（给管理员用）
    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USERS, null);
    }

    // 删除用户（给管理员用）
    public void deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
    }
}
