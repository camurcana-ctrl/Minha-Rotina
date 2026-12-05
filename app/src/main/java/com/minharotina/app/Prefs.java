package com.minharotina.app;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    private Prefs() {
    }

    static SharedPreferences get(Context c) {
        return c.getSharedPreferences("rotina", Context.MODE_PRIVATE);
    }
}
