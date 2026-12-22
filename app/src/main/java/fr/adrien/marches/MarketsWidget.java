package fr.adrien.marches;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** The home screen widget: Bitcoin (EUR), S&P 500 and Ouster (USD). Tap it to refresh. */
public class MarketsWidget extends AppWidgetProvider {

    static final String PREFS = "quotes";
    static final String ACTION_REFRESH = "fr.adrien.marches.REFRESH";
    private static final long STALE_MS = 10 * 60 * 1000L;

    @Override
    public void onUpdate(Context ctx, AppWidgetManager manager, int[] ids) {
        redraw(ctx, manager, ids);
        schedule(ctx);
        long at = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong("at", 0);
        if (System.currentTimeMillis() - at > STALE_MS) refreshNow(ctx);
    }

    @Override
    public void onEnabled(Context ctx) {
        schedule(ctx);
        refreshNow(ctx);
    }

    @Override
    public void onDisabled(Context ctx) {
        WorkManager.getInstance(ctx).cancelUniqueWork("periodic");
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) refreshNow(ctx);
    }

    private static Constraints online() {
        return new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
    }

    /** Every 15 minutes, the shortest period Android allows. */
    static void schedule(Context ctx) {
        PeriodicWorkRequest r = new PeriodicWorkRequest.Builder(UpdateWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(online())
                .build();
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork("periodic", ExistingPeriodicWorkPolicy.KEEP, r);
    }

    static void refreshNow(Context ctx) {
        OneTimeWorkRequest r = new OneTimeWorkRequest.Builder(UpdateWorker.class)
                .setConstraints(online())
                .build();
        WorkManager.getInstance(ctx).enqueueUniqueWork("now", ExistingWorkPolicy.REPLACE, r);
    }

    static void redrawAll(Context ctx) {
        AppWidgetManager m = AppWidgetManager.getInstance(ctx);
        int[] ids = m.getAppWidgetIds(new ComponentName(ctx, MarketsWidget.class));
        redraw(ctx, m, ids);
    }

    static void redraw(Context ctx, AppWidgetManager manager, int[] ids) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_markets);

        v.setTextViewText(R.id.btc_price, money(get(p, "BTC-EUR.now"), "€"));
        v.setTextViewText(R.id.btc_six, pct(get(p, "BTC-EUR.now"), get(p, "BTC-EUR.six")));
        v.setTextViewText(R.id.btc_ath, money(get(p, "BTC-EUR.ath"), "€"));

        v.setTextViewText(R.id.spx_price, money(get(p, "^GSPC.now"), "$"));
        v.setTextViewText(R.id.spx_six, pct(get(p, "^GSPC.now"), get(p, "^GSPC.six")));
        v.setTextViewText(R.id.spx_ath, money(get(p, "^GSPC.ath"), "$"));

        v.setTextViewText(R.id.oust, "Ouster " + money(get(p, "OUST.now"), "$"));

        Intent i = new Intent(ctx, MarketsWidget.class).setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.root, pi);

        for (int id : ids) manager.updateAppWidget(id, v);
    }

    private static double get(SharedPreferences p, String key) {
        try {
            return Double.parseDouble(p.getString(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** 41 852 €, 6 974 $: no decimals, the currency after. */
    private static String money(double v, String cur) {
        if (!(v > 0)) return "–";
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.FRANCE);
        return nf.format(Math.round(v)) + " " + cur;
    }

    /** +8,8 % */
    private static String pct(double now, double then) {
        if (!(now > 0) || !(then > 0)) return "";
        return String.format(Locale.FRANCE, "%+.1f %%", (now / then - 1) * 100);
    }
}
