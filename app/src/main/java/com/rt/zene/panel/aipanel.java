package com.rt.zene.panel;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
public class aipanel extends Service {
    private static final String CH_ID = "rt_zene_channel"; private static final int NOTIF_ID = 42;
    private WindowManager wm; private SharedPreferences prefs;
    private View rootCollapsed, rootExpanded; private WindowManager.LayoutParams lpCollapsed, lpExpanded;
    private CrosshairView crosshairView; private WindowManager.LayoutParams lpCrosshair;
    private FovView fovView; private WindowManager.LayoutParams lpFov;
    private final Handler hudHandler = new Handler(); private TextView tvHud; private Runnable hudTick;
    @Override public void onCreate() { super.onCreate(); prefs = getSharedPreferences("rt_zene_prefs", MODE_PRIVATE); wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE); }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForegroundWithNotification();
        if (rootCollapsed == null && rootExpanded == null) { buildCollapsed(); buildExpanded(); applyCrosshairFromPrefs(); applyFovFromPrefs(); }
        return START_STICKY;
    }
    private void startForegroundWithNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) { nm.createNotificationChannel(new NotificationChannel(CH_ID, "RT", NotificationManager.IMPORTANCE_LOW)); }
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CH_ID) : new Notification.Builder(this);
        nb.setContentTitle("RT PANEL").setContentText("Active").setSmallIcon(R.drawable.ic_launcher).setOngoing(true);
        startForeground(NOTIF_ID, nb.build());
    }
    private int overlayType() { return Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE; }
    private void buildCollapsed() {
        FrameLayout bubble = new FrameLayout(this); bubble.setBackgroundResource(R.drawable.bg_button_crimson);
        TextView tv = new TextView(this); tv.setText("RT"); tv.setTextColor(0xFFFFFFFF); tv.setGravity(Gravity.CENTER); bubble.addView(tv);
        int size = dp(56); lpCollapsed = new WindowManager.LayoutParams(size, size, overlayType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lpCollapsed.gravity = Gravity.TOP | Gravity.LEFT; lpCollapsed.x = prefs.getInt("bubble_x", 40); lpCollapsed.y = prefs.getInt("bubble_y", 200);
        bubble.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY; private float touchX, touchY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) { startX = lpCollapsed.x; startY = lpCollapsed.y; touchX = e.getRawX(); touchY = e.getRawY(); }
                else if (e.getActionMasked() == MotionEvent.ACTION_MOVE) { lpCollapsed.x = startX + (int)(e.getRawX() - touchX); lpCollapsed.y = startY + (int)(e.getRawY() - touchY); wm.updateViewLayout(rootCollapsed, lpCollapsed); }
                else if (e.getActionMasked() == MotionEvent.ACTION_UP) { if (Math.abs(e.getRawX() - touchX) < 10) { showExpanded(); } else { prefs.edit().putInt("bubble_x", lpCollapsed.x).putInt("bubble_y", lpCollapsed.y).apply(); } }
                return true;
            }
        });
        rootCollapsed = bubble; wm.addView(rootCollapsed, lpCollapsed);
    }
    private void buildExpanded() {
        LinearLayout outer = new LinearLayout(this); outer.setOrientation(LinearLayout.VERTICAL); outer.setBackgroundResource(R.drawable.bg_glass); outer.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout header = new LinearLayout(this); header.setOrientation(LinearLayout.HORIZONTAL);
        TextView title = new TextView(this); title.setText("RT PRO PANEL"); title.setTextColor(0xFFDC143C); title.setTextSize(16);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = new TextView(this); close.setText("×"); close.setTextColor(0xFF00E5FF); close.setTextSize(22); close.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { showCollapsed(); } }); header.addView(close);
        outer.addView(header);
        ScrollView sc = new ScrollView(this); LinearLayout menu = new LinearLayout(this); menu.setOrientation(LinearLayout.VERTICAL); sc.addView(menu); outer.addView(sc);
        
        Switch swCross = new Switch(this); swCross.setText("Crosshair"); swCross.setTextColor(0xFFFFFFFF); swCross.setChecked(prefs.getBoolean("crosshair_on", false));
        swCross.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { @Override public void onCheckedChanged(CompoundButton btn, boolean on) { prefs.edit().putBoolean("crosshair_on", on).apply(); applyCrosshairFromPrefs(); } });
        menu.addView(swCross);

        Switch swFov = new Switch(this); swFov.setText("FOV Circle"); swFov.setTextColor(0xFFFFFFFF); swFov.setChecked(prefs.getBoolean("fov_on", false));
        swFov.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { @Override public void onCheckedChanged(CompoundButton btn, boolean on) { prefs.edit().putBoolean("fov_on", on).apply(); applyFovFromPrefs(); } });
        menu.addView(swFov);

        lpExpanded = new WindowManager.LayoutParams(dp(300), ViewGroup.LayoutParams.WRAP_CONTENT, overlayType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lpExpanded.gravity = Gravity.CENTER; rootExpanded = outer;
    }
    private void showExpanded() { if (rootExpanded.getParent() != null) return; if (rootCollapsed.getParent() != null) wm.removeView(rootCollapsed); wm.addView(rootExpanded, lpExpanded); }
    private void showCollapsed() { if (rootCollapsed.getParent() == null) wm.addView(rootCollapsed, lpCollapsed); if (rootExpanded.getParent() != null) wm.removeView(rootExpanded); }
    private void applyCrosshairFromPrefs() {
        if (!prefs.getBoolean("crosshair_on", false)) { if (crosshairView != null && crosshairView.getParent() != null) wm.removeView(crosshairView); return; }
        if (crosshairView == null) crosshairView = new CrosshairView();
        if (crosshairView.getParent() == null) { lpCrosshair = new WindowManager.LayoutParams(dp(120), dp(120), overlayType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT); lpCrosshair.gravity = Gravity.CENTER; wm.addView(crosshairView, lpCrosshair); }
    }
    private class CrosshairView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); CrosshairView() { super(aipanel.this); }
        @Override protected void onDraw(Canvas c) { p.setColor(0xFFFF0000); p.setStrokeWidth(4); p.setStyle(Paint.Style.STROKE); float cx = getWidth()/2f, cy = getHeight()/2f; c.drawLine(cx-12, cy, cx+12, cy, p); c.drawLine(cx, cy-12, cx, cy+12, p); }
    }
    private void applyFovFromPrefs() {
        if (!prefs.getBoolean("fov_on", false)) { if (fovView != null && fovView.getParent() != null) wm.removeView(fovView); return; }
        if (fovView == null) fovView = new FovView();
        if (fovView.getParent() == null) { lpFov = new WindowManager.LayoutParams(dp(220), dp(220), overlayType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT); lpFov.gravity = Gravity.CENTER; wm.addView(fovView, lpFov); }
    }
    private class FovView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); FovView() { super(aipanel.this); }
        @Override protected void onDraw(Canvas c) { p.setColor(0xFF00E5FF); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); float r = Math.min(getWidth(), getHeight())/2f - 4; c.drawCircle(getWidth()/2f, getHeight()/2f, r, p); }
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
}
