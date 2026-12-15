package com.shorhoud.e;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.view.*;
import android.widget.*;
import android.content.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREF = "shorhoud_e_data";
    private JSONObject db;
    private LinearLayout root, body;
    private TextView summary;
    private ToneGenerator sound;
    private int themeIndex = 0;

    private final int BG = Color.rgb(8,8,10);
    private final int PANEL = Color.rgb(35,12,16);
    private final int RED = Color.rgb(238,25,40);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(205,185,190);

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density + .5f);
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        try { sound = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65); }
        catch (Exception ignored) {}
        load();
        splash();
    }

    private void clickSound() {
        try { if (sound != null) sound.startTone(ToneGenerator.TONE_PROP_ACK, 80); }
        catch (Exception ignored) {}
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), Color.argb(90, 255, 50, 65));
        return d;
    }

    private void sectionTheme(int index) {
        int[][] colors = {
            {Color.rgb(42,10,16), Color.rgb(18,8,12)},
            {Color.rgb(35,16,24), Color.rgb(12,12,16)},
            {Color.rgb(48,8,12), Color.rgb(20,10,10)},
            {Color.rgb(30,12,20), Color.rgb(10,10,14)}
        };
        int[] c = colors[Math.floorMod(index, colors.length)];
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, c);
        g.setCornerRadius(dp(12));
        body.setBackground(g);
        body.setPadding(dp(8), dp(6), dp(8), dp(8));
    }

    private void load() {
        try {
            db = new JSONObject(getSharedPreferences(PREF,0).getString("db","{}"));
        } catch (Exception e) {
            db = new JSONObject();
        }
        ensure("workers");
        ensure("days");
        cleanOldWeeks();
        save();
    }

    private void ensure(String k) {
        if (!db.has(k)) try { db.put(k, new JSONArray()); } catch (Exception ignored) {}
    }

    private JSONArray arr(String k) {
        JSONArray a = db.optJSONArray(k);
        if (a == null) {
            a = new JSONArray();
            try { db.put(k, a); } catch (Exception ignored) {}
        }
        return a;
    }

    private void save() {
        getSharedPreferences(PREF,0).edit().putString("db",db.toString()).apply();
    }

    // Keep only the current workweek, Saturday through Thursday.
    private void cleanOldWeeks() {
        try {
            Calendar c = Calendar.getInstance();
            int dow = c.get(Calendar.DAY_OF_WEEK);
            int daysSinceSaturday = (dow - Calendar.SATURDAY + 7) % 7;
            c.add(Calendar.DAY_OF_MONTH, -daysSinceSaturday);
            String start = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());

            JSONArray old = arr("days");
            JSONArray kept = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                JSONObject d = old.optJSONObject(i);
                if (d == null) continue;
                String date = d.optString("date");
                if (date.compareTo(start) >= 0) kept.put(d);
            }
            db.put("days", kept);
        } catch (Exception ignored) {}
    }

    private Drawable imageDrawable(String name) {
        int id = getResources().getIdentifier(name,"drawable",getPackageName());
        if (id == 0) return null;
        return getResources().getDrawable(id);
    }

    private void splash() {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(BG);
        Drawable cover = imageDrawable("outside_cover");
        if (cover != null) {
            ImageView image = new ImageView(this);
            image.setImageDrawable(cover);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            frame.addView(image,new FrameLayout.LayoutParams(-1,-1));
        }
        View shade = new View(this);
        shade.setBackgroundColor(0x66000000);
        frame.addView(shade,new FrameLayout.LayoutParams(-1,-1));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(1);
        actions.setGravity(Gravity.CENTER);
        TextView title = new TextView(this);
        title.setText("الشرهود E");
        title.setTextColor(RED);
        title.setTextSize(34);
        title.setTypeface(null,Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        Button enter = button("دخول إلى التطبيق");
        enter.setOnClickListener(v -> { clickSound(); shell(); });
        actions.addView(title);
        actions.addView(enter);
        FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        ap.setMargins(dp(20),0,dp(20),dp(42));
        frame.addView(actions,ap);
        setContentView(frame);
    }

    private void shell() {
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(12),dp(10),dp(12),dp(8));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Drawable bg = imageDrawable("inside_background");
        if (bg != null) root.setBackground(bg); else root.setBackgroundColor(BG);

        TextView brand = new TextView(this);
        brand.setText("الشرهود E");
        brand.setTextColor(RED);
        brand.setTextSize(27);
        brand.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand,new LinearLayout.LayoutParams(-1,dp(44)));

        TextView sub = new TextView(this);
        sub.setText("حساب العمال والمعلمين والمصروف اليومي");
        sub.setTextColor(MUTED);
        sub.setTextSize(12);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub,new LinearLayout.LayoutParams(-1,dp(24)));

        summary = new TextView(this);
        summary.setTextColor(WHITE);
        summary.setTextSize(13);
        summary.setGravity(Gravity.CENTER);
        summary.setPadding(dp(7),dp(9),dp(7),dp(9));
        summary.setBackground(shape(PANEL,10));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2);
        sp.setMargins(0,dp(7),0,dp(7));
        root.addView(summary,sp);

        ScrollView sc = new ScrollView(this);
        body = new LinearLayout(this);
        body.setOrientation(1);
        body.setPadding(dp(8),dp(6),dp(8),dp(8));
        sc.addView(body);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(0);
        String[][] items = {{"الرئيسية","home"},{"الأشخاص","people"},{"اليوم","day"},{"الأرصدة","balances"}};
        for (String[] it : items) {
            Button b = button(it[0]);
            b.setTextSize(11);
            b.setOnClickListener(v -> { clickSound(); go(it[1]); });
            nav.addView(b,new LinearLayout.LayoutParams(0,dp(46),1));
        }
        root.addView(nav,new LinearLayout.LayoutParams(-1,-2));
        setContentView(root);
        updateSummary();
        dashboard();
    }

    private Button button(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextColor(WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setBackground(shape(PANEL,10));
        b.setElevation(dp(2));
        return b;
    }

    private void addButton(String s,Runnable r) {
        Button b = button(s);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,dp(5),0,dp(5));
        body.addView(b,p);
        b.setOnClickListener(v -> { clickSound(); r.run(); });
    }

    private void heading(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(RED);
        t.setTextSize(19);
        t.setTypeface(null,Typeface.BOLD);
        t.setPadding(0,dp(12),0,dp(6));
        body.addView(t);
    }

    private void line(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(WHITE);
        t.setTextSize(14);
        t.setPadding(dp(12),dp(10),dp(12),dp(10));
        t.setBackground(shape(PANEL,9));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,dp(3),0,dp(3));
        body.addView(t,p);
    }

    private void clear() {
        body.removeAllViews();
        sectionTheme(themeIndex++);
        updateSummary();
    }

    private void go(String p) {
        if (p.equals("home")) dashboard();
        else if (p.equals("people")) people();
        else if (p.equals("day")) day();
        else balances();
    }

    private void updateSummary() {
        if (summary != null) summary.setText("الأشخاص: " + arr("workers").length() + "     |     " + today());
    }

    private void dashboard() {
        clear();
        heading("لوحة التحكم");
        line("أهلاً بك في نظام الشرهود E");
        addButton("إضافة عامل أو معلم",this::addPerson);
        addButton("تسجيل حضور ومصروف اليوم",this::day);
        addButton("إضافة مبلغ فردي لشخص",this::addExtra);
        addButton("كشف أرصدة الأشخاص",this::balances);
        heading("ملخص اليوم");
        JSONObject d = getDay(today(),false);
        if (d == null) line("لم يتم تسجيل مصروف اليوم بعد.");
        else {
            JSONArray p = d.optJSONArray("present");
            line("الحاضرون: " + (p==null?0:p.length()) +
                 " | الصبوح: " + d.optLong("breakfast") +
                 " | الغداء: " + d.optLong("lunch") +
                 " | القات: " + d.optLong("qat"));
        }
    }

    private void people() {
        clear();
        heading("العمال والمعلمون");
        addButton("+ إضافة شخص جديد",this::addPerson);
        JSONArray a = arr("workers");
        if (a.length()==0) line("لا يوجد أشخاص مسجلون. أضف العامل أو المعلم أولاً.");
        for (int i=0;i<a.length();i++) {
            JSONObject w = a.optJSONObject(i);
            if (w == null) continue;
            final JSONObject person = w;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(0);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView info = new TextView(this);
            info.setText(person.optString("name") + " — " + person.optString("type") +
                         " — " + person.optLong("rate") + " ريال يومياً");
            info.setTextColor(WHITE);
            info.setTextSize(13);
            row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            Button edit = button("تعديل");
            edit.setTextSize(11);
            edit.setOnClickListener(v -> { clickSound(); editPerson(person); });
            row.addView(edit);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1,-2);
            rp.setMargins(0,dp(3),0,dp(3));
            row.setPadding(dp(5),dp(4),dp(5),dp(4));
            row.setBackground(shape(PANEL,9));
            body.addView(row,rp);
        }
    }

    private void addPerson() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(dp(8),0,dp(8),0);
        EditText name = new EditText(this);
        name.setSingleLine();
        name.setHint("اسم العامل أو المعلم");
        box.addView(name);
        Spinner type = new Spinner(this);
        String[] types = {"عامل","معلم"};
        type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,types));
        box.addView(type);
        EditText rate = new EditText(this);
        rate.setSingleLine();
        rate.setInputType(2);
        rate.setHint("الأجرة اليومية: 17000 أو 25000");
        box.addView(rate);

        new AlertDialog.Builder(this).setTitle("إضافة شخص").setView(box)
            .setNegativeButton("إلغاء",null)
            .setPositiveButton("حفظ",(x,y) -> {
                String n = name.getText().toString().trim();
                if (n.isEmpty()) { toast("اكتب الاسم"); return; }
                long r = 0;
                try { r = Long.parseLong(rate.getText().toString().trim()); } catch (Exception ignored) {}
                if (r <= 0) r = type.getSelectedItemPosition()==0 ? 17000 : 25000;
                JSONObject w = new JSONObject();
                try {
                    w.put("id",UUID.randomUUID().toString());
                    w.put("name",n);
                    w.put("type",types[type.getSelectedItemPosition()]);
                    w.put("rate",r);
                    arr("workers").put(w);
                    save();
                } catch (Exception ignored) {}
                clickSound();
                people();
            }).show();
    }

    private void editPerson(JSONObject person) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(dp(8),0,dp(8),0);
        EditText name = new EditText(this);
        name.setSingleLine();
        name.setText(person.optString("name"));
        name.setHint("الاسم");
        box.addView(name);
        Spinner type = new Spinner(this);
        String[] types = {"عامل","معلم"};
        type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,types));
        type.setSelection("معلم".equals(person.optString("type")) ? 1 : 0);
        box.addView(type);
        EditText rate = new EditText(this);
        rate.setSingleLine();
        rate.setInputType(2);
        rate.setText(String.valueOf(person.optLong("rate")));
        rate.setHint("الأجرة اليومية");
        box.addView(rate);

        new AlertDialog.Builder(this).setTitle("تعديل بيانات الشخص").setView(box)
            .setNegativeButton("إلغاء",null)
            .setPositiveButton("حفظ التعديل",(a,b) -> {
                String n = name.getText().toString().trim();
                if (n.isEmpty()) { toast("اكتب الاسم"); return; }
                try {
                    long r = Long.parseLong(rate.getText().toString().trim());
                    if (r <= 0) throw new Exception();
                    person.put("name",n);
                    person.put("type",types[type.getSelectedItemPosition()]);
                    person.put("rate",r);
                    save();
                    people();
                    toast("تم تعديل البيانات");
                } catch (Exception e) { toast("أدخل أجرة صحيحة"); }
            }).show();
    }

    private JSONObject getDay(String date,boolean create) {
        JSONArray a = arr("days");
        for (int i=0;i<a.length();i++) {
            JSONObject d = a.optJSONObject(i);
            if (d != null && date.equals(d.optString("date"))) return d;
        }
        if (!create) return null;
        JSONObject d = new JSONObject();
        try {
            d.put("date",date);
            d.put("present",new JSONArray());
            d.put("breakfast",0);
            d.put("lunch",0);
            d.put("qat",0);
            d.put("extras",new JSONArray());
            a.put(d);
            save();
        } catch (Exception ignored) {}
        return d;
    }

    private boolean isPresent(JSONObject d,String id) {
        JSONArray a = d.optJSONArray("present");
        if (a == null) return false;
        for (int i=0;i<a.length();i++) if (id.equals(a.optString(i))) return true;
        return false;
    }

    private void day() {
        clear();
        heading("حضور ومصروف اليوم");
        JSONObject d = getDay(today(),true);
        JSONArray workers = arr("workers");
        line("التاريخ: " + today());

        for (int i=0;i<workers.length();i++) {
            final JSONObject w = workers.optJSONObject(i);
            if (w == null) continue;
            CheckBox c = new CheckBox(this);
            c.setText(w.optString("name") + " (" + w.optString("type") + ")");
            c.setTextColor(WHITE);
            c.setButtonTintList(android.content.res.ColorStateList.valueOf(RED));
            c.setChecked(isPresent(d,w.optString("id")));
            c.setOnCheckedChangeListener((v,checked) -> {
                try {
                    JSONArray p = d.optJSONArray("present");
                    if (p == null) p = new JSONArray();
                    JSONArray np = new JSONArray();
                    for (int j=0;j<p.length();j++)
                        if (!w.optString("id").equals(p.optString(j))) np.put(p.optString(j));
                    if (checked) np.put(w.optString("id"));
                    d.put("present",np);
                    save();
                    updateSummary();
                    clickSound();
                } catch (Exception ignored) {}
            });
            body.addView(c);
        }

        addButton("حفظ الحضور",() -> { save(); toast("تم حفظ الحضور"); });
        addMoneyField("الصبوح",d,"breakfast");
        addMoneyField("الغداء",d,"lunch");
        addMoneyField("القات",d,"qat");
        addButton("تسجيل مبلغ إضافي لشخص",this::addExtra);
        addButton("عرض حسابات اليوم",() -> dailyAccounts(d));
    }

    private void addMoneyField(String label,JSONObject d,String key) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(0);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(WHITE);
        row.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        EditText e = new EditText(this);
        e.setTextColor(WHITE);
        e.setInputType(2);
        e.setSingleLine();
        e.setHint("ريال");
        e.setText(String.valueOf(d.optLong(key)));
        row.addView(e,new LinearLayout.LayoutParams(dp(110),-2));
        Button b = button("حفظ");
        b.setOnClickListener(v -> {
            try {
                d.put(key,Long.parseLong(e.getText().toString().trim().isEmpty()?"0":e.getText().toString().trim()));
                save();
                clickSound();
                toast("تم حفظ " + label);
            } catch (Exception ex) { toast("أدخل مبلغاً صحيحاً"); }
        });
        row.addView(b);
        body.addView(row);
    }

    private void addExtra() {
        JSONObject d = getDay(today(),true);
        JSONArray workers = arr("workers");
        if (workers.length()==0) { toast("أضف الأشخاص أولاً"); return; }
        String[] names = new String[workers.length()];
        for (int i=0;i<workers.length();i++) {
            JSONObject w = workers.optJSONObject(i);
            names[i] = w==null ? "" : w.optString("name");
        }
        Spinner who = new Spinner(this);
        who.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));
        EditText amount = new EditText(this);
        amount.setInputType(2);
        amount.setHint("المبلغ الإضافي بالريال");
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.addView(who);
        box.addView(amount);

        new AlertDialog.Builder(this).setTitle("مبلغ إضافي").setView(box)
            .setNegativeButton("إلغاء",null)
            .setPositiveButton("حفظ",(a,b) -> {
                try {
                    JSONObject w = workers.getJSONObject(who.getSelectedItemPosition());
                    JSONObject ex = new JSONObject();
                    ex.put("workerId",w.optString("id"));
                    ex.put("amount",Long.parseLong(amount.getText().toString().trim()));
                    d.optJSONArray("extras").put(ex);
                    save();
                    clickSound();
                    toast("تم تسجيل المبلغ على " + w.optString("name"));
                } catch (Exception e) { toast("تحقق من المبلغ"); }
            }).show();
    }

    private void dailyAccounts(JSONObject d) {
        clear();
        heading("حسابات اليوم");
        JSONArray p = d.optJSONArray("present");
        int count = p==null ? 0 : p.length();
        long shared = d.optLong("breakfast")+d.optLong("lunch")+d.optLong("qat");
        long share = count==0 ? 0 : shared/count;
        line("إجمالي المصروف الجماعي: " + shared + " ريال");
        line("عدد الحاضرين: " + count + " | نصيب الفرد: " + share + " ريال");
        JSONArray ws = arr("workers");
        for (int i=0;i<ws.length();i++) {
            JSONObject w = ws.optJSONObject(i);
            if (w==null || !isPresent(d,w.optString("id"))) continue;
            long extra = extraFor(d,w.optString("id"));
            long wage = w.optLong("rate");
            line(w.optString("name") + "\nالأجرة: " + wage +
                 " | نصيب الأكل: " + share + " | الإضافي: " + extra +
                 "\nالمتبقي: " + (wage-share-extra) + " ريال");
        }
    }

    private long extraFor(JSONObject d,String id) {
        long n = 0;
        JSONArray a = d.optJSONArray("extras");
        if (a != null) for (int i=0;i<a.length();i++) {
            JSONObject e = a.optJSONObject(i);
            if (e!=null && id.equals(e.optString("workerId"))) n += e.optLong("amount");
        }
        return n;
    }

    private void balances() {
        clear();
        heading("الأرصدة");
        line("إجمالي مستحقات الأيام المسجلة بعد خصم مصروف الأكل والمبالغ الإضافية.");
        JSONArray ws = arr("workers"), days = arr("days");
        for (int i=0;i<ws.length();i++) {
            JSONObject w = ws.optJSONObject(i);
            if (w==null) continue;
            long earned=0, food=0, extra=0;
            int count=0;
            for (int j=0;j<days.length();j++) {
                JSONObject d = days.optJSONObject(j);
                if (d==null || !isPresent(d,w.optString("id"))) continue;
                count++;
                earned += w.optLong("rate");
                int pc = d.optJSONArray("present")==null ? 0 : d.optJSONArray("present").length();
                long total = d.optLong("breakfast")+d.optLong("lunch")+d.optLong("qat");
                if (pc>0) food += total/pc;
                extra += extraFor(d,w.optString("id"));
            }
            line(w.optString("name") + " (" + w.optString("type") + ")\nأيام الحضور: " +
                 count + " | المستحق: " + earned + "\nمصروف الأكل: " + food +
                 " | إضافي: " + extra + "\nالمتبقي: " + (earned-food-extra) + " ريال");
        }
        addButton("العودة للرئيسية",this::dashboard);
    }

    private void toast(String s) {
        Toast.makeText(this,s,Toast.LENGTH_SHORT).show();
    }

    @Override protected void onDestroy() {
        if (sound != null) {
            try { sound.release(); } catch (Exception ignored) {}
            sound = null;
        }
        super.onDestroy();
    }
}
