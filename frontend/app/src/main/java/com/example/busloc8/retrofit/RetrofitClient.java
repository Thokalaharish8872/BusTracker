package com.example.busloc8.retrofit;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.busloc8.api.ApiService;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // Default to Emulator (10.0.2.2) or LAN IP (192.168.156.202)
    public static final String DEFAULT_BASE_URL = "http://10.0.2.2:8080/";
    public static final String LAN_BASE_URL = "http://192.168.111.202:8080/";

    private static String currentBaseUrl = DEFAULT_BASE_URL;
    private static Retrofit retrofit;

    public static void setBaseUrl(String newUrl) {
        if (newUrl != null && !newUrl.isEmpty()) {
            if (!newUrl.endsWith("/")) {
                newUrl += "/";
            }
            currentBaseUrl = newUrl;
            retrofit = null; // Recreate Retrofit with new URL
        }
    }

    public static String getBaseUrl() {
        return currentBaseUrl;
    }

    public static ApiService getApi() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(currentBaseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }

    public static ApiService getApi(Context context) {
        if (context != null) {
            SharedPreferences sp = context.getSharedPreferences("NetworkSettings", Context.MODE_PRIVATE);
            String savedUrl = sp.getString("BASE_URL", null);
            if (savedUrl != null && !savedUrl.equals(currentBaseUrl)) {
                setBaseUrl(savedUrl);
            }
        }
        return getApi();
    }
}
