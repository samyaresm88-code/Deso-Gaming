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
    private static final int BG=0xFF08090C, CARD=0xFF25272B, BLUE=0xFF4A9EFF, WHITE=Color.WHITE;
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("nex", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        build();
    }

    private void build() {
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1);
        root.setPadding(dp(18),dp(28),dp(18),dp(24)); scroll.addView(root);
        root.addView(text("DESO GAME BOOSTER",13,BLUE,true));
        TextView title=text("Game Booster",28,WHITE,true); title.setPadding(0,dp(5),0,dp(4)); root.addView(title);
        root.addView(text("Performance monitor",14,0xFFB8BBC2,false));

        LinearLayout stats=new LinearLayout(this); stats.setOrientation(0); stats.setPadding(dp(8),dp(16),dp(8),dp(16));
        stats.setGravity(Gravity.CENTER); stats.setBackground(round(CARD,20));
        addStat(stats,"FPS","--"); addStat(stats,"CPU %","--"); addStat(stats,"GPU %","--"); addStat(stats,"RAM %","--");
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(100)); sp.topMargin=dp(22); root.addView(stats,sp);
        TextView limitation=text("FPS و GPU واقعی بازی فقط با دسترسی سیستمی سامسونگ قابل خواندن‌اند؛ این برنامه عدد حدسی نمایش نمی‌دهد.",12,0xFF9EA3AD,false);
        limitation.setPadding(dp(4),dp(10),dp(4),dp(4)); root.addView(limitation);

        TextView section=text("Game tools",16,WHITE,true); section.setPadding(0,dp(26),0,dp(10)); root.addView(section);
        Button ff=button("اجرای Free Fire",BLUE); ff.setOnClickListener(v->launchGame("com.dts.freefireth")); root.addView(ff,lp(52));
        Button ffm=button("اجرای Free Fire MAX",CARD); ffm.setOnClickListener(v->launchGame("com.dts.freefiremax"));
        LinearLayout.LayoutParams fmp=lp(52); fmp.topMargin=dp(8); root.addView(ffm,fmp);

        TextView overlay=text("Floating monitor",16,WHITE,true); overlay.setPadding(0,dp(26),0,dp(10)); root.addView(overlay);
        Button show=button("فعال‌سازی پنل شناور",BLUE); show.setOnClickListener(v->enableOverlay()); root.addView(show,lp(52));
        Button hide=button("بستن پنل شناور",CARD); hide.setOnClickListener(v->stopService(new Intent(this,OverlayService.class)));
        LinearLayout.LayoutParams hp=lp(50); hp.topMargin=dp(8); root.addView(hide,hp);
        setContentView(scroll);
    }

    private void addStat(LinearLayout row,String label,String value) {
        LinearLayout col=new LinearLayout(this); col.setOrientation(1); col.setGravity(Gravity.CENTER);
        TextView l=text(label,11,0xFFBFC4CE,true); l.setGravity(Gravity.CENTER);
        TextView v=text(value,23,WHITE,true); v.setGravity(Gravity.CENTER);
        col.addView(l); col.addView(v);
        row.addView(col,new LinearLayout.LayoutParams(0,-1,1));
    }
    private void launchGame(String pkg) {
        Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
        if(i==null){Toast.makeText(this,"این بازی نصب نیست.",Toast.LENGTH_LONG).show();return;}
        try{startActivity(i);}catch(Exception e){Toast.makeText(this,"اجرای بازی ممکن نشد.",Toast.LENGTH_LONG).show();}
    }
    private void enableOverlay() {
        if(!Settings.canDrawOverlays(this)) {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())));
            Toast.makeText(this,"اجازه نمایش روی برنامه‌های دیگر را فعال کن.",Toast.LENGTH_LONG).show(); return;
        }
        startService(new Intent(this,OverlayService.class));
    }
    private LinearLayout.LayoutParams lp(int h){return new LinearLayout.LayoutParams(-1,dp(h));}
    private TextView text(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);return t;}
    private Button button(String s,int c){Button b=new Button(this);b.setText(s);b.setTextColor(WHITE);b.setTextSize(14);b.setAllCaps(false);b.setBackground(round(c,14));return b;}
    private android.graphics.drawable.GradientDrawable round(int c,int r){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
}
