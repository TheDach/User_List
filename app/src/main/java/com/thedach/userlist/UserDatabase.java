package com.thedach.userlist;


import android.app.Application;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.thedach.userlist.pojo.User;

@Database(entities = {User.class}, version = 1, exportSchema = false)
public abstract class UserDatabase extends RoomDatabase {

    private static UserDatabase instance = null;
    private static final String NAME_DB = "users.db";

    public static UserDatabase getInstance(Application application) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    application,
                    UserDatabase.class,
                    NAME_DB
            ).build();
        }
        return instance;
    }

    public abstract UserDao userDao();
}
