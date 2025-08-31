package com.thedach.userlist;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.thedach.userlist.pojo.User;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

@HiltViewModel
public class UserDetailViewModel extends AndroidViewModel {

    private static final String TAG = "UserDetailViewModel";

    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private final UserDao userDao; // Создается с помощью Hilt

    @Inject
    public UserDetailViewModel(@NonNull Application application, UserDao userDao) {
        super(application);
        this.userDao = userDao;
    }

    // Возвращаем пользователя из БД Если его нет будет null если нам вернуло пользователя, то устанавляем звезду
    public LiveData<User> getSavedUser(User user) {
        return userDao.getSavedUser(user.getUserId());
    }

    // Добавляем пользователя в БД
    public void insertUserToSaved(User user) {
        Disposable disposable = userDao.insertUser(user)
                .subscribeOn(Schedulers.io())
                .subscribe();
        compositeDisposable.add(disposable);
    }
    // Удаляем пользователя из БД
    public void removeUserFromSaved(User user) {
        Disposable disposable = userDao.removeUser(user.getUserId())
                .observeOn(Schedulers.io())
                .subscribe();
        compositeDisposable.add(disposable);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        compositeDisposable.dispose();
    }
}
