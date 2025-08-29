package com.thedach.userlist;

import android.app.Application;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class DatabaseModule {

    @Provides
    @Singleton
    public static UserDatabase provideUserDatabase(Application application) {
        return UserDatabase.getInstance(application);
    }

    @Provides
    public static UserDao provideUserDao(UserDatabase database) {
        return database.userDao();
    }
}
