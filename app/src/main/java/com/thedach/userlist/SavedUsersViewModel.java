package com.thedach.userlist;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.thedach.userlist.pojo.User;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class SavedUsersViewModel extends AndroidViewModel {

    private final UserDao usersDao; // Создается с помощью Hilt

    @Inject
    public SavedUsersViewModel(@NonNull Application application, UserDao userDao) {
        super(application);
        this.usersDao = userDao;
    }

    public LiveData<List<User>> getUsers() {
        return usersDao.getAllSavedUsers();
    }


}
