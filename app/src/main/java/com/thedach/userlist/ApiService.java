package com.thedach.userlist;

import com.thedach.userlist.pojo.User;

import java.util.List;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {

    @GET("users")
    Single<List<User>> loadUsers();

    @GET("users/{userId}")
    Single<User> loadUserById(@Path("userId") int userId);
}