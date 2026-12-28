package com.minharotina.app;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Ponte entre a página (JavaScript) e o Android: widget, notificações e atualizações. */
public class Bridge {

    private final Context ctx;
    private final WebView web;

    Bridge(Context context, WebView webView) {
        ctx = context.getApplicationContext();
        web = webView;
    }

    /** Recebe {"top":[{"t":"...","p":0}],"total":5} e atualiza o widget. */
    @JavascriptInterface
    public void syncTasks(String json) {
        android.content.SharedPreferences.Editor e = Prefs.get(ctx).edit().putString("tasks", json);
        try {
            JSONObject med = new JSONObject(json).optJSONObject("med");
            String today = java.time.LocalDate.now().toString();
            if (med != null && today.equals(med.optString("date"))) {
                e.putString("medDate", med.optBoolean("done") ? today : "");
            }
        } catch (Exception ignored) {
        }
        e.apply();
        TasksWidget.updateAll(ctx);
    }

    /** Recebe a lista completa de lembretes futuros e agenda todos. */
    @JavascriptInterface
    public void scheduleReminders(String json) {
        Reminders.schedule(ctx, json);
    }

    /** Devolve (e apaga) o que foi marcado pelo widget, como "aaaa-mm-dd|1". */
    @JavascriptInterface
    public String takeMedChange() {
        android.content.SharedPreferences p = Prefs.get(ctx);
        String v = p.getString("medPending", "");
        p.edit().remove("medPending").apply();
        return v;
    }

    /** Devolve (e apaga) as tarefas riscadas no widget, como lista JSON de ids. */
    @JavascriptInterface
    public String takeDoneChanges() {
        android.content.SharedPreferences p = Prefs.get(ctx);
        String v = p.getString("donePending", "[]");
        p.edit().remove("donePending").apply();
        return v;
    }

    /** Pinta a barra de status com o fundo do app; light = ícones escuros (fundo claro). */
    @JavascriptInterface
    public void setBarColor(String hex, boolean light) {
        try {
            final int color = android.graphics.Color.parseColor(hex);
            web.post(() -> {
                android.content.Context x = web.getContext();
                if (!(x instanceof android.app.Activity)) {
                    return;
                }
                android.view.Window w = ((android.app.Activity) x).getWindow();
                w.setStatusBarColor(color);
                if (Build.VERSION.SDK_INT >= 30) {
                    android.view.WindowInsetsController c = w.getInsetsController();
                    if (c != null) {
                        int flag = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                        c.setSystemBarsAppearance(light ? flag : 0, flag);
                    }
                } else {
                    android.view.View d = w.getDecorView();
                    int f = d.getSystemUiVisibility();
                    d.setSystemUiVisibility(light ? (f | android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
                            : (f & ~android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR));
                }
            });
        } catch (Exception ignored) {
        }
    }

    /** Troca o ícone do app no celular para o do tema escolhido (les, trans, bi, cat). */
    @JavascriptInterface
    public boolean setAppIcon(String key) {
        String[] keys = {"les", "trans", "bi", "cat"};
        String[] names = {"IconLes", "IconTrans", "IconBi", "IconCat"};
        int target = -1;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(key)) {
                target = i;
            }
        }
        android.content.SharedPreferences p = Prefs.get(ctx);
        if (target < 0 || key.equals(p.getString("icon", "les"))) {
            return false;
        }
        android.content.pm.PackageManager pm = ctx.getPackageManager();
        String pkg = ctx.getPackageName();
        pm.setComponentEnabledSetting(new android.content.ComponentName(pkg, pkg + "." + names[target]),
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                android.content.pm.PackageManager.DONT_KILL_APP);
        for (int i = 0; i < names.length; i++) {
            if (i != target) {
                pm.setComponentEnabledSetting(new android.content.ComponentName(pkg, pkg + "." + names[i]),
                        android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        android.content.pm.PackageManager.DONT_KILL_APP);
            }
        }
        p.edit().putString("icon", key).apply();
        return true;
    }

    /** Mostra uma notificação imediata (ex.: 90 dias de hábito). */
    @JavascriptInterface
    public void notifyNow(String title, String text) {
        Reminders.show(ctx, 9999, title, text, "tarefas");
    }

    @JavascriptInterface
    public int versionCode() {
        try {
            PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28 ? (int) pi.getLongVersionCode() : pi.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    @JavascriptInterface
    public String versionName() {
        try {
            return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    /** Pergunta ao GitHub se existe versão mais nova. Se existir, avisa a página. */
    @JavascriptInterface
    public void checkUpdate() {
        final String repo = ctx.getString(R.string.update_repo);
        if (repo.isEmpty()) {
            return;
        }
        new Thread(() -> {
            try {
                URL u = new URL("https://api.github.com/repos/" + repo + "/releases/latest");
                HttpURLConnection con = (HttpURLConnection) u.openConnection();
                con.setRequestProperty("Accept", "application/vnd.github+json");
                con.setConnectTimeout(8000);
                con.setReadTimeout(8000);
                if (con.getResponseCode() != 200) {
                    return;
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        sb.append(line);
                    }
                }
                JSONObject o = new JSONObject(sb.toString());
                String tag = o.optString("tag_name", "").replaceAll("[^0-9]", "");
                if (tag.isEmpty() || tag.length() > 9) {
                    return;
                }
                int latest = Integer.parseInt(tag);
                if (latest <= versionCode()) {
                    return;
                }
                String url = o.optString("html_url", "");
                JSONArray assets = o.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.optJSONObject(i);
                        if (a != null && a.optString("name").endsWith(".apk")) {
                            url = a.optString("browser_download_url", url);
                            break;
                        }
                    }
                }
                final String js = "window.onUpdate&&window.onUpdate(" + latest + "," + JSONObject.quote(url) + ")";
                web.post(() -> web.evaluateJavascript(js, null));
            } catch (Exception ignored) {
            }
        }).start();
    }

    /** Abre um link https no navegador (usado para baixar a versão nova). */
    @JavascriptInterface
    public void openUrl(String url) {
        if (url == null || !url.startsWith("https://")) {
            return;
        }
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            ctx.startActivity(i);
        } catch (Exception ignored) {
        }
    }
}
