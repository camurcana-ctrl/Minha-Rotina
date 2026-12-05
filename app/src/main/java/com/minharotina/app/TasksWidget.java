package com.minharotina.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Widget da tela inicial: as tarefas mais importantes, em ordem. */
public class TasksWidget extends AppWidgetProvider {

    private static final int[] ROWS = {R.id.row0, R.id.row1, R.id.row2, R.id.row3};
    private static final int[] NUMS = {R.id.num0, R.id.num1, R.id.num2, R.id.num3};
    private static final int[] TEXTS = {R.id.txt0, R.id.txt1, R.id.txt2, R.id.txt3};
    private static final int[] PRIORITY_BG = {R.drawable.badge_p0, R.drawable.badge_p1, R.drawable.badge_p2};
    private static final int[] PRIORITY_TEXT = {0xFFFFFFFF, 0xFFFFFFFF, 0xFF5A2A0C};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        RemoteViews views = build(context);
        for (int id : ids) {
            manager.updateAppWidget(id, views);
        }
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
        int total = 0;
        String json = Prefs.get(c).getString("tasks", null);
        if (json != null) {
            try {
                JSONObject o = new JSONObject(json);
                top = o.getJSONArray("top");
                total = o.optInt("total", top.length());
            } catch (JSONException ignored) {
            }
        }

        for (int i = 0; i < ROWS.length; i++) {
            JSONObject t = top.optJSONObject(i);
            if (t != null) {
                int p = Math.max(0, Math.min(2, t.optInt("p", 1)));
                v.setViewVisibility(ROWS[i], View.VISIBLE);
                v.setTextViewText(NUMS[i], String.valueOf(i + 1));
                v.setInt(NUMS[i], "setBackgroundResource", PRIORITY_BG[p]);
                v.setTextColor(NUMS[i], PRIORITY_TEXT[p]);
                v.setTextViewText(TEXTS[i], t.optString("t"));
            } else {
                v.setViewVisibility(ROWS[i], View.GONE);
            }
        }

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
