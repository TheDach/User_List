package com.thedach.userlist;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.thedach.userlist.pojo.User;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.schedulers.Schedulers;

@HiltViewModel
public class MainViewModel extends AndroidViewModel {

    private static final String TAG = "MainViewModel";

    private final ApiService apiService;
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private final MutableLiveData<List<User>> users = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    /// Объект ViewModel живет дольше чем активити, поэтому что бы не загружать
    /// данныее (вызвать loadUsers) снова и свнова при повороте телефона, закидываем в конструктор
    @Inject
    public MainViewModel(@NonNull Application application, ApiService apiService) {
        super(application);
        this.apiService = apiService;
        loadUsers();
    }

    public LiveData<List<User>> getUsers() {
        return users;
    }

    // Маркер для отображения/скрытия progressBar'а
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // Загружаем весь список пользователей с API и кладем в MutableLiveData
    public void loadUsers() {
        Disposable disposable = apiService.loadUsers()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(new Consumer<Disposable>() {
                    @Override
                    public void accept(Disposable disposable) throws Throwable {
                        isLoading.setValue(true);
                    }
                })
                .doAfterTerminate(new Action() {
                    @Override
                    public void run() throws Throwable {
                        isLoading.setValue(false);
                    }
                })
                .subscribe(new Consumer<List<User>>() {
                    @Override
                    public void accept(List<User> usersFromApi) throws Throwable {
                        List<User> oldUserList = users.getValue();

                        if (oldUserList != null) {
                            /// Сохраняем значени из LiveData, иначе они будут загружаться новые, а
                            /// старые будут затираться новыми, поэтому мы берем старые из LiveData
                            /// и сохраняем их, после чего добавляем после них новые полученые
                            oldUserList.addAll(usersFromApi);
                            users.setValue(oldUserList);
                        } else {
                            /// Для самой первой загрузки данных, когда users пустой
                            users.setValue(usersFromApi);
                        }
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Throwable {
                        Log.d(TAG, "ОШИБКА: " + throwable.toString());
                    }
                });
        compositeDisposable.add(disposable);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        compositeDisposable.dispose();
    }
}
