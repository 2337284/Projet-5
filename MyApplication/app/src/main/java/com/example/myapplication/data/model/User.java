package com.example.myapplication.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String email;
    public String passwordHash;
    public long createdAt;

    // ✅ Constructeur vide exigé par Room
    public User() {}
}
