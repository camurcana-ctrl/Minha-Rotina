package com.minharotina.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if ("saude".equals(intent.getStringExtra("view"))
                && java.time.LocalDate.now().toString().equals(Prefs.get(context).getString("medDate", ""))) {
            return;
        }
        Reminders.show(context,
                intent.getIntExtra("id", 0),
                intent.getStringExtra("title"),
                intent.getStringExtra("text"),
                intent.getStringExtra("view"));
    }
}
