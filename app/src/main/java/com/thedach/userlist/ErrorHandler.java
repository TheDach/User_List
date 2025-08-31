package com.thedach.userlist;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

public class ErrorHandler {

    private final static String TAG = "ErrorHandler";

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false;
        }

        Network network = connectivityManager.getActiveNetwork();
        if (network == null) {
            return false;
        }

        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        return capabilities != null;
    }

    public static String getErrorMessage(Throwable throwable) {
        if (throwable instanceof UnknownHostException) {
            return "Нет подключения к интернету";
        } else if (throwable instanceof SocketTimeoutException) {
            return "Таймаут соединения";
        } else if (throwable instanceof IOException) {
            return "Ошибка сети";
        } else {
            return "Неизвестная ошибка";
        }
    }
}
