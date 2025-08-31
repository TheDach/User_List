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
    private static final String ERROR_NO_NETWORK = "Нет подключения к интернету";

    private final ApiService apiService; // Создается с помощью Hilt
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private final MutableLiveData<List<User>> users = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMassage = new MutableLiveData<>();

    /// Объект ViewModel живет дольше чем активити, поэтому что бы не загружать
    /// данныее (вызвать loadUsers) снова и свнова при повороте телефона, закидываем в конструктор
    @Inject
    public MainViewModel(@NonNull Application application, ApiService apiService) {
        super(application);
        this.apiService = apiService;

        // Провекрка интернет подключения перед первой загрузкой
        if (ErrorHandler.isNetworkAvailable(application)) {
            loadUsers();
        } else {
            errorMassage.setValue(ERROR_NO_NETWORK);
        }
    }

    public LiveData<List<User>> getUsers() {
        return users;
    }

    // Маркер для отображения/скрытия progressBar'а
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMassage() {
        return errorMassage;
    }

    // Загружаем весь список пользователей с API и кладем в MutableLiveData
    public void loadUsers() {

        // когда пытаемся загрузить по новой,проверяем интернет
        if (!ErrorHandler.isNetworkAvailable(getApplication())) {
            errorMassage.setValue(ERROR_NO_NETWORK);
            return;
        }

        Disposable disposable = apiService.loadUsers()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(new Consumer<Disposable>() {
                    @Override
                    public void accept(Disposable disposable) throws Throwable {
                        isLoading.setValue(true);
                        errorMassage.setValue(null);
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
                        // Ошибки API
                        Log.d(TAG, "API Error: " + throwable.toString());
                        String errorMsg = ErrorHandler.getErrorMessage(throwable);
                        errorMassage.setValue(errorMsg);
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
