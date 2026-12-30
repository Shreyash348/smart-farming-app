package com.example.smartfarmingapp;

public class UserModel {
	public String name, email;
	
	public UserModel() {} // Required for Firebase
	
	public UserModel(String name, String email) {
		this.name = name;
		this.email = email;
	}
}
