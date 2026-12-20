package br.com.meufinanceiro;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private WebView webView;
    private boolean quickExpense;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("financeiro", MODE_PRIVATE);
        quickExpense = getIntent().getBooleanExtra("quick_leisure_expense", false);
        webView = new WebView(this);
        webView.setBackgroundColor(0xFF0B1020);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.addJavascriptInterface(new FinanceBridge(), "Android");
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                if (quickExpense) {
                    quickExpense = false;
                    view.evaluateJavascript("setTimeout(function(){openTransaction('leisure')},350)", null);
                }
            }
        });
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    private JSONObject initialData() {
        String saved = prefs.getString("app_data", null);
        try { if (saved != null) return new JSONObject(saved); } catch(Exception ignored) {}
        JSONObject data = new JSONObject();
        try {
            double gross = getDouble("gross_salary", 0);
            double budget = getDouble("monthly_leisure", 400);
            double balance = getDouble("leisure_balance", budget);
            JSONArray tx = new JSONArray();
            double oldIncome = getDouble("income", 0);
            double oldExpenses = getDouble("expenses", 0);
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            if (oldIncome > 0) tx.put(new JSONObject().put("id", System.currentTimeMillis()).put("kind","income").put("desc","Receitas anteriores").put("category","Importado").put("amount",oldIncome).put("date",today));
            if (oldExpenses > 0) tx.put(new JSONObject().put("id", System.currentTimeMillis()+1).put("kind","expense").put("desc","Despesas anteriores").put("category","Importado").put("amount",oldExpenses).put("date",today));
            data.put("grossSalary",gross);
            data.put("deductions",0);
            data.put("leisureBudget",budget);
            data.put("leisureBalance",balance);
            data.put("payday",prefs.getInt("payday",5));
            data.put("period",new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date()));
            data.put("transactions",tx);
            data.put("bills",new JSONArray());
            data.put("cards",new JSONArray());
        } catch(Exception ignored) {}
        return data;
    }

    private double getDouble(String key, double fallback) {
        return Double.longBitsToDouble(prefs.getLong(key, Double.doubleToLongBits(fallback)));
    }

    private class FinanceBridge {
        @JavascriptInterface public String getData() { return initialData().toString(); }
        @JavascriptInterface public boolean isQuickExpense() { return quickExpense; }
        @JavascriptInterface public void saveData(String json) {
            try {
                JSONObject data = new JSONObject(json);
                double budget = data.optDouble("leisureBudget",400);
                double balance = data.optDouble("leisureBalance",budget);
                prefs.edit()
                    .putString("app_data",data.toString())
                    .putLong("gross_salary",Double.doubleToLongBits(data.optDouble("grossSalary",0)))
                    .putLong("monthly_leisure",Double.doubleToLongBits(budget))
                    .putLong("leisure_balance",Double.doubleToLongBits(balance))
                    .putInt("payday",data.optInt("payday",5))
                    .apply();
                LeisureWidgetProvider.refresh(MainActivity.this);
            } catch(Exception ignored) {}
        }
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}