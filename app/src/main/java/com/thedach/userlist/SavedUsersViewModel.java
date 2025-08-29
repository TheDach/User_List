package com.thedach.userlist;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class SavedUsersViewModel extends AndroidViewModel {

    private final UserDao usersDao;

    public SavedUsersViewModel(@NonNull Application application) {
        super(application);
        usersDao = UserDatabase.getInstance(application).userDao();
    }

    public LiveData<List<User>> getUsers() {
        return usersDao.getAllSavedUsers();
    }


}
