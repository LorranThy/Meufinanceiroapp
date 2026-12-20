package br.com.meufinanceiro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout page, content;
    private TextView totalView, leisureView, salaryView, subtitleView;
    private double leisure, income, expenses, grossSalary, monthlyLeisure;
    private int payday;

    private final int BG = Color.rgb(13,16,23), PANEL = Color.rgb(25,30,40);
    private final int MUTED = Color.rgb(151,163,181), WHITE = Color.WHITE;
    private final int GREEN = Color.rgb(88,214,170), BLUE = Color.rgb(111,160,255);

    private String money(double v) {
        return NumberFormat.getCurrencyInstance(new Locale("pt","BR")).format(v);
    }
    private String moneyInput(double v) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("pt","BR"));
        f.setMinimumFractionDigits(2); f.setMaximumFractionDigits(2);
        return f.format(v);
    }
    private double getDouble(String key, double fallback) {
        return Double.longBitsToDouble(prefs.getLong(key, Double.doubleToLongBits(fallback)));
    }
    private void load() {
        grossSalary = getDouble("gross_salary", 0);
        monthlyLeisure = getDouble("monthly_leisure", 400);
        leisure = getDouble("leisure_balance", monthlyLeisure);
        income = getDouble("income", 0);
        expenses = getDouble("expenses", 0);
        payday = prefs.getInt("payday", 5);
    }
    private void save() {
        prefs.edit().putLong("gross_salary", Double.doubleToLongBits(grossSalary))
            .putLong("monthly_leisure", Double.doubleToLongBits(monthlyLeisure))
            .putLong("leisure_balance", Double.doubleToLongBits(leisure))
            .putLong("income", Double.doubleToLongBits(income))
            .putLong("expenses", Double.doubleToLongBits(expenses))
            .putInt("payday", payday).apply();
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
            showAmountDialog("Registrar gasto de lazer", true, false);
        }
    }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius);
        return d;
    }
    private GradientDrawable gradient(int start, int end, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{start,end});
        d.setCornerRadius(radius); return d;
    }
    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    private void pad(View v, int all) { v.setPadding(all,all,all,all); }
    private void addGap(LinearLayout target, int h) {
        View v = new View(this); target.addView(v, new LinearLayout.LayoutParams(1,h));
    }
    private TextView action(String text, Runnable run) {
        TextView b = label(text, 14, WHITE, true); b.setGravity(Gravity.CENTER);
        b.setPadding(15,16,15,16); b.setBackground(shape(Color.rgb(43,55,75), 18));
        b.setElevation(2);
        b.setOnClickListener(v -> run.run()); return b;
    }
    private LinearLayout card() {
        LinearLayout c = vertical(); pad(c,22); c.setBackground(shape(PANEL,24));
        c.setElevation(5); return c;
    }
    private void buildScreen() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        page = vertical(); page.setPadding(22,26,22,32); scroll.addView(page);
        LinearLayout top = horizontal();
        LinearLayout heading = vertical();
        heading.addView(label("MEU FINANCEIRO",12,MUTED,true));
        heading.addView(label("Visão geral",27,WHITE,true));
        top.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        TextView settings = label("⚙",24,WHITE,true); settings.setGravity(Gravity.CENTER);
        settings.setBackground(shape(Color.rgb(35,48,68),18)); settings.setPadding(16,12,16,12);
        settings.setOnClickListener(v -> showSettings());
        top.addView(settings); page.addView(top); addGap(page,22);

        LinearLayout totalCard = card();
        totalCard.addView(label("SALDO GERAL",11,MUTED,true));
        totalCard.setBackground(gradient(Color.rgb(31,48,76),Color.rgb(20,29,46),26));
        totalCard.setMinimumHeight(150);
        totalView = label("",32,WHITE,true); totalCard.addView(totalView);
        addGap(totalCard,8);
        salaryView = label("",13,MUTED,false); totalCard.addView(salaryView);
        page.addView(totalCard); addGap(page,14);

        LinearLayout leisureCard = card();
        leisureCard.setBackground(gradient(Color.rgb(20,105,91),Color.rgb(19,61,62),24));
        leisureCard.setElevation(5);
        leisureCard.addView(label("SEU ORÇAMENTO DE LAZER",11,Color.rgb(171,225,211),true));
        leisureView = label("",30,WHITE,true); leisureCard.addView(leisureView);
        subtitleView = label("",13,Color.rgb(190,218,211),false); leisureCard.addView(subtitleView);
        page.addView(leisureCard); addGap(page,22);

        page.addView(label("Ações rápidas",18,WHITE,true)); addGap(page,10);
        LinearLayout actions = horizontal();
        TextView incomeBtn = action("＋ Receita", () -> showAmountDialog("Adicionar receita",false,true));
        TextView expenseBtn = action("－ Despesa", () -> showAmountDialog("Adicionar despesa",false,false));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0,-2,1); ap.setMargins(0,0,8,0);
        actions.addView(incomeBtn,ap);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0,-2,1); bp.setMargins(8,0,0,0);
        actions.addView(expenseBtn,bp); page.addView(actions); addGap(page,12);
        page.addView(action("＋ Registrar gasto de lazer", () -> showAmountDialog("Registrar gasto de lazer",true,false)));
        addGap(page,24);
        page.addView(label("Configuração rápida",18,WHITE,true)); addGap(page,10);
        LinearLayout settingsCard = card();
        settingsCard.addView(label("Salário bruto",12,MUTED,false));
        settingsCard.addView(label("",16,WHITE,true));
        TextView configHint = label("Defina salário, orçamento de lazer e dia de pagamento nas configurações.",13,MUTED,false);
        settingsCard.addView(configHint);
        settingsCard.addView(action("Abrir configurações  →", () -> showSettings()));
        page.addView(settingsCard);
        page.addView(label("O widget da tela inicial mostra apenas seu saldo de lazer.",12,MUTED,false));
        setContentView(scroll);
        renderValues();
    }
    private void renderValues() {
        if (totalView == null) return;
        totalView.setText(money(grossSalary + income - expenses));
        salaryView.setText("Salário bruto configurado: " + money(grossSalary));
        leisureView.setText(money(leisure));
        double threshold = monthlyLeisure * 0.20;
        subtitleView.setText(leisure <= 0 ? "Orçamento esgotado" :
            (leisure <= threshold ? "Atenção: restam 20% ou menos" : "Disponível para usar neste mês"));
    }
    private EditText field(String hint, String value, boolean decimal) {
        EditText e = new EditText(this); e.setSingleLine(true);
        e.setText(decimal ? moneyInput(parseText(value, 0)) : value);
        e.setHint(hint);
        e.setTextColor(WHITE); e.setHintTextColor(MUTED);
        e.setInputType(decimal ? (InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED) : InputType.TYPE_CLASS_NUMBER);
        e.setPadding(18,12,18,12); e.setBackground(shape(Color.rgb(35,42,55),16));
        if (decimal) {
            e.setSelectAllOnFocus(true);
            e.setOnFocusChangeListener((view, focused) -> {
                if (!focused) {
                    double amount = parse(e, 0);
                    e.setText(moneyInput(amount));
                }
            });
        }
        return e;
    }
    private double parse(EditText e, double fallback) {
        return parseText(e.getText().toString(), fallback);
    }
    private double parseText(String raw, double fallback) {
        try {
            String value = raw.trim().replace("R$", "").replace(" ", "");
            if (value.contains(",")) value = value.replace(".", "").replace(",", ".");
            return Double.parseDouble(value);
        } catch(Exception ex) { return fallback; }
    }
    private void showSettings() {
        LinearLayout form = vertical(); form.setPadding(8,4,8,4);
        TextView intro = label("Personalize seus dados financeiros. Essas informações ficam salvas neste aparelho.",13,MUTED,false);
        form.addView(intro); addGap(form,12);
        form.addView(label("Salário bruto mensal (R$)",13,WHITE,true));
        EditText salary = field("Ex.: 3500,00", String.valueOf(grossSalary), true); form.addView(salary); addGap(form,10);
        form.addView(label("Orçamento de lazer por mês (R$)",13,WHITE,true));
        EditText leisureField = field("Ex.: 400,00", String.valueOf(monthlyLeisure), true); form.addView(leisureField); addGap(form,10);
        form.addView(label("Dia em que recebe",13,WHITE,true));
        EditText day = field("1 a 31", String.valueOf(payday), false); form.addView(day);
        ScrollView wrapper = new ScrollView(this); wrapper.addView(form);
        new AlertDialog.Builder(this).setTitle("⚙ Configurações")
            .setView(wrapper).setNegativeButton("Cancelar",null)
            .setPositiveButton("Salvar", (d,w) -> {
                double newSalary = Math.max(0,parse(salary,grossSalary));
                double newBudget = Math.max(0,parse(leisureField,monthlyLeisure));
                int newDay = (int)parse(day,payday); if (newDay < 1 || newDay > 31) newDay = payday;
                double spent = monthlyLeisure - leisure;
                grossSalary = newSalary;
                monthlyLeisure = newBudget;
                leisure = newBudget - spent;
                payday = newDay;
                save();
                Toast.makeText(this,"Configurações salvas",Toast.LENGTH_SHORT).show();
            }).show();
    }
    private void showAmountDialog(String title, boolean leisureExpense, boolean isIncome) {
        EditText input = field("Valor em reais","",true);
        new AlertDialog.Builder(this).setTitle(title).setView(input)
            .setNegativeButton("Cancelar",null)
            .setPositiveButton("Salvar",(d,w) -> {
                double value = parse(input,0); if (value <= 0) return;
                if (leisureExpense) leisure -= value;
                else if (isIncome) income += value;
                else expenses += value;
                save();
            }).show();
    }
}