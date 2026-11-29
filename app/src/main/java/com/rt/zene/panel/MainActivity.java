package com.rt.zene.panel;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
public class MainActivity extends Activity {
    private SharedPreferences prefs; private LinearLayout rootLogin, rootPanel; private EditText etKey; private TextView tvMsg;
    private static final String[] VALID_KEYS = {"RTZENE-VIP1-2024-AAAA"};
    private static final int REQ_OVERLAY = 9001;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_main);
        prefs = getSharedPreferences("rt_zene_prefs", MODE_PRIVATE);
        rootLogin = (LinearLayout) findViewById(R.id.rootLogin); rootPanel = (LinearLayout) findViewById(R.id.rootPanel);
        etKey = (EditText) findViewById(R.id.etKey); tvMsg = (TextView) findViewById(R.id.tvMsg);
        Button btnLogin = (Button) findViewById(R.id.btnLogin); Button btnGetKey = (Button) findViewById(R.id.btnGetKey);
        Button btnStart = (Button) findViewById(R.id.btnStartOverlay); Button btnStop = (Button) findViewById(R.id.btnStopOverlay); Button btnLogout = (Button) findViewById(R.id.btnLogout);
        if (!prefs.getString("activation_key", "").isEmpty()) showPanel();
        btnLogin.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            String key = etKey.getText().toString().trim().toUpperCase();
            if (key.equals(VALID_KEYS[0])) { prefs.edit().putString("activation_key", key).apply(); showPanel(); }
            else { tvMsg.setTextColor(0xFFDC143C); tvMsg.setText("Invalid key"); }
        }});
        btnGetKey.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { tvMsg.setTextColor(0xFF00E5FF); tvMsg.setText("Demo: " + VALID_KEYS[0]); }});
        btnStart.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { startOverlayFlow(); }});
        btnStop.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { stopService(new Intent(MainActivity.this, aipanel.class)); }});
        btnLogout.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { stopService(new Intent(MainActivity.this, aipanel.class)); prefs.edit().remove("activation_key").apply(); rootPanel.setVisibility(View.GONE); rootLogin.setVisibility(View.VISIBLE); }});
    }
    private void showPanel() { rootLogin.setVisibility(View.GONE); rootPanel.setVisibility(View.VISIBLE); }
    private void startOverlayFlow() { if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) { Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())); startActivityForResult(i, REQ_OVERLAY); } else { launchService(); } }
    @Override protected void onActivityResult(int req, int res, Intent data) { super.onActivityResult(req, res, data); if (req == REQ_OVERLAY && Settings.canDrawOverlays(this)) launchService(); }
    private void launchService() { Intent svc = new Intent(this, aipanel.class); if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc); else startService(svc); }
}
