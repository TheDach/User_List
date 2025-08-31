package com.thedach.userlist;

import android.app.Application;

import androidx.room.Room;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class DatabaseModule {
    private static final String NAME_DB = "users.db";

    @Provides
    @Singleton
    public static UserDatabase provideUserDatabase(Application application) {
        return Room.databaseBuilder(
                application,
                UserDatabase.class,
                NAME_DB
        ).build();
    }

    @Provides
    public static UserDao provideUserDao(UserDatabase database) {
        return database.userDao();
    }
}
