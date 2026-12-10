package com.deso.gaming;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.os.Handler;
import android.os.Looper;
import android.app.ActivityManager;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.FileReader;

public class OverlayService extends Service {
    private WindowManager wm;
    private WindowManager.LayoutParams params;
    private LinearLayout panel;
    private TextView cpuValue,ramValue;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private long previousTotal=-1,previousIdle=-1;
    private float downX,downY;
    private int startX,startY;
    private final Runnable updater=new Runnable(){public void run(){updateStats();handler.postDelayed(this,1000);}};

    @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);createPanel();}

    private void createPanel(){
        panel=new LinearLayout(this); panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER_VERTICAL); panel.setPadding(dp(12),dp(7),dp(12),dp(7));
        panel.setBackground(bg(0xD91B1D21,dp(30)));
        addMetric("FPS","--",null);
        addMetric("CPU %","--",null);
        addMetric("GPU %","--",null);
        addMetric("RAM %","--",null);
        params=new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,dp(58),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.LEFT; params.x=dp(8); params.y=dp(8);
        panel.setOnTouchListener((v,e)->{
            switch(e.getAction()){
                case MotionEvent.ACTION_DOWN:downX=e.getRawX();downY=e.getRawY();startX=params.x;startY=params.y;return true;
                case MotionEvent.ACTION_MOVE:
                    params.x=startX+(int)(e.getRawX()-downX);params.y=startY+(int)(e.getRawY()-downY);
                    try{wm.updateViewLayout(panel,params);}catch(Exception ignored){}return true;
            }return true;
        });
        wm.addView(panel,params); updateStats(); handler.post(updater);
    }

    private void addMetric(String label,String initial,boolean unused){
        LinearLayout cell=new LinearLayout(this);cell.setOrientation(1);cell.setGravity(Gravity.CENTER);
        TextView l=new TextView(this);l.setText(label);l.setTextColor(0xFFBFC4CE);l.setTextSize(10);l.setGravity(Gravity.CENTER);
        TextView value=new TextView(this);value.setText(initial);value.setTextColor(Color.WHITE);value.setTextSize(19);value.setTypeface(null,1);value.setGravity(Gravity.CENTER);
        if(label.equals("CPU %"))cpuValue=value;
        if(label.equals("RAM %"))ramValue=value;
        cell.addView(l);cell.addView(value);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(66),-1);panel.addView(cell,p);
    }

    private void updateStats(){
        if(cpuValue!=null)cpuValue.setText(readCpu()+"");
        if(ramValue!=null){
            ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();
            ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
            long total=mi.totalMem;
            int used=total>0?(int)Math.round((total-mi.availMem)*100.0/total):0;
            ramValue.setText(used+"");
        }
    }

    private int readCpu(){
        try{
            BufferedReader r=new BufferedReader(new FileReader("/proc/stat"));
            String line=r.readLine();r.close();
            if(line==null||!line.startsWith("cpu "))return -1;
            String[] a=line.trim().split("\\s+");
            long total=0;for(int i=1;i<a.length;i++)total+=Long.parseLong(a[i]);
            long idle=Long.parseLong(a[4]);
            if(previousTotal<0){previousTotal=total;previousIdle=idle;return 0;}
            long dt=total-previousTotal,di=idle-previousIdle;previousTotal=total;previousIdle=idle;
            return dt>0?(int)Math.max(0,Math.min(100,Math.round((dt-di)*100.0/dt))):0;
        }catch(Exception e){return -1;}
    }

    @Override public int onStartCommand(Intent intent,int flags,int startId){return START_STICKY;}
    @Override public void onDestroy(){handler.removeCallbacks(updater);if(panel!=null)try{wm.removeView(panel);}catch(Exception ignored){}super.onDestroy();}
    @Override public IBinder onBind(Intent intent){return null;}
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private android.graphics.drawable.GradientDrawable bg(int c,int r){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
}
