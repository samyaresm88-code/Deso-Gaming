package com.deso.gaming;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.IBinder;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.app.ActivityManager;
import android.content.IntentFilter;
import android.os.BatteryManager;

public class OverlayService extends Service {
    private WindowManager wm;
    private WindowManager.LayoutParams params;
    private LinearLayout panel;
    private TextView values, lockButton;
    private boolean locked=false;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable updater=new Runnable() {
        public void run(){ if(values!=null) updateValues(); handler.postDelayed(this,1500); }
    };
    private float downX,downY;
    private int startX,startY;
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(){
        super.onCreate(); prefs=getSharedPreferences("nex",MODE_PRIVATE);
        wm=(WindowManager)getSystemService(WINDOW_SERVICE); createPanel();
    }

    private void createPanel(){
        panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(10),dp(7),dp(10),dp(7)); panel.setBackground(bg(0xE61A171B,dp(14)));
        LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand=new TextView(this); brand.setText("DESO 1.8  •  GHOUL HUD");
        brand.setTextColor(0xFFE0B55B); brand.setTextSize(11); brand.setTypeface(null,Typeface.BOLD);
        top.addView(brand,new LinearLayout.LayoutParams(0,dp(28),1));
        lockButton=new TextView(this); lockButton.setText("قفل"); lockButton.setTextColor(Color.WHITE);
        lockButton.setTextSize(11); lockButton.setPadding(dp(8),dp(5),dp(8),dp(5));
        lockButton.setBackground(bg(0xFFBE2336,dp(8)));
        lockButton.setOnClickListener(v->{
            locked=!locked; lockButton.setText(locked?"قفل شد":"قفل");
            lockButton.setBackground(bg(locked?0xFF66616A:0xFFBE2336,dp(8)));
        });
        top.addView(lockButton); panel.addView(top);
        values=new TextView(this); values.setTextColor(Color.WHITE); values.setTextSize(12);
        values.setPadding(0,dp(4),0,0); panel.addView(values); updateValues();

        top.setOnTouchListener((v,e)->{
            if(locked)return true;
            switch(e.getAction()){
                case MotionEvent.ACTION_DOWN: downX=e.getRawX(); downY=e.getRawY(); startX=params.x; startY=params.y; return true;
                case MotionEvent.ACTION_MOVE:
                    params.x=startX+(int)(e.getRawX()-downX); params.y=startY+(int)(e.getRawY()-downY);
                    try{wm.updateViewLayout(panel,params); prefs.edit().putInt("overlay_x",params.x).putInt("overlay_y",params.y).apply();}catch(Exception ignored){}
                    return true;
            }
            return false;
        });
        params=new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.START; params.x=prefs.getInt("overlay_x",dp(14)); params.y=prefs.getInt("overlay_y",dp(130));
        wm.addView(panel,params); applyAppearance(); handler.post(updater);
    }

    private void applyAppearance(){
        String mode=prefs.getString("mode","standard"); int scale=prefs.getInt("scale",100);
        if("compact".equals(mode))scale=80; else if("standard".equals(mode))scale=100;
        float factor=scale/100f; panel.setScaleX(factor); panel.setScaleY(factor);
        int pad="compact".equals(mode)?dp(6):dp(10);
        panel.setPadding(pad,dp("compact".equals(mode)?4:7),pad,dp("compact".equals(mode)?4:7));
        int opacity=prefs.getInt("opacity",90); boolean minimal=prefs.getBoolean("minimal_bg",false);
        int alpha=Math.max(20,Math.min(255,Math.round(opacity*2.55f)));
        int color=minimal?Color.argb(Math.min(alpha,150),18,16,20):Color.argb(alpha,26,23,27);
        panel.setBackground(bg(color,dp(14)));
    }

    private void updateValues(){
        StringBuilder s=new StringBuilder();
        if(prefs.getBoolean("battery",true)){
            Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if(b!=null){int level=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);int scale=b.getIntExtra(BatteryManager.EXTRA_SCALE,100);
                if(level>=0&&scale>0)s.append("باتری  ").append(Math.round(level*100f/scale)).append("%   ");}
        }
        if(prefs.getBoolean("temperature",true)){
            Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if(b!=null){int t=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
                if(t>=0)s.append("\nدمای باتری  ").append(String.format(java.util.Locale.US,"%.1f°C",t/10f));}
        }
        if(prefs.getBoolean("ram",true)){
            ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();
            ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
            s.append("\nRAM آزاد  ").append(String.format(java.util.Locale.US,"%.1f GB",mi.availMem/(1024f*1024f*1024f)));
        }
        if(prefs.getBoolean("refresh_rate",false)){
            Display display=wm.getDefaultDisplay();
            s.append("\nنرخ نوسازی  ").append(String.format(java.util.Locale.US,"%.0f Hz",display.getRefreshRate()));
        }
        if(prefs.getBoolean("fps",false))s.append("\nFPS بازی  از اندروید قابل خواندن نیست");
        values.setText(s.length()==0?"اطلاعاتی انتخاب نشده":s.toString());
    }

    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(values!=null){updateValues();applyAppearance();} return START_STICKY;
    }
    @Override public void onDestroy(){
        handler.removeCallbacks(updater); if(panel!=null)try{wm.removeView(panel);}catch(Exception ignored){}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){return null;}
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private android.graphics.drawable.GradientDrawable bg(int c,int r){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(c);d.setCornerRadius(r);d.setStroke(dp(1),0x66E0B55B);return d;
    }
}
