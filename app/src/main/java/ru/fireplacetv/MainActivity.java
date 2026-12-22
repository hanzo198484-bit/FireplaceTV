package ru.fireplacetv;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

public class MainActivity extends Activity {
    private FireplacePlayerView player;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        player = new FireplacePlayerView(this);
        setContentView(player);
    }

    @Override protected void onResume() { super.onResume(); if (player != null) player.startPlayback(); }
    @Override protected void onPause() { if (player != null) player.stopPlayback(); super.onPause(); }
    @Override protected void onDestroy() { if (player != null) player.release(); super.onDestroy(); }
}
