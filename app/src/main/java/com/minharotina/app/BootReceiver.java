package com.minharotina.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Depois que o celular reinicia, agenda os lembretes de novo. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            String json = Prefs.get(context).getString("reminders", "[]");
            Reminders.schedule(context, json);
            TasksWidget.updateAll(context);
        }
    }
}
