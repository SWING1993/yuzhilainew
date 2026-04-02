package com.sharker.http;


import com.sharker.BuildConfig;
import com.sharker.app.App;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import timber.log.Timber;

public class RetrofitFactory {
    private static ApiService apiService;

    public static RetrofitFactory getInstance() {
        return SingleHolder.INSTANCE;
    }

    private static class SingleHolder {
        private static final RetrofitFactory INSTANCE = new RetrofitFactory();
    }

    private RetrofitFactory() {
        HttpLoggingInterceptor.Logger logger = message -> Timber.tag("OKHTTP").d(message);
        HttpLoggingInterceptor.Level level = HttpLoggingInterceptor.Level.NONE;
        if (BuildConfig.DEBUG) {
            level = HttpLoggingInterceptor.Level.BODY;
        }
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(logger);
        loggingInterceptor.setLevel(level);

        OkHttpClient client = new OkHttpClient.Builder()
                .authenticator(new TokenAuthenticator(App.getInstance()))
                .addNetworkInterceptor(loggingInterceptor)
                .addInterceptor(new HeaderInterceptor())
                .addInterceptor(new TokenInterceptor(App.getInstance()))
                .readTimeout(20, TimeUnit.SECONDS)
                .connectTimeout(20, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.base_url)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(client)
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    public ApiService getApiService() {
        return apiService;
    }

}
