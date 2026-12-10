package com.deso.gaming;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int BG=0xFF09090D, PANEL=0xFF201B22, RED=0xFFB51F35, GOLD=0xFFE0B55B;
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("nex", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        build();
    }

    private void build() {
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(26),dp(20),dp(24));
        scroll.addView(root,new ScrollView.LayoutParams(-1,-2));

        root.addView(text("DESO GAMING 1.8  /  TOKYO GHOUL",13,GOLD,true));
        TextView title=text("پنل گیمینگ DESO  •  نسخه ۱.۸",27,Color.WHITE,true);
        title.setPadding(0,dp(8),0,dp(5)); root.addView(title);
        root.addView(text("تم تاریک با جزئیات قرمز؛ تنظیمات پنل شناور را مطابق سلیقه‌ات تغییر بده.",14,Color.LTGRAY,false));

        TextView games=text("اجرای بازی",16,GOLD,true); games.setPadding(0,dp(22),0,dp(8)); root.addView(games);
        Button freeFire=button("اجرای Free Fire",RED);
        freeFire.setOnClickListener(v->launchGame("com.dts.freefireth")); root.addView(freeFire,matchHeight(52));
        Button freeFireMax=button("اجرای Free Fire MAX",PANEL);
        freeFireMax.setOnClickListener(v->launchGame("com.dts.freefiremax"));
        LinearLayout.LayoutParams gameLp=matchHeight(50); gameLp.topMargin=dp(8); root.addView(freeFireMax,gameLp);

        TextView section=text("اطلاعات قابل نمایش",16,GOLD,true); section.setPadding(0,dp(22),0,dp(8)); root.addView(section);
        addToggle(root,"نمایش درصد باتری","battery",true);
        addToggle(root,"نمایش دمای باتری","temperature",true);
        addToggle(root,"نمایش RAM آزاد","ram",true);
        addToggle(root,"نمایش نرخ نوسازی نمایشگر (Hz)","refresh_rate",false);
        addToggle(root,"نمایش وضعیت FPS واقعی بازی (در این نسخه قابل خواندن نیست)","fps",false);

        TextView appearance=text("شخصی‌سازی پنجره",16,GOLD,true); appearance.setPadding(0,dp(20),0,dp(8)); root.addView(appearance);
        TextView modeTitle=text("حالت نمایش",13,Color.WHITE,true);
        modeTitle.setPadding(0,dp(5),0,dp(7)); root.addView(modeTitle);
        LinearLayout modes=new LinearLayout(this);
        modes.setOrientation(LinearLayout.HORIZONTAL); modes.setGravity(Gravity.CENTER);
        addModeButton(modes,"Compact","compact"); addModeButton(modes,"Standard","standard"); addModeButton(modes,"Custom","custom");
        root.addView(modes,new LinearLayout.LayoutParams(-1,dp(48)));

        addSeekSetting(root,"اندازه پنجره","scale",70,140,100,"%");
        addSeekSetting(root,"شفافیت پس‌زمینه","opacity",20,100,90,"%");

        Switch minimal=new Switch(this);
        minimal.setText("پس‌زمینه مینیمال و کم‌رنگ"); minimal.setTextColor(Color.WHITE);
        minimal.setTextSize(13); minimal.setPadding(dp(12),dp(8),dp(12),dp(8));
        minimal.setChecked(prefs.getBoolean("minimal_bg",false)); minimal.setBackground(round(PANEL,14));
        minimal.setOnCheckedChangeListener((b,checked)->{
            prefs.edit().putBoolean("minimal_bg",checked).apply(); refreshOverlayIfRunning();
        });
        LinearLayout.LayoutParams mlp=matchHeight(54); mlp.topMargin=dp(8); root.addView(minimal,mlp);

        TextView displaySection=text("نمایش پنل",16,GOLD,true); displaySection.setPadding(0,dp(20),0,dp(8)); root.addView(displaySection);
        Button show=button("فعال‌سازی / اعمال تغییرات پنل",RED);
        show.setOnClickListener(v->enableOverlay()); root.addView(show,matchHeight(52));
        Button hide=button("بستن پنل شناور",PANEL);
        hide.setOnClickListener(v->stopService(new Intent(this,OverlayService.class)));
        LinearLayout.LayoutParams hp=matchHeight(50); hp.topMargin=dp(8); root.addView(hide,hp);

        TextView instructions=text("برای جابه‌جایی پنل، نوار بالایی آن را نگه دار و بکش. دکمه قفل، جابه‌جایی ناخواسته را متوقف می‌کند.",12,Color.LTGRAY,false);
        instructions.setPadding(0,dp(16),0,0); root.addView(instructions);
        TextView note=text("نکته فنی: اندروید به برنامه‌های عادی اجازه خواندن FPS بازیِ دیگری را نمی‌دهد. نرخ نوسازی نمایشگر با FPS بازی فرق دارد؛ بنابراین عدد ساختگی نمایش داده نمی‌شود. دما نیز دمای باتری است، نه CPU/GPU.",11,0xFF999999,false);
        note.setPadding(0,dp(12),0,0); root.addView(note);
        setContentView(scroll);
    }

    private void launchGame(String packageName) {
        PackageManager pm=getPackageManager();
        Intent launch=pm.getLaunchIntentForPackage(packageName);
        if(launch==null) { Toast.makeText(this,"این نسخه از بازی روی گوشی نصب نیست.",Toast.LENGTH_LONG).show(); return; }
        try { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch); }
        catch(Exception e) { Toast.makeText(this,"اجرای بازی ممکن نشد.",Toast.LENGTH_LONG).show(); }
    }

    private LinearLayout.LayoutParams matchHeight(int height) { return new LinearLayout.LayoutParams(-1,dp(height)); }

    private void addToggle(LinearLayout root,String label,String key,boolean def) {
        Switch s=new Switch(this); s.setText(label); s.setTextColor(Color.WHITE); s.setTextSize(13);
        s.setPadding(dp(12),dp(8),dp(12),dp(8)); s.setButtonTintList(android.content.res.ColorStateList.valueOf(GOLD));
        s.setChecked(prefs.getBoolean(key,def));
        s.setOnCheckedChangeListener((b,checked)->{ prefs.edit().putBoolean(key,checked).apply(); refreshOverlayIfRunning(); });
        s.setBackground(round(PANEL,14));
        LinearLayout.LayoutParams lp=matchHeight(56); lp.topMargin=dp(6); root.addView(s,lp);
    }

    private void addModeButton(LinearLayout row,String label,String mode) {
        Button b=button(label,prefs.getString("mode","standard").equals(mode)?RED:PANEL); b.setTextSize(12);
        b.setOnClickListener(v->{
            android.content.SharedPreferences.Editor e=prefs.edit().putString("mode",mode);
            if(mode.equals("compact")) e.putInt("scale",80); else if(mode.equals("standard")) e.putInt("scale",100);
            e.apply(); refreshOverlayIfRunning(); Toast.makeText(this,label+" فعال شد",Toast.LENGTH_SHORT).show(); build();
        });
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(44),1);
        lp.setMargins(dp(3),0,dp(3),0); row.addView(b,lp);
    }

    private void addSeekSetting(LinearLayout root,String label,String key,int min,int max,int def,String suffix) {
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(dp(12),dp(8),dp(12),dp(8));
        box.setBackground(round(PANEL,14));
        TextView heading=text(label+"  •  "+prefs.getInt(key,def)+suffix,13,Color.WHITE,true); box.addView(heading);
        SeekBar seek=new SeekBar(this); seek.setMax(max-min);
        seek.setProgress(Math.max(0,Math.min(max-min,prefs.getInt(key,def)-min)));
        seek.setProgressTintList(android.content.res.ColorStateList.valueOf(GOLD));
        seek.setThumbTintList(android.content.res.ColorStateList.valueOf(RED));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar,int progress,boolean fromUser) {
                int value=min+progress; heading.setText(label+"  •  "+value+suffix);
                if(fromUser) prefs.edit().putInt(key,value).apply();
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) { refreshOverlayIfRunning(); }
        });
        box.addView(seek); LinearLayout.LayoutParams lp=matchHeight(76); lp.topMargin=dp(7); root.addView(box,lp);
    }

    private void refreshOverlayIfRunning() {
        if(Settings.canDrawOverlays(this))
            startService(new Intent(this,OverlayService.class).setAction("com.deso.gaming.REFRESH"));
    }

    private void enableOverlay() {
        if(!Settings.canDrawOverlays(this)) {
            Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()));
            startActivity(i); Toast.makeText(this,"اجازه نمایش روی برنامه‌های دیگر را برای Deso فعال کن.",Toast.LENGTH_LONG).show(); return;
        }
        startService(new Intent(this,OverlayService.class));
        Toast.makeText(this,"پنل شناور فعال شد.",Toast.LENGTH_SHORT).show();
    }

    private TextView text(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(null,Typeface.BOLD); return t;
    }
    private Button button(String s,int color) {
        Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setTextSize(14);
        b.setAllCaps(false); b.setBackground(round(color,14)); return b;
    }
    private android.graphics.drawable.GradientDrawable round(int c,int r) {
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(c); d.setCornerRadius(dp(r)); return d;
    }
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
}
