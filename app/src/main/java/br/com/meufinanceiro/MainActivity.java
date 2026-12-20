package br.com.meufinanceiro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.SharedPreferences;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView leisureView, totalView;
    private double leisure, income, expenses;

    private String money(double v) {
        return NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(v);
    }
    private void load() {
        leisure = Double.longBitsToDouble(prefs.getLong("leisure_balance", Double.doubleToLongBits(400.0)));
        income = Double.longBitsToDouble(prefs.getLong("income", Double.doubleToLongBits(0.0)));
        expenses = Double.longBitsToDouble(prefs.getLong("expenses", Double.doubleToLongBits(0.0)));
    }
    private void save() {
        prefs.edit().putLong("leisure_balance", Double.doubleToLongBits(leisure))
            .putLong("income", Double.doubleToLongBits(income))
            .putLong("expenses", Double.doubleToLongBits(expenses)).apply();
        LeisureWidgetProvider.refresh(this);
        renderValues();
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("financeiro", MODE_PRIVATE);
        load();
        buildScreen();
        if (getIntent().getBooleanExtra("quick_leisure_expense", false)) {
            getIntent().removeExtra("quick_leisure_expense");
            showAmountDialog("Registrar gasto de lazer", true);
        }
    }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(0, 10, 0, 10); return t;
    }
    private Button button(String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setOnClickListener(v -> action.run()); return b;
    }
    private void buildScreen() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24); root.setBackgroundColor(Color.rgb(18,18,18));
        TextView title = text("Meu Financeiro", 26, Color.WHITE); title.setGravity(Gravity.CENTER);
        root.addView(title);
        totalView = text("", 20, Color.WHITE); root.addView(totalView);
        leisureView = text("", 22, Color.rgb(128,203,196)); root.addView(leisureView);
        root.addView(text("Lançamentos", 18, Color.WHITE));
        root.addView(button("＋ Receita", () -> showAmountDialog("Adicionar receita", false, true)));
        root.addView(button("－ Despesa", () -> showAmountDialog("Adicionar despesa", false, false)));
        root.addView(button("Gasto de lazer", () -> showAmountDialog("Registrar gasto de lazer", true)));
        root.addView(text("O widget da tela inicial mostra somente o saldo de lazer.", 13, Color.LTGRAY));
        setContentView(root);
        renderValues();
    }
    private void renderValues() {
        if (totalView == null) return;
        totalView.setText("Saldo geral: " + money(income - expenses));
        leisureView.setText("Saldo de lazer: " + money(leisure));
    }
    private void showAmountDialog(String title, boolean leisureExpense) {
        showAmountDialog(title, leisureExpense, false);
    }
    private void showAmountDialog(String title, boolean leisureExpense, boolean isIncome) {
        EditText input = new EditText(this); input.setSingleLine(true); input.setHint("Valor em reais");
        input.setInputType(8194);
        new AlertDialog.Builder(this).setTitle(title).setView(input)
            .setNegativeButton("Cancelar", (d,w) -> {})
            .setPositiveButton("Salvar", (d,w) -> {
                String raw = input.getText().toString().trim().replace(",", ".");
                try {
                    double value = Double.parseDouble(raw);
                    if (value <= 0) return;
                    if (leisureExpense) leisure -= value;
                    else if (isIncome) income += value;
                    else expenses += value;
                    save();
                } catch (NumberFormatException ignored) {}
            }).show();
    }
}