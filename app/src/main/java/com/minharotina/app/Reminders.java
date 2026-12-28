package com.minharotina.app;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Agenda e mostra os lembretes (entregas e "Como foi hoje?"). */
final class Reminders {

    // O Android não deixa trocar o som de um canal já criado: por isso o canal novo tem outro nome.
    static final String CHANNEL = "lembretes_marimba";
    private static final int MAX = 300;

    private Reminders() {
    }

    static void ensureChannel(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null) {
            return;
        }
        if (nm.getNotificationChannel("lembretes") != null) {
            nm.deleteNotificationChannel("lembretes");
        }
        if (nm.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Lembretes", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Remédio, entregas e lembrete diário");
            android.net.Uri sound = android.net.Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.lembrete_marimba);
            android.media.AudioAttributes attrs = new android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            ch.setSound(sound, attrs);
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }
    }

    /** Cancela os lembretes antigos e agenda a nova lista. */
    static void schedule(Context c, String json) {
        SharedPreferences p = Prefs.get(c);
        AlarmManager am = c.getSystemService(AlarmManager.class);
        if (am == null) {
            return;
        }
        int old = p.getInt("alarmCount", 0);
        for (int i = 0; i < old; i++) {
            am.cancel(pending(c, i, null, null, null));
        }
        int n = 0;
        long now = System.currentTimeMillis();
        try {
            JSONArray a = new JSONArray(json);
            for (int i = 0; i < a.length() && n < MAX; i++) {
                JSONObject o = a.getJSONObject(i);
                long at = o.getLong("at");
                if (at <= now) {
                    continue;
                }
                PendingIntent pi = pending(c, n, o.optString("title"), o.optString("text"), o.optString("view", "tarefas"));
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                n++;
            }
        } catch (JSONException ignored) {
        }
        p.edit().putInt("alarmCount", n).putString("reminders", json).apply();
    }

    static PendingIntent pending(Context c, int code, String title, String text, String view) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.setAction("com.minharotina.app.REMINDER");
        if (title != null) {
            i.putExtra("id", code);
            i.putExtra("title", title);
            i.putExtra("text", text);
            i.putExtra("view", view);
        }
        return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void show(Context c, int id, String title, String text, String view) {
        if (title == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 33
                && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        ensureChannel(c);
        Intent open = new Intent(c, MainActivity.class);
        open.putExtra("view", view == null ? "tarefas" : view);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 10000 + id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_notify)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setColor(0xFF9C186B)
                .setContentIntent(pi)
                .setAutoCancel(true);

        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm != null) {
            nm.notify(id, b.build());
        }
    }
}
