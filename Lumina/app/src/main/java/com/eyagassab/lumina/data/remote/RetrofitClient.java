package com.eyagassab.lumina.data.remote;

import com.eyagassab.lumina.BuildConfig;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    // Configurable via -PLUMINA_BASE_URL=... (defaults to 10.0.2.2 for Android emulator -> host localhost)
    private static final String BASE_URL = BuildConfig.API_BASE_URL;

    private static volatile LuminaApiService instance;

    private RetrofitClient() {
        // Empêche l'instanciation directe
    }

    public static LuminaApiService getApiService() {
        if (instance == null) {
            synchronized (RetrofitClient.class) {
                if (instance == null) {
                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                    instance = retrofit.create(LuminaApiService.class);
                }
            }
        }
        return instance;
    }
}