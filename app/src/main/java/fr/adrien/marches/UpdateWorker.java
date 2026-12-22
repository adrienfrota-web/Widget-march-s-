package fr.adrien.marches;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.work.Worker;
import androidx.work.WorkerParameters;

/** Loads the three prices in the background, saves them, and redraws the widgets. */
public class UpdateWorker extends Worker {

    static final String[] SYMBOLS = {"BTC-EUR", "^GSPC", "OUST"};

    public UpdateWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        SharedPreferences.Editor e = ctx.getSharedPreferences(MarketsWidget.PREFS, Context.MODE_PRIVATE).edit();
        int ok = 0;
        for (int i = 0; i < SYMBOLS.length; i++) {
            String s = SYMBOLS[i];
            try {
                Quotes.Quote q = Quotes.fetch(s, i < 2); // 6 months and ATH for Bitcoin and S&P 500 only
                e.putString(s + ".now", Double.toString(q.now));
                e.putString(s + ".prev", Double.toString(q.prev));
                if (q.six > 0) e.putString(s + ".six", Double.toString(q.six));
                if (q.ath > 0) e.putString(s + ".ath", Double.toString(q.ath));
                ok++;
            } catch (Exception ignored) {
                // keep the last values on screen
            }
        }
        if (ok > 0) e.putLong("at", System.currentTimeMillis());
        e.apply();
        MarketsWidget.redrawAll(ctx);
        return ok > 0 ? Result.success() : Result.retry();
    }
}
