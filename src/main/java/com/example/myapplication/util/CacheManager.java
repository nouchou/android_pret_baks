package com.example.myapplication.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.myapplication.model.Loan;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CacheManager {
    private static final String PREF_NAME = "loan_cache";
    private static final String KEY_LOANS = "cached_loans";
    private static final String KEY_TIMESTAMP = "cache_timestamp";
    private static final long CACHE_EXPIRATION = 30 * 60 * 1000; // 30 minutes

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public CacheManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void cacheLoans(List<Loan> loans) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String loansJson = gson.toJson(loans);
        editor.putString(KEY_LOANS, loansJson);
        editor.putLong(KEY_TIMESTAMP, System.currentTimeMillis());
        editor.apply();
    }

    public List<Loan> getCachedLoans() {
        String loansJson = sharedPreferences.getString(KEY_LOANS, null);
        if (loansJson != null) {
            Type type = new com.google.gson.reflect.TypeToken<ArrayList<Loan>>(){}.getType();
            return gson.fromJson(loansJson, type);
        }
        return null;
    }

    public boolean isCacheValid() {
        long timestamp = sharedPreferences.getLong(KEY_TIMESTAMP, 0);
        return System.currentTimeMillis() - timestamp < CACHE_EXPIRATION;
    }

    public void clearCache() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}