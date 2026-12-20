package br.com.meufinanceiro;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import java.text.NumberFormat;
import java.util.Locale;

public class LeisureWidgetProvider extends AppWidgetProvider {
    public static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, LeisureWidgetProvider.class));
        for (int id : ids) update(context, manager, id);
    }

    private static void update(Context context, AppWidgetManager manager, int id) {
        SharedPreferences p = context.getSharedPreferences("financeiro", Context.MODE_PRIVATE);
        double balance = Double.longBitsToDouble(p.getLong("leisure_balance", Double.doubleToLongBits(400.0)));\n        double budget = Double.longBitsToDouble(p.getLong("monthly_leisure", Double.doubleToLongBits(400.0)));
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.leisure_widget);
        views.setTextViewText(R.id.widget_balance, NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(balance));
        int color = balance <= 0 ? 0xFFFF5252 : (balance <= budget * 0.20 ? 0xFFFFB74D : 0xFFFFFFFF);
        views.setTextColor(R.id.widget_balance, color);
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra("quick_leisure_expense", true);
        PendingIntent pi = PendingIntent.getActivity(context, 11, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_action, pi);
        views.setOnClickPendingIntent(R.id.widget_root, pi);
        manager.updateAppWidget(id, views);
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) update(context, manager, id);
    }
}