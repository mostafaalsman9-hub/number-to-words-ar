package com.mano.tafqeet;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#061416"), CARD = Color.parseColor("#0E2A2E"), ACC = Color.parseColor("#2DD4BF"),
            TXT = Color.parseColor("#E8FFFD"), SUB = Color.parseColor("#85B5B2"), RED = Color.parseColor("#F87171");
    static final String[] U = {"", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة", "عشرة"};
    static final String[] TEEN = {"عشرة", "أحد عشر", "اثنا عشر", "ثلاثة عشر", "أربعة عشر", "خمسة عشر", "ستة عشر", "سبعة عشر", "ثمانية عشر", "تسعة عشر"};
    static final String[] T = {"", "", "عشرون", "ثلاثون", "أربعون", "خمسون", "ستون", "سبعون", "ثمانون", "تسعون"};
    static final String[] H = {"", "مائة", "مائتان", "ثلاثمائة", "أربعمائة", "خمسمائة", "ستمائة", "سبعمائة", "ثمانمائة", "تسعمائة"};
    EditText in; TextView out, cnt; boolean money = true;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    // 1..999
    static String group(int n) {
        String h = H[n / 100], r = "";
        int m = n % 100;
        if (m == 0) return h;
        if (m <= 10) r = U[m];
        else if (m < 20) r = TEEN[m - 10];
        else { int u = m % 10; r = (u == 0 ? "" : U[u] + " و") + T[m / 10]; }
        return h.isEmpty() ? r : h + " و" + r;
    }

    // scaled group: forms {singular, dual, plural, tanween}
    static String scaled(int g, String[] f) {
        if (g == 1) return f[0];
        if (g == 2) return f[1];
        if (g >= 3 && g <= 10) return U[g] + " " + f[2];
        if (g % 100 == 0) return (g == 200 ? "مائتا" : group(g)) + " " + f[0];
        return group(g) + " " + f[3];
    }

    static String words(long n) {
        if (n == 0) return "صفر";
        String[][] sc = {{"", "", "", ""}, {"ألف", "ألفان", "آلاف", "ألفاً"}, {"مليون", "مليونان", "ملايين", "مليوناً"}, {"مليار", "ملياران", "مليارات", "ملياراً"}, {"تريليون", "تريليونان", "تريليونات", "تريليوناً"}};
        java.util.ArrayList<String> parts = new java.util.ArrayList<>();
        int i = 0;
        while (n > 0) {
            int g = (int) (n % 1000); n /= 1000;
            if (g != 0) parts.add(0, i == 0 ? group(g) : scaled(g, sc[i]));
            i++;
        }
        return String.join(" و", parts);
    }

    static String cur(long n, String[] f) { // f: singular, dual, plural(3-10), tanween(11+)
        if (n == 1) return f[0] + " واحد";
        if (n == 2) return f[1];
        if (n >= 3 && n <= 10) return words(n) + " " + f[2];
        return words(n) + " " + f[3];
    }

    String convert(String s) {
        s = s.trim();
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) { if (c >= '٠' && c <= '٩') sb.append((char) ('0' + (c - '٠'))); else if (c == '٫' || c == ',') sb.append('.'); else sb.append(c); }
        s = sb.toString();
        if (s.isEmpty()) return "";
        if (!s.matches("\\d{1,15}(\\.\\d{0,2})?")) return "ؤ";
        String ip = s, fp = "";
        if (s.contains(".")) { ip = s.substring(0, s.indexOf('.')); fp = s.substring(s.indexOf('.') + 1); }
        long a = Long.parseLong(ip); int p = fp.isEmpty() ? 0 : Integer.parseInt(fp.length() == 1 ? fp + "0" : fp);
        if (!money) { String r = words(a); if (p > 0) r += " فاصلة " + words(p) + (fp.length() == 1 ? " من عشرة" : " من مائة"); return r; }
        String r;
        if (a == 0 && p == 0) return "صفر جنيه فقط لا غير";
        String[] pound = {"جنيه", "جنيهان", "جنيهات", "جنيهاً"}, pias = {"قرش", "قرشان", "قروش", "قرشاً"};
        r = a > 0 ? cur(a, pound) : "";
        if (p > 0) r += (a > 0 ? " و" : "") + cur(p, pias);
        return r + " فقط لا غير";
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("✍️ الرقم بالحروف", 28, ACC, true));
        c.addView(tv("للشيكات والإيصالات والعقود: اكتب الرقم وخد المبلغ كتابةً", 14, SUB, false));
        in = new EditText(this); in.setHint("اكتب الرقم مثلاً 1250.50"); in.setTextColor(TXT); in.setHintTextColor(SUB); in.setTextSize(22); in.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); in.setPadding(dp(14), dp(14), dp(14), dp(14)); in.setBackground(bg(CARD, 14)); in.setGravity(Gravity.CENTER);
        c.addView(in, lp(16));
        LinearLayout tg = new LinearLayout(this); final TextView t1 = tv("بالجنيه المصري", 14, Color.BLACK, true), t2 = tv("رقم فقط", 14, TXT, true);
        for (TextView t : new TextView[]{t1, t2}) { t.setGravity(Gravity.CENTER); t.setPadding(dp(8), dp(11), dp(8), dp(11)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); tg.addView(t, p); }
        t1.setBackground(bg(ACC, 12)); t2.setBackground(bg(CARD, 12));
        t1.setOnClickListener(v -> { money = true; t1.setBackground(bg(ACC, 12)); t1.setTextColor(Color.BLACK); t2.setBackground(bg(CARD, 12)); t2.setTextColor(TXT); upd(); });
        t2.setOnClickListener(v -> { money = false; t2.setBackground(bg(ACC, 12)); t2.setTextColor(Color.BLACK); t1.setBackground(bg(CARD, 12)); t1.setTextColor(TXT); upd(); });
        c.addView(tg, lp(10));
        out = tv("", 20, TXT, true); out.setPadding(dp(16), dp(16), dp(16), dp(16)); out.setBackground(bg(CARD, 14)); out.setLineSpacing(0, 1.3f); c.addView(out, lp(14));
        TextView cp = tv("📋 نسخ", 15, Color.BLACK, true); cp.setGravity(Gravity.CENTER); cp.setPadding(dp(12), dp(12), dp(12), dp(12)); cp.setBackground(bg(ACC, 12));
        cp.setOnClickListener(v -> { String s = out.getText().toString(); if (s.isEmpty()) return; ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("t", s)); Toast.makeText(this, "تم النسخ", Toast.LENGTH_SHORT).show(); });
        c.addView(cp, lp(10));
        c.addView(tv("حتى ١٥ رقماً وكسرين عشريين. راجع الصياغة قبل الاعتماد في مستند رسمي.", 11, SUB, false), lp(14));
        in.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b2, int c2) {} public void onTextChanged(CharSequence s, int a, int b2, int c2) {} public void afterTextChanged(Editable e) { upd(); } });
        setContentView(sv); upd();
    }

    void upd() {
        String r; try { r = convert(in.getText().toString()); } catch (Exception e) { r = "ؤ"; }
        if (r.equals("ؤ")) { out.setText("رقم غير صحيح"); out.setTextColor(RED); } else { out.setText(r.isEmpty() ? "" : r); out.setTextColor(TXT); }
    }
}
