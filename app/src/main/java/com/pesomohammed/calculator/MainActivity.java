package com.pesomohammed.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.DecimalFormat;

public class MainActivity extends Activity {
    private TextView display, expression;
    private String current = "0";
    private double stored = 0;
    private String pending = "";
    private boolean fresh = true;
    private final DecimalFormat format = new DecimalFormat("0.##########");

    private final int bg = Color.rgb(13, 17, 28);
    private final int panel = Color.rgb(24, 30, 45);
    private final int accent = Color.rgb(100, 125, 255);
    private final int text = Color.rgb(245, 247, 255);
    private final int muted = Color.rgb(151, 161, 185);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(18));
        root.setBackgroundColor(bg);
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("CALCULATOR");
        title.setTextColor(muted);
        title.setTextSize(13);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setLetterSpacing(0.16f);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(32)));

        LinearLayout screen = new LinearLayout(this);
        screen.setGravity(Gravity.BOTTOM | Gravity.END);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setPadding(dp(8), dp(16), dp(8), dp(22));
        root.addView(screen, new LinearLayout.LayoutParams(-1, 0, 1.15f));

        expression = new TextView(this);
        expression.setTextColor(muted);
        expression.setTextSize(18);
        expression.setGravity(Gravity.RIGHT);
        screen.addView(expression, new LinearLayout.LayoutParams(-1, dp(38)));

        display = new TextView(this);
        display.setText(current);
        display.setTextColor(text);
        display.setTextSize(48);
        display.setSingleLine(true);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        screen.addView(display, new LinearLayout.LayoutParams(-1, dp(78)));

        String[][] keys = {
            {"AC", "DEL", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "−"},
            {"1", "2", "3", "+"},
            {"±", "0", ".", "="}
        };
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setRowCount(5);
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 2.25f));

        for (int r = 0; r < keys.length; r++) {
            for (int c = 0; c < keys[r].length; c++) {
                String key = keys[r][c];
                Button b = new Button(this);
                b.setText(key);
                b.setTextSize(21);
                b.setAllCaps(false);
                b.setTextColor(key.equals("=") ? Color.WHITE :
                    (isOperator(key) || key.equals("%") ? accent : text));
                b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                b.setBackground(makeBackground(
                    key.equals("=") ? accent : (isOperator(key) || key.equals("AC") || key.equals("DEL") || key.equals("%") || key.equals("±") ? panel : Color.rgb(31, 38, 55)),
                    20));
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(r, 1, 1f), GridLayout.spec(c, 1, 1f));
                lp.width = 0;
                lp.height = 0;
                lp.setMargins(dp(5), dp(5), dp(5), dp(5));
                grid.addView(b, lp);
                b.setOnClickListener(v -> press(key));
            }
        }
    }

    private void press(String key) {
        if (key.equals("AC")) {
            current = "0"; stored = 0; pending = ""; fresh = true;
            expression.setText("");
        } else if (key.equals("DEL")) {
            if (!fresh && current.length() > 1) current = current.substring(0, current.length() - 1);
            else current = "0";
        } else if (key.equals("±")) {
            if (!current.equals("0")) current = current.startsWith("-") ? current.substring(1) : "-" + current;
        } else if (key.equals("%")) {
            current = format.format(Double.parseDouble(current) / 100d);
        } else if (isOperator(key)) {
            stored = Double.parseDouble(current);
            pending = key;
            expression.setText(current + " " + key);
            fresh = true;
        } else if (key.equals("=")) {
            if (!pending.isEmpty()) {
                double second = Double.parseDouble(current);
                double result;
                switch (pending) {
                    case "+": result = stored + second; break;
                    case "−": result = stored - second; break;
                    case "×": result = stored * second; break;
                    case "÷":
                        if (second == 0) {
                            display.setText("Cannot divide by 0");
                            current = "0"; pending = ""; fresh = true;
                            return;
                        }
                        result = stored / second; break;
                    default: return;
                }
                expression.setText(format.format(stored) + " " + pending + " " + format.format(second) + " =");
                current = format.format(result);
                pending = "";
                fresh = true;
            }
        } else {
            if (fresh) { current = key.equals(".") ? "0." : key; fresh = false; }
            else if (key.equals(".")) { if (!current.contains(".")) current += "."; }
            else current = current.equals("0") ? key : current + key;
        }
        display.setText(current);
    }

    private boolean isOperator(String s) {
        return s.equals("+") || s.equals("−") || s.equals("×") || s.equals("÷");
    }

    private GradientDrawable makeBackground(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
