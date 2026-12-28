package com.minharotina.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.SpannableString;
import android.text.style.StrikethroughSpan;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;

/** Widget da tela inicial: as tarefas mais importantes, em ordem. */
public class TasksWidget extends AppWidgetProvider {

    static final String ACTION_MED = "com.minharotina.app.TOGGLE_MED";
    static final String ACTION_DONE = "com.minharotina.app.TASK_DONE";

    private static final int[] ROWS = {R.id.row0, R.id.row1, R.id.row2, R.id.row3};
    private static final int[] NUMS = {R.id.num0, R.id.num1, R.id.num2, R.id.num3};
    private static final int[] TEXTS = {R.id.txt0, R.id.txt1, R.id.txt2, R.id.txt3};
    private static final int[] CHECKS = {R.id.chk0, R.id.chk1, R.id.chk2, R.id.chk3};

    /** Tarefas riscadas no widget que o app ainda não aplicou. */
    static JSONArray pending(Context c) {
        try {
            return new JSONArray(Prefs.get(c).getString("donePending", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    static boolean isPending(JSONArray a, String id) {
        for (int i = 0; i < a.length(); i++) {
            if (id.equals(a.optString(i))) {
                return true;
            }
        }
        return false;
    }
    private static final int[] PRIORITY_BG = {R.drawable.badge_p0, R.drawable.badge_p1, R.drawable.badge_p2};
    private static final int[] PRIORITY_TEXT = {0xFFFFFFFF, 0xFFFFFFFF, 0xFF5A2A0C};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        RemoteViews views = build(context);
        for (int id : ids) {
            manager.updateAppWidget(id, views);
        }
    }

    /** Toque na linha "Tomei o remédio hoje?" do widget: marca ou desmarca. */
    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_MED.equals(intent.getAction())) {
            SharedPreferences p = Prefs.get(context);
            String today = LocalDate.now().toString();
            boolean on = !today.equals(p.getString("medDate", ""));
            p.edit()
                    .putString("medDate", on ? today : "")
                    .putString("medPending", today + "|" + (on ? "1" : "0"))
                    .apply();
            updateAll(context);
            return;
        }
        if (ACTION_DONE.equals(intent.getAction())) {
            String id = intent.getStringExtra("id");
            if (id != null && !id.isEmpty()) {
                JSONArray a = pending(context), out = new JSONArray();
                boolean had = false;
                for (int i = 0; i < a.length(); i++) {
                    if (id.equals(a.optString(i))) {
                        had = true;
                    } else {
                        out.put(a.optString(i));
                    }
                }
                if (!had) {
                    out.put(id);
                }
                Prefs.get(context).edit().putString("donePending", out.toString()).apply();
                updateAll(context);
            }
            return;
        }
        super.onReceive(context, intent);
    }

    static void updateAll(Context context) {
        AppWidgetManager m = AppWidgetManager.getInstance(context);
        int[] ids = m.getAppWidgetIds(new ComponentName(context, TasksWidget.class));
        if (ids != null && ids.length > 0) {
            RemoteViews views = build(context);
            for (int id : ids) {
                m.updateAppWidget(id, views);
            }
        }
    }

    static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_tasks);
        JSONArray top = new JSONArray();
        JSONObject med = null;
        int total = 0;
        String json = Prefs.get(c).getString("tasks", null);
        if (json != null) {
            try {
                JSONObject o = new JSONObject(json);
                top = o.getJSONArray("top");
                total = o.optInt("total", top.length());
                med = o.optJSONObject("med");
            } catch (JSONException ignored) {
            }
        }

        JSONArray done = pending(c);
        for (int i = 0; i < ROWS.length; i++) {
            JSONObject t = top.optJSONObject(i);
            if (t != null) {
                String id = t.optString("id", "");
                boolean struck = !id.isEmpty() && isPending(done, id);
                v.setInt(CHECKS[i], "setBackgroundResource", struck ? R.drawable.med_on : R.drawable.med_off);
                v.setTextViewText(CHECKS[i], struck ? "✓" : "");
                v.setViewVisibility(CHECKS[i], id.isEmpty() ? View.GONE : View.VISIBLE);
                if (!id.isEmpty()) {
                    Intent di = new Intent(c, TasksWidget.class);
                    di.setAction(ACTION_DONE);
                    di.putExtra("id", id);
                    v.setOnClickPendingIntent(CHECKS[i], PendingIntent.getBroadcast(c, 40000 + i, di,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
                }
                int p = Math.max(0, Math.min(2, t.optInt("p", 1)));
                v.setViewVisibility(ROWS[i], View.VISIBLE);
                v.setTextViewText(NUMS[i], String.valueOf(i + 1));
                v.setInt(NUMS[i], "setBackgroundResource", PRIORITY_BG[p]);
                v.setTextColor(NUMS[i], PRIORITY_TEXT[p]);
                SpannableString taskText = new SpannableString(t.optString("t"));
                if (struck) {
                    taskText.setSpan(new StrikethroughSpan(), 0, taskText.length(), 0);
                }
                v.setTextViewText(TEXTS[i], taskText);
            } else {
                v.setViewVisibility(ROWS[i], View.GONE);
            }
        }

        boolean showMed = med == null || med.optBoolean("show", true);
        boolean medOn = LocalDate.now().toString().equals(Prefs.get(c).getString("medDate", ""));
        v.setViewVisibility(R.id.medRow, showMed ? View.VISIBLE : View.GONE);
        v.setInt(R.id.medBox, "setBackgroundResource", medOn ? R.drawable.med_on : R.drawable.med_off);
        v.setTextViewText(R.id.medBox, medOn ? "✓" : "");
        SpannableString medText = new SpannableString(c.getString(R.string.widget_med));
        if (medOn) {
            medText.setSpan(new StrikethroughSpan(), 0, medText.length(), 0);
        }
        v.setTextViewText(R.id.medTxt, medText);
        Intent toggle = new Intent(c, TasksWidget.class);
        toggle.setAction(ACTION_MED);
        v.setOnClickPendingIntent(R.id.medRow, PendingIntent.getBroadcast(c, 30000, toggle,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        boolean empty = top.length() == 0;
        v.setViewVisibility(R.id.empty, empty ? View.VISIBLE : View.GONE);
        int more = total - top.length();
        v.setViewVisibility(R.id.more, more > 0 ? View.VISIBLE : View.GONE);
        v.setTextViewText(R.id.more, "+ " + more + (more == 1 ? " tarefa na fila" : " tarefas na fila"));

        Intent open = new Intent(c, MainActivity.class);
        open.putExtra("view", "tarefas");
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 20000, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.root, pi);
        return v;
    }
}
