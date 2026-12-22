package fr.adrien.marches;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Arrays;

/** Prices from Yahoo Finance's public chart endpoint (no key). */
final class Quotes {

    static final class Quote {
        double now;   // last price
        double prev;  // previous daily close
        double six;   // weekly close 6 months ago
        double ath;   // all-time high (highest monthly high, or now if higher)
    }

    private Quotes() {}

    private static JSONObject chart(String sym, String range, String interval) throws Exception {
        String url = "https://query1.finance.yahoo.com/v8/finance/chart/"
                + URLEncoder.encode(sym, "UTF-8") + "?range=" + range + "&interval=" + interval;
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) MesMarches/1.0");
        try {
            int code = c.getResponseCode();
            if (code != 200) throw new IOException("HTTP " + code);
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
            }
            return new JSONObject(sb.toString()).getJSONObject("chart").getJSONArray("result").getJSONObject(0);
        } finally {
            c.disconnect();
        }
    }

    private static double[] values(JSONObject res, String key) throws Exception {
        JSONArray a = res.getJSONObject("indicators").getJSONArray("quote").getJSONObject(0).optJSONArray(key);
        if (a == null) return new double[0];
        double[] tmp = new double[a.length()];
        int n = 0;
        for (int i = 0; i < a.length(); i++) {
            if (a.isNull(i)) continue;
            double v = a.optDouble(i, 0);
            if (v > 0) tmp[n++] = v;
        }
        return Arrays.copyOf(tmp, n);
    }

    static Quote fetch(String sym, boolean deep) throws Exception {
        JSONObject day = chart(sym, "1mo", "1d");
        double[] closes = values(day, "close");
        Quote q = new Quote();
        q.now = day.getJSONObject("meta").optDouble("regularMarketPrice", 0);
        if (!(q.now > 0) || closes.length < 2) throw new IOException("no price for " + sym);
        q.prev = closes[closes.length - 2];
        if (deep) {
            try {
                double[] weeks = values(chart(sym, "6mo", "1wk"), "close");
                if (weeks.length > 1) q.six = weeks[0];
            } catch (Exception ignored) { }
            try {
                double[] highs = values(chart(sym, "max", "1mo"), "high");
                double m = q.now;
                for (double v : highs) m = Math.max(m, v);
                q.ath = m;
            } catch (Exception ignored) { }
        }
        return q;
    }
}
