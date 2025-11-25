package com.example.brady_sean_s2223577;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.os.Handler;
import android.os.Looper;

public class MainActivity extends AppCompatActivity {

    private TextView usdRate, eurRate, jpyRate, timestampView;
    private Button startButton, viewListButton;
    private LinearLayout strongListLayout, weakListLayout;
    private ExecutorService executorService;
    private Handler uiHandler;
    private Handler autoHandler = new Handler();

    private ArrayList<CurrencyItem> currencyList = new ArrayList<>();
    private final String urlSource = "https://www.fx-exchange.com/gbp/rss.xml";

    // auto update interval
    private final int AUTO_UPDATE_INTERVAL = 30 * 1000; // 30 secs rn

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        executorService = Executors.newSingleThreadExecutor();
        uiHandler = new Handler(Looper.getMainLooper());

        usdRate = findViewById(R.id.usdRate);
        eurRate = findViewById(R.id.eurRate);
        jpyRate = findViewById(R.id.jpyRate);
        timestampView = findViewById(R.id.timestampView);

        startButton = findViewById(R.id.startButton);
        viewListButton = findViewById(R.id.viewListButton);
        strongListLayout = findViewById(R.id.strongListLayout);
        weakListLayout = findViewById(R.id.weakListLayout);

        viewListButton.setEnabled(false);

        viewListButton.setOnClickListener(v -> {
            CurrencyHolder.list = currencyList;
            startActivity(new Intent(MainActivity.this, CurrencyListActivity.class));
        });

        startButton.setOnClickListener(v -> startProgress());

        // offline check
        if (!hasInternet()) {
            showOfflineUI();
        }

        startProgress();
        autoHandler.postDelayed(autoUpdateTask, AUTO_UPDATE_INTERVAL);
    }


    // internet check
    private boolean hasInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo net = cm.getActiveNetworkInfo();
        return net != null && net.isConnected();
    }


    // offline UI
    private void showOfflineUI() {
        timestampView.setText("NO INTERNET CONNECTION");
        usdRate.setText("USD: --");
        eurRate.setText("EUR: --");
        jpyRate.setText("JPY: --");
        viewListButton.setEnabled(false);
        strongListLayout.removeAllViews();
        weakListLayout.removeAllViews();
    }


    // start download and parse
    private void startProgress() {

        if (!hasInternet()) {
            uiHandler.post(() -> {
                showOfflineUI();
                Toast.makeText(MainActivity.this, "No internet connection", Toast.LENGTH_SHORT).show();
            });
            return;
        }

        executorService.execute(new Task(urlSource));
    }


    // auto update
    private final Runnable autoUpdateTask = new Runnable() {
        @Override
        public void run() {
            Log.d("AUTO", "Auto-update triggered");
            startProgress();
            autoHandler.postDelayed(this, AUTO_UPDATE_INTERVAL);
        }
    };

    private class Task implements Runnable {

        private String url;

        public Task(String url) {
            this.url = url;
        }

        @Override
        public void run() {

            String xml = "";

            try {
                URL u = new URL(url);
                URLConnection conn = u.openConnection();
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));

                String line;
                while ((line = reader.readLine()) != null) xml += line;
                reader.close();

            } catch (Exception e) {
                Log.e("DOWNLOAD", "Download failed: " + e);
            }

            if (xml == null || xml.isEmpty()) {
                uiHandler.post(() -> {
                    timestampView.setText("Unable to load data.");
                    showOfflineUI();
                });
                return;
            }

            int start = xml.indexOf("<?");
            int end = xml.indexOf("</rss>");
            if (start == -1 || end == -1) {
                uiHandler.post(() -> Toast.makeText(MainActivity.this, "Invalid XML format", Toast.LENGTH_LONG).show());
                return;
            }

            xml = xml.substring(start, end + 6);

            ArrayList<CurrencyItem> list = new ArrayList<>();

            try {
                XmlPullParserFactory f = XmlPullParserFactory.newInstance();
                f.setNamespaceAware(true);
                XmlPullParser xpp = f.newPullParser();
                xpp.setInput(new StringReader(xml));

                CurrencyItem item = null;
                String tag = "";
                int event = xpp.getEventType();

                while (event != XmlPullParser.END_DOCUMENT) {

                    if (event == XmlPullParser.START_TAG) {
                        tag = xpp.getName();
                        if (tag.equalsIgnoreCase("item")) item = new CurrencyItem();
                    }
                    else if (event == XmlPullParser.TEXT) {

                        if (item != null) {
                            String t = xpp.getText().trim();

                            switch (tag) {
                                case "title":
                                    item.setTitle(t);
                                    try {
                                        int slash = t.indexOf("/") + 1;
                                        int bracket = t.indexOf("(", slash);
                                        item.setCurrencyName(t.substring(slash, bracket).trim());
                                    } catch (Exception ignored) {}
                                    break;

                                case "link":
                                    item.setLink(t);
                                    try {
                                        int slash = t.lastIndexOf("/") + 1;
                                        int dot = t.indexOf(".html");
                                        item.setCurrencyCode(t.substring(slash, dot).toUpperCase());
                                    } catch (Exception ignored) {}
                                    break;

                                case "description":
                                    item.setDescription(t);
                                    try {
                                        String rate = t.substring(t.indexOf("=") + 1).trim().split(" ")[0];
                                        item.setRateToGBP(Float.parseFloat(rate));
                                    } catch (Exception ignored) {}
                                    break;

                                case "pubDate":
                                    item.setPubDate(t);
                                    break;
                            }
                        }
                    }
                    else if (event == XmlPullParser.END_TAG) {
                        if (xpp.getName().equalsIgnoreCase("item") && item != null) {
                            list.add(item);
                            item = null;
                        }
                    }

                    event = xpp.next();
                }

            } catch (Exception e) {
                Log.e("PARSER", "Parsing error: " + e);
            }

            list.removeIf(ci -> "BTC".equalsIgnoreCase(ci.getCurrencyCode()));

            if (list.isEmpty()) {
                uiHandler.post(() -> showOfflineUI());
                return;
            }

            currencyList = list;

            CurrencyItem usd = null, eur = null, jpy = null;

            for (CurrencyItem ci : list) {
                if (ci.getCurrencyCode().equals("USD")) usd = ci;
                if (ci.getCurrencyCode().equals("EUR")) eur = ci;
                if (ci.getCurrencyCode().equals("JPY")) jpy = ci;
            }

            List<CurrencyItem> sorted = new ArrayList<>(list);
            Collections.sort(sorted, Comparator.comparing(CurrencyItem::getRateToGBP));

            List<CurrencyItem> strongest = sorted.subList(0, Math.min(5, sorted.size()));
            List<CurrencyItem> weakest = sorted.subList(
                    Math.max(sorted.size() - 5, 0), sorted.size()
            );

            CurrencyItem fUsd = usd;
            CurrencyItem fEur = eur;
            CurrencyItem fJpy = jpy;

            uiHandler.post(() -> {

                timestampView.setText("Rates accurate as of: " + list.get(0).getPubDate());

                usdRate.setText(fUsd != null ? "USD: " + fUsd.getRateToGBP() : "USD: --");
                eurRate.setText(fEur != null ? "EUR: " + fEur.getRateToGBP() : "EUR: --");
                jpyRate.setText(fJpy != null ? "JPY: " + fJpy.getRateToGBP() : "JPY: --");

                viewListButton.setEnabled(true);

                updateTopLists(strongest, weakest);
            });
        }
    }


    // update strongest/weakest
    private void updateTopLists(List<CurrencyItem> strongest, List<CurrencyItem> weakest) {
        strongListLayout.removeAllViews();
        weakListLayout.removeAllViews();
        addItemsToLayout(strongListLayout, strongest, true);
        addItemsToLayout(weakListLayout, weakest, false);
    }


    private void addItemsToLayout(LinearLayout layout, List<CurrencyItem> list, boolean strongest) {

        for (CurrencyItem item : list) {

            TextView tv = new TextView(this);
            tv.setText(String.format("%s : %.4f", item.getCurrencyCode(), item.getRateToGBP()));
            tv.setTextSize(16f);
            tv.setPadding(16, 12, 16, 12);

            if (strongest) {
                tv.setBackgroundColor(0xFF2D9B2B);
                tv.setTextColor(0xFFFFFFFF);
            } else {
                tv.setBackgroundColor(0xFFD40000);
                tv.setTextColor(0xFFFFFFFF);
            }

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
            params.setMargins(0, 6, 0, 6);
            tv.setLayoutParams(params);

            layout.addView(tv);
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        autoHandler.removeCallbacks(autoUpdateTask);
        executorService.shutdownNow();
    }
}
