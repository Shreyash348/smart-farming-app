package com.example.smartfarmingapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
	
	private static final String DB_NAME = "SmartFarming.db";
	private static final int DB_VERSION = 1;
	
	public DatabaseHelper(Context context) {
		super(context, DB_NAME, null, DB_VERSION);
	}
	
	@Override
	public void onCreate(SQLiteDatabase db) {
		db.execSQL("CREATE TABLE users (" +
				"id INTEGER PRIMARY KEY AUTOINCREMENT," +
				"name TEXT," +
				"email TEXT UNIQUE," +
				"password TEXT)");
	}
	
	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
		db.execSQL("DROP TABLE IF EXISTS users");
		onCreate(db);
	}
	
	// Register user
	public boolean insertUser(String name, String email, String password) {
		SQLiteDatabase db = this.getWritableDatabase();
		ContentValues cv = new ContentValues();
		cv.put("name", name);
		cv.put("email", email);
		cv.put("password", password);
		
		long result = db.insert("users", null, cv);
		return result != -1;
	}
	
	// Login check
	public boolean checkLogin(String email, String password) {
		SQLiteDatabase db = this.getReadableDatabase();
		Cursor cursor = db.rawQuery(
				"SELECT * FROM users WHERE email=? AND password=?",
				new String[]{email, password}
		);
		boolean exists = cursor.getCount() > 0;
		cursor.close();
		return exists;
	}
}
