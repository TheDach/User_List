package com.thedach.userlist;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.thedach.userlist.pojo.User;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;

@Dao
public interface UserDao {

    @Query("SELECT * FROM saved_users")
    LiveData<List<User>> getAllSavedUsers();

    @Query("SELECT * FROM saved_users WHERE userId = :userId")
    LiveData<User> getSavedUser(int userId); // Для подсветки маркера добавления в "Сохраненные"

    @Insert
    Completable insertUser(User user);

    @Query("DELETE FROM saved_users WHERE userId = :userId")
    Completable removeUser(int userId);
}
